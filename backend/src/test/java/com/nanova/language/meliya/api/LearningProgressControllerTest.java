package com.nanova.language.meliya.api;

import com.nanova.language.meliya.learning.SrsScheduler;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LearningProgressControllerTest {
    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final LearningProgressController controller = new LearningProgressController(jdbc, new SrsScheduler());
    private final String learnerId = UUID.randomUUID().toString();
    private final String lessonId = UUID.randomUUID().toString();
    private final String activityId = UUID.randomUUID().toString();

    @Test
    void attemptCannotPassBelowTheServerPassScore() {
        when(jdbc.queryForObject(anyString(), eq(Boolean.class), any())).thenReturn(true);
        when(jdbc.queryForList(anyString(), any(Object[].class))).thenReturn(List.of(Map.of("pass_score", 70)));

        Map<String, Object> response = controller.recordAttempt(
                learnerId, activityId,
                new LearningProgressController.ActivityAttemptRequest(60, true, "{\"selectedIndex\":0}")
        );

        assertFalse((Boolean) response.get("passed"));
        assertEquals(60, response.get("score"));
    }

    @Test
    void completionIsRejectedUntilEveryRequiredActivityHasPassed() {
        when(jdbc.queryForObject(anyString(), eq(Boolean.class), any())).thenReturn(true);
        when(jdbc.queryForObject(anyString(), eq(Integer.class), any())).thenReturn(2, 1);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controller.completeLesson(learnerId, lessonId, new LearningProgressController.CompleteLessonRequest(100)));

        assertEquals(409, error.getStatusCode().value());
    }
}
