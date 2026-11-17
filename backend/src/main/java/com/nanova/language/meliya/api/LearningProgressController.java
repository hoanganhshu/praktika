package com.nanova.language.meliya.api;

import com.nanova.language.meliya.learning.SrsScheduler;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Learner-owned progress state. Authentication middleware will supply learnerId after Firebase token verification is enabled. */
@RestController
@RequestMapping("/api/v1/learners")
public class LearningProgressController {
    private final JdbcTemplate jdbc;
    private final SrsScheduler scheduler;

    public LearningProgressController(JdbcTemplate jdbc, SrsScheduler scheduler) {
        this.jdbc = jdbc;
        this.scheduler = scheduler;
    }

    @PostMapping
    @Transactional
    public Map<String, Object> createProfile(@RequestBody CreateProfileRequest body) {
        UUID id = body.id() == null ? UUID.randomUUID() : parseUuid(body.id(), "id");
        String nativeLanguage = blankOr(body.nativeLanguageCode(), "vi");
        String targetLanguage = blankOr(body.targetLanguageCode(), "zh");
        jdbc.update("""
                INSERT INTO learner_profiles(id, native_language_code, target_language_code, display_name)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET
                    native_language_code=excluded.native_language_code,
                    target_language_code=excluded.target_language_code,
                    display_name=excluded.display_name,
                    updated_at=now()
                """, id, nativeLanguage, targetLanguage, nullableTrim(body.displayName()));
        return profile(id);
    }

    @GetMapping("/{learnerId}")
    public Map<String, Object> getProfile(@PathVariable String learnerId) {
        return profile(parseUuid(learnerId, "learnerId"));
    }

    /**
     * The review queue is deliberately built only from Meliya-authored lesson vocabulary.
     * Imported dictionary material remains a lookup source and is never promoted to study
     * content merely because it happens to exist in the local database.
     */
    @GetMapping("/{learnerId}/flashcards")
    public List<Map<String, Object>> dueFlashcards(
            @PathVariable String learnerId,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "20") int size
    ) {
        UUID learner = existingLearner(learnerId);
        int safeSize = Math.max(1, Math.min(size, 50));
        return jdbc.queryForList("""
                SELECT DISTINCT ON (v.dictionary_word_id)
                       v.dictionary_word_id AS word_id,
                       v.simplified, v.pinyin, v.vietnamese_meaning,
                       v.example_zh, v.example_vi,
                       COALESCE(r.state, 'NEW') AS review_state,
                       r.due_at
                FROM lesson_vocabulary v
                JOIN learning_lessons l ON l.id=v.lesson_id
                LEFT JOIN learner_vocabulary_reviews r
                    ON r.dictionary_word_id=v.dictionary_word_id AND r.learner_id=?
                WHERE l.publish_status='PUBLISHED'
                  AND v.dictionary_word_id IS NOT NULL
                  AND (r.due_at IS NULL OR r.due_at <= now())
                ORDER BY v.dictionary_word_id, v.is_core DESC, v.lesson_id, v.display_order
                LIMIT ?
                """, learner, safeSize);
    }

    /** Returns learner state for the authored roadmap without exposing another learner's progress. */
    @GetMapping("/{learnerId}/courses/{courseId}/lesson-progress")
    public List<Map<String, Object>> courseLessonProgress(
            @PathVariable String learnerId,
            @PathVariable String courseId
    ) {
        UUID learner = existingLearner(learnerId);
        UUID course = parseUuid(courseId, "courseId");
        Boolean courseExists = jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM learning_courses WHERE id=?)", Boolean.class, course);
        if (!Boolean.TRUE.equals(courseExists)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Learning course not found");
        }
        return jdbc.queryForList("""
                WITH ordered_lessons AS (
                    SELECT l.id,
                           row_number() OVER (
                               ORDER BY c.display_order, u.display_order, l.display_order
                           ) AS position
                    FROM learning_lessons l
                    JOIN learning_units u ON u.id=l.unit_id
                    JOIN learning_categories c ON c.id=u.category_id
                    WHERE c.course_id=? AND l.publish_status='PUBLISHED'
                )
                SELECT ol.id AS lesson_id,
                       COALESCE(p.status, CASE WHEN ol.position=1 THEN 'AVAILABLE' ELSE 'LOCKED' END) AS status,
                       COALESCE(p.best_score, 0) AS best_score,
                       COALESCE(p.earned_xp, 0) AS earned_xp
                FROM ordered_lessons ol
                LEFT JOIN learner_lesson_progress p ON p.lesson_id=ol.id AND p.learner_id=?
                ORDER BY ol.position
                """, course, learner);
    }

    @PostMapping("/{learnerId}/lessons/{lessonId}/start")
    @Transactional
    public Map<String, Object> startLesson(@PathVariable String learnerId, @PathVariable String lessonId) {
        UUID learner = existingLearner(learnerId);
        UUID lesson = existingLesson(lessonId);
        if (!canStartLesson(learner, lesson)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This lesson is still locked");
        }
        jdbc.update("""
                INSERT INTO learner_lesson_progress(learner_id, lesson_id, status)
                VALUES (?, ?, 'IN_PROGRESS')
                ON CONFLICT (learner_id, lesson_id) DO UPDATE SET
                    status = CASE WHEN learner_lesson_progress.status='COMPLETED' THEN 'COMPLETED' ELSE 'IN_PROGRESS' END,
                    updated_at=now()
                """, learner, lesson);
        return lessonProgress(learner, lesson);
    }

    /** Enforces the same sequential unlock invariant shown by the roadmap API. */
    private boolean canStartLesson(UUID learner, UUID lesson) {
        Boolean existingProgress = jdbc.queryForObject("""
                SELECT EXISTS(
                    SELECT 1 FROM learner_lesson_progress
                    WHERE learner_id=? AND lesson_id=?
                      AND status IN ('AVAILABLE', 'IN_PROGRESS', 'COMPLETED')
                )
                """, Boolean.class, learner, lesson);
        if (Boolean.TRUE.equals(existingProgress)) return true;

        Boolean prerequisitesComplete = jdbc.queryForObject("""
                SELECT NOT EXISTS(
                    SELECT 1
                    FROM learning_lessons prior
                    JOIN learning_units prior_unit ON prior_unit.id=prior.unit_id
                    JOIN learning_categories prior_category ON prior_category.id=prior_unit.category_id
                    JOIN learning_lessons target ON target.id=?
                    JOIN learning_units target_unit ON target_unit.id=target.unit_id
                    JOIN learning_categories target_category ON target_category.id=target_unit.category_id
                    LEFT JOIN learner_lesson_progress progress
                        ON progress.lesson_id=prior.id AND progress.learner_id=? AND progress.status='COMPLETED'
                    WHERE prior_category.course_id=target_category.course_id
                      AND prior.publish_status='PUBLISHED'
                      AND (
                        prior_category.display_order < target_category.display_order OR
                        (prior_category.display_order = target_category.display_order AND prior_unit.display_order < target_unit.display_order) OR
                        (prior_category.display_order = target_category.display_order AND prior_unit.display_order = target_unit.display_order AND prior.display_order < target.display_order)
                      )
                      AND progress.lesson_id IS NULL
                )
                """, Boolean.class, lesson, learner);
        return Boolean.TRUE.equals(prerequisitesComplete);
    }

    @PostMapping("/{learnerId}/lessons/{lessonId}/complete")
    @Transactional
    public Map<String, Object> completeLesson(
            @PathVariable String learnerId,
            @PathVariable String lessonId,
            @RequestBody(required = false) CompleteLessonRequest body
    ) {
        UUID learner = existingLearner(learnerId);
        UUID lesson = existingLesson(lessonId);
        int score = completionScoreFromAttempts(learner, lesson);
        int awardXp = jdbc.queryForObject("SELECT award_xp FROM learning_lessons WHERE id=?", Integer.class, lesson);
        Integer alreadyCompleted = jdbc.queryForObject(
                "SELECT COUNT(*) FROM learner_lesson_progress WHERE learner_id=? AND lesson_id=? AND status='COMPLETED'",
                Integer.class, learner, lesson
        );
        int newXp = alreadyCompleted != null && alreadyCompleted > 0 ? 0 : awardXp;
        jdbc.update("""
                INSERT INTO learner_lesson_progress(learner_id, lesson_id, status, best_score, earned_xp, completed_at)
                VALUES (?, ?, 'COMPLETED', ?, ?, now())
                ON CONFLICT (learner_id, lesson_id) DO UPDATE SET
                    status='COMPLETED', best_score=GREATEST(learner_lesson_progress.best_score, excluded.best_score),
                    earned_xp=GREATEST(learner_lesson_progress.earned_xp, excluded.earned_xp),
                    completed_at=COALESCE(learner_lesson_progress.completed_at, now()), updated_at=now()
                """, learner, lesson, score, awardXp);
        if (newXp > 0) {
            updateStreakAndXp(learner, newXp);
        }
        UUID nextLesson = nextLesson(lesson);
        if (nextLesson != null) {
            jdbc.update("""
                    INSERT INTO learner_lesson_progress(learner_id, lesson_id, status)
                    VALUES (?, ?, 'AVAILABLE')
                    ON CONFLICT (learner_id, lesson_id) DO NOTHING
                    """, learner, nextLesson);
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("lesson", lessonProgress(learner, lesson));
        response.put("profile", profile(learner));
        response.put("unlockedLessonId", nextLesson == null ? null : nextLesson.toString());
        return response;
    }

    @PostMapping("/{learnerId}/activities/{activityId}/attempts")
    @Transactional
    public Map<String, Object> recordAttempt(
            @PathVariable String learnerId,
            @PathVariable String activityId,
            @RequestBody ActivityAttemptRequest body
    ) {
        UUID learner = existingLearner(learnerId);
        UUID activity = parseUuid(activityId, "activityId");
        Integer score = body.score();
        if (score != null && (score < 0 || score > 100)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "score must be between 0 and 100");
        }
        List<Map<String, Object>> activityRows = jdbc.queryForList(
                "SELECT pass_score FROM lesson_activities WHERE id=?", activity
        );
        if (activityRows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Activity not found");
        }
        int passScore = ((Number) activityRows.get(0).get("pass_score")).intValue();
        boolean passed = body.passed() && score != null && score >= passScore;
        UUID attemptId = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO learner_activity_attempts(id, learner_id, activity_id, score, passed, answer_payload)
                VALUES (?, ?, ?, ?, ?, CAST(? AS jsonb))
                """, attemptId, learner, activity, score, passed, body.answerPayload() == null ? "{}" : body.answerPayload());
        return Map.of("id", attemptId.toString(), "passed", passed, "score", score);
    }

    /** Completion is server-derived: a client cannot unlock a lesson by posting an arbitrary score. */
    private int completionScoreFromAttempts(UUID learner, UUID lesson) {
        Integer requiredActivities = jdbc.queryForObject(
                "SELECT COUNT(*) FROM lesson_activities WHERE lesson_id=?", Integer.class, lesson
        );
        if (requiredActivities == null || requiredActivities == 0) return 100;
        Integer passedActivities = jdbc.queryForObject("""
                SELECT COUNT(DISTINCT a.id)
                FROM lesson_activities a
                JOIN learner_activity_attempts attempt ON attempt.activity_id=a.id
                WHERE a.lesson_id=? AND attempt.learner_id=? AND attempt.passed=true
                """, Integer.class, lesson, learner);
        if (passedActivities == null || passedActivities < requiredActivities) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Complete every required lesson activity before completing this lesson");
        }
        Double averageScore = jdbc.queryForObject("""
                SELECT AVG(score)
                FROM learner_activity_attempts attempt
                JOIN lesson_activities activity ON activity.id=attempt.activity_id
                WHERE activity.lesson_id=? AND attempt.learner_id=? AND attempt.passed=true AND attempt.score IS NOT NULL
                """, Double.class, lesson, learner);
        return averageScore == null ? 100 : Math.max(0, Math.min(100, (int) Math.round(averageScore)));
    }

    @PostMapping("/{learnerId}/vocabulary/{wordId}/reviews")
    @Transactional
    public Map<String, Object> reviewVocabulary(
            @PathVariable String learnerId,
            @PathVariable long wordId,
            @RequestBody VocabularyReviewRequest body
    ) {
        UUID learner = existingLearner(learnerId);
        int quality = body.quality();
        if (quality < 0 || quality > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "quality must be between 0 and 5");
        }
        Boolean wordExists = jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM dictionary_words WHERE id=?)", Boolean.class, wordId);
        if (!Boolean.TRUE.equals(wordExists)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Dictionary word not found");
        }
        List<Map<String, Object>> oldRows = jdbc.queryForList(
                "SELECT repetitions, ease_factor, interval_days FROM learner_vocabulary_reviews WHERE learner_id=? AND dictionary_word_id=?",
                learner, wordId
        );
        int repetitions = oldRows.isEmpty() ? 0 : ((Number) oldRows.get(0).get("repetitions")).intValue();
        double ease = oldRows.isEmpty() ? 2.5 : ((Number) oldRows.get(0).get("ease_factor")).doubleValue();
        int oldInterval = oldRows.isEmpty() ? 0 : ((Number) oldRows.get(0).get("interval_days")).intValue();
        SrsScheduler.Schedule schedule = scheduler.next(quality, repetitions, ease, oldInterval, OffsetDateTime.now());
        jdbc.update("""
                INSERT INTO learner_vocabulary_reviews(learner_id,dictionary_word_id,state,repetitions,ease_factor,interval_days,due_at,last_reviewed_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, now())
                ON CONFLICT (learner_id,dictionary_word_id) DO UPDATE SET
                    state=excluded.state,repetitions=excluded.repetitions,ease_factor=excluded.ease_factor,
                    interval_days=excluded.interval_days,due_at=excluded.due_at,last_reviewed_at=now()
                """, learner, wordId, schedule.state(), schedule.repetitions(), schedule.ease(), schedule.intervalDays(), schedule.dueAt());
        return Map.of("wordId", wordId, "state", schedule.state(), "repetitions", schedule.repetitions(),
                "easeFactor", schedule.ease(), "intervalDays", schedule.intervalDays(), "dueAt", schedule.dueAt().toString());
    }

    private Map<String, Object> profile(UUID learnerId) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT id, native_language_code, target_language_code, display_name, total_xp, current_streak,
                       longest_streak, last_studied_on, created_at, updated_at
                FROM learner_profiles WHERE id=?
                """, learnerId);
        if (rows.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Learner not found");
        }
        return new LinkedHashMap<>(rows.get(0));
    }

    private Map<String, Object> lessonProgress(UUID learner, UUID lesson) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT learner_id, lesson_id, status, best_score, earned_xp, completed_at, updated_at
                FROM learner_lesson_progress WHERE learner_id=? AND lesson_id=?
                """, learner, lesson);
        return rows.isEmpty() ? Map.of("learner_id", learner.toString(), "lesson_id", lesson.toString(), "status", "AVAILABLE")
                : new LinkedHashMap<>(rows.get(0));
    }

    private UUID existingLearner(String learnerId) {
        UUID id = parseUuid(learnerId, "learnerId");
        Boolean exists = jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM learner_profiles WHERE id=?)", Boolean.class, id);
        if (!Boolean.TRUE.equals(exists)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Learner not found");
        }
        return id;
    }

    private UUID existingLesson(String lessonId) {
        UUID id = parseUuid(lessonId, "lessonId");
        Boolean exists = jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM learning_lessons WHERE id=?)", Boolean.class, id);
        if (!Boolean.TRUE.equals(exists)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Lesson not found");
        }
        return id;
    }

    private UUID nextLesson(UUID lessonId) {
        List<UUID> next = jdbc.query("""
                SELECT candidate.id
                FROM learning_lessons current_lesson
                JOIN learning_units current_unit ON current_unit.id=current_lesson.unit_id
                JOIN learning_categories current_category ON current_category.id=current_unit.category_id
                JOIN learning_units candidate_unit ON true
                JOIN learning_categories candidate_category ON candidate_category.id=candidate_unit.category_id
                JOIN learning_lessons candidate ON candidate.unit_id=candidate_unit.id
                WHERE current_lesson.id=? AND candidate_category.course_id=current_category.course_id
                  AND candidate.publish_status='PUBLISHED'
                  AND (candidate_category.display_order, candidate_unit.display_order, candidate.display_order)
                      > (current_category.display_order, current_unit.display_order, current_lesson.display_order)
                ORDER BY candidate_category.display_order, candidate_unit.display_order, candidate.display_order
                LIMIT 1
                """, (resultSet, rowNum) -> UUID.fromString(resultSet.getString("id")), lessonId);
        return next.isEmpty() ? null : next.get(0);
    }

    private void updateStreakAndXp(UUID learner, int earnedXp) {
        Map<String, Object> existing = profile(learner);
        LocalDate today = LocalDate.now();
        Object rawLastDate = existing.get("last_studied_on");
        LocalDate lastDate = rawLastDate instanceof java.sql.Date sqlDate ? sqlDate.toLocalDate() : null;
        int current = ((Number) existing.get("current_streak")).intValue();
        int nextStreak = today.equals(lastDate) ? current : (today.minusDays(1).equals(lastDate) ? current + 1 : 1);
        jdbc.update("""
                UPDATE learner_profiles SET total_xp=total_xp+?, current_streak=?, longest_streak=GREATEST(longest_streak, ?),
                    last_studied_on=?, updated_at=now() WHERE id=?
                """, earnedXp, nextStreak, nextStreak, today, learner);
    }

    private UUID parseUuid(String value, String field) {
        try {
            return UUID.fromString(value);
        } catch (Exception ignored) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " must be a UUID");
        }
    }

    private String blankOr(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private String nullableTrim(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public record CreateProfileRequest(String id, String nativeLanguageCode, String targetLanguageCode, String displayName) {}
    public record CompleteLessonRequest(Integer score) {}
    public record ActivityAttemptRequest(Integer score, boolean passed, String answerPayload) {}
    public record VocabularyReviewRequest(int quality) {}
}
