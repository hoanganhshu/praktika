package com.nanova.language.meliya.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Body
import retrofit2.http.Path
import retrofit2.http.POST
import retrofit2.http.Query

interface PraktikaApiService {
    @POST("api/v1/conversation/messages")
    suspend fun sendConversationMessage(@Body request: ConversationRequestDto): ConversationReplyDto

    @GET("api/v1/practice/dashboard")
    suspend fun getPracticeDashboard(): PracticeDashboardDto

    @GET("api/v1/learning/courses")
    suspend fun getLearningCourses(): List<LearningCourseDto>

    @GET("api/v1/learning/courses/{courseId}/tree")
    suspend fun getLearningCourseTree(@Path("courseId") courseId: String): LearningCourseTreeDto

    @GET("api/v1/learning/lessons/{lessonId}")
    suspend fun getLearningLesson(@Path("lessonId") lessonId: String): LearningLessonDetailDto

    @POST("api/v1/learners")
    suspend fun createLearner(@Body request: CreateLearnerRequest): LearnerProfileDto

    @GET("api/v1/learners/{learnerId}")
    suspend fun getLearnerProfile(@Path("learnerId") learnerId: String): LearnerProfileDto

    @POST("api/v1/learners/{learnerId}/lessons/{lessonId}/start")
    suspend fun startLesson(
        @Path("learnerId") learnerId: String,
        @Path("lessonId") lessonId: String
    ): LearnerLessonProgressDto

    @POST("api/v1/learners/{learnerId}/activities/{activityId}/attempts")
    suspend fun recordActivityAttempt(
        @Path("learnerId") learnerId: String,
        @Path("activityId") activityId: String,
        @Body request: ActivityAttemptRequest
    ): ActivityAttemptResponseDto

    @POST("api/v1/learners/{learnerId}/lessons/{lessonId}/complete")
    suspend fun completeLesson(
        @Path("learnerId") learnerId: String,
        @Path("lessonId") lessonId: String,
        @Body request: CompleteLessonRequest
    ): CompleteLessonResponseDto

    @POST("api/v1/learners/{learnerId}/vocabulary/{wordId}/reviews")
    suspend fun reviewVocabulary(
        @Path("learnerId") learnerId: String,
        @Path("wordId") wordId: Long,
        @Body request: VocabularyReviewRequest
    ): VocabularyReviewResponseDto

    @GET("api/v1/learners/{learnerId}/flashcards")
    suspend fun getDueFlashcards(@Path("learnerId") learnerId: String): List<LearnerFlashcardDto>

    @GET("api/v1/learners/{learnerId}/courses/{courseId}/lesson-progress")
    suspend fun getCourseLessonProgress(
        @Path("learnerId") learnerId: String,
        @Path("courseId") courseId: String
    ): List<LearnerCourseLessonProgressDto>

    @GET("api/v1/data/dictionary/words")
    suspend fun getDictionaryWords(@Query("size") size: Int = 30): DictionaryWordPageDto

    @GET("api/v1/avatars")
    suspend fun getAvatarVoiceProfiles(): List<AvatarVoiceProfileDto>

    /**
     * The client only identifies an avatar. The server resolves the provider voice and caches audio.
     * Never add a provider voice ID or provider credential to this contract.
     */
    @POST("api/v1/tts/requests")
    suspend fun requestTtsAudio(@Body request: TtsAudioRequest): TtsAudioStatusDto

    @GET("api/v1/tts/requests/{cacheKey}")
    suspend fun getTtsAudioStatus(@Path("cacheKey") cacheKey: String): TtsAudioStatusDto
}

data class ConversationRequestDto(
    val text: String,
    val systemPrompt: String,
)

data class ConversationReplyDto(val text: String)

data class LearningCourseDto(
    val id: String,
    @SerializedName("learning_language_code") val learningLanguageCode: String,
    @SerializedName("native_language_code") val nativeLanguageCode: String,
    @SerializedName("hsk_band") val hskBand: String,
    val title: String,
    val description: String,
    @SerializedName("display_order") val displayOrder: Int,
    @SerializedName("is_published") val isPublished: Boolean
)

data class LearningCourseTreeDto(
    val id: String,
    @SerializedName("learning_language_code") val learningLanguageCode: String,
    @SerializedName("native_language_code") val nativeLanguageCode: String,
    @SerializedName("hsk_band") val hskBand: String,
    val title: String,
    val description: String,
    @SerializedName("display_order") val displayOrder: Int,
    @SerializedName("is_published") val isPublished: Boolean,
    val categories: List<LearningCategoryDto> = emptyList()
)

data class LearningCategoryDto(
    val id: String,
    val slug: String,
    val title: String,
    val description: String,
    @SerializedName("display_order") val displayOrder: Int,
    val units: List<LearningUnitDto> = emptyList()
)

data class LearningUnitDto(
    val id: String,
    val slug: String,
    val title: String,
    @SerializedName("learning_objective") val learningObjective: String,
    @SerializedName("display_order") val displayOrder: Int,
    @SerializedName("required_xp") val requiredXp: Int,
    val lessons: List<LearningLessonDto> = emptyList()
)

data class LearningLessonDto(
    val id: String,
    val slug: String,
    val title: String,
    val subtitle: String?,
    @SerializedName("learning_objective") val learningObjective: String,
    @SerializedName("estimated_minutes") val estimatedMinutes: Int,
    @SerializedName("award_xp") val awardXp: Int,
    @SerializedName("display_order") val displayOrder: Int,
    @SerializedName("publish_status") val publishStatus: String
)

data class LearningLessonDetailDto(
    val id: String,
    val slug: String,
    val title: String,
    val subtitle: String?,
    @SerializedName("learning_objective") val learningObjective: String,
    @SerializedName("estimated_minutes") val estimatedMinutes: Int,
    @SerializedName("award_xp") val awardXp: Int,
    val vocabulary: List<LessonVocabularyDto> = emptyList(),
    val sentences: List<LessonSentenceDto> = emptyList(),
    val grammar: List<LessonGrammarDto> = emptyList(),
    val activities: List<LessonActivityDto> = emptyList(),
    val dialogue: List<LessonDialogueLineDto> = emptyList()
)

data class LessonVocabularyDto(
    @SerializedName("dictionary_word_id") val dictionaryWordId: Long?,
    val simplified: String,
    val pinyin: String,
    @SerializedName("vietnamese_meaning") val vietnameseMeaning: String,
    @SerializedName("example_zh") val exampleZh: String?,
    @SerializedName("example_pinyin") val examplePinyin: String?,
    @SerializedName("example_vi") val exampleVi: String?,
    @SerializedName("display_order") val displayOrder: Int,
    @SerializedName("is_core") val isCore: Boolean
)

data class LessonSentenceDto(
    val id: String,
    @SerializedName("chinese_text") val chineseText: String,
    val pinyin: String,
    @SerializedName("vietnamese_text") val vietnameseText: String,
    @SerializedName("display_order") val displayOrder: Int,
    @SerializedName("audio_cache_key") val audioCacheKey: String?
)

data class LessonGrammarDto(
    val id: String,
    val title: String,
    @SerializedName("explanation_vi") val explanationVi: String,
    val pattern: String?,
    @SerializedName("display_order") val displayOrder: Int
)

data class LessonActivityDto(
    val id: String,
    @SerializedName("activity_type") val activityType: String,
    @SerializedName("instruction_vi") val instructionVi: String,
    val content: Map<String, Any?>,
    @SerializedName("display_order") val displayOrder: Int,
    @SerializedName("xp_award") val xpAward: Int,
    @SerializedName("pass_score") val passScore: Int
)

data class LessonDialogueLineDto(
    val id: String,
    @SerializedName("scene_key") val sceneKey: String,
    @SerializedName("speaker_key") val speakerKey: String,
    @SerializedName("chinese_text") val chineseText: String,
    val pinyin: String,
    @SerializedName("vietnamese_text") val vietnameseText: String,
    @SerializedName("learner_turn") val learnerTurn: Boolean,
    @SerializedName("expected_intents") val expectedIntents: List<String> = emptyList(),
    @SerializedName("display_order") val displayOrder: Int
)

data class CreateLearnerRequest(
    val id: String? = null,
    val nativeLanguageCode: String = "vi",
    val targetLanguageCode: String = "zh",
    val displayName: String? = null
)

data class CompleteLessonRequest(val score: Int = 100)
data class VocabularyReviewRequest(val quality: Int)
data class ActivityAttemptRequest(
    val score: Int?,
    val passed: Boolean,
    @SerializedName("answerPayload") val answerPayload: String
)
data class ActivityAttemptResponseDto(val id: String, val passed: Boolean, val score: Int?)

data class LearnerProfileDto(
    val id: String,
    @SerializedName("native_language_code") val nativeLanguageCode: String? = null,
    @SerializedName("target_language_code") val targetLanguageCode: String? = null,
    @SerializedName("display_name") val displayName: String? = null,
    @SerializedName("total_xp") val totalXp: Int,
    @SerializedName("current_streak") val currentStreak: Int,
    @SerializedName("longest_streak") val longestStreak: Int
)

data class LearnerLessonProgressDto(
    @SerializedName("lesson_id") val lessonId: String,
    val status: String,
    @SerializedName("best_score") val bestScore: Int? = null,
    @SerializedName("earned_xp") val earnedXp: Int? = null
)

data class CompleteLessonResponseDto(
    val lesson: LearnerLessonProgressDto,
    val profile: LearnerProfileDto,
    @SerializedName("unlockedLessonId") val unlockedLessonId: String?
)

data class VocabularyReviewResponseDto(
    val wordId: Long,
    val state: String,
    val repetitions: Int,
    val easeFactor: Double,
    val intervalDays: Int,
    val dueAt: String
)

data class LearnerFlashcardDto(
    @SerializedName("word_id") val wordId: Long,
    val simplified: String,
    val pinyin: String? = null,
    @SerializedName("vietnamese_meaning") val vietnameseMeaning: String,
    @SerializedName("example_zh") val exampleZh: String? = null,
    @SerializedName("example_vi") val exampleVi: String? = null,
    @SerializedName("review_state") val reviewState: String
)

data class LearnerCourseLessonProgressDto(
    @SerializedName("lesson_id") val lessonId: String,
    val status: String,
    @SerializedName("best_score") val bestScore: Int = 0,
    @SerializedName("earned_xp") val earnedXp: Int = 0
)

data class DictionaryWordPageDto(
    val items: List<DictionaryWordDto> = emptyList()
)

data class DictionaryWordDto(
    val id: Long,
    val word: String,
    val pinyin: String? = null,
    @SerializedName("meaning_text") val meaningText: String? = null,
    @SerializedName("word_kind") val wordKind: String? = null
)

data class AvatarVoiceProfileDto(
    @SerializedName("avatar_key") val avatarKey: String,
    @SerializedName("display_name") val displayName: String,
    @SerializedName("learning_language_code") val learningLanguageCode: String,
    @SerializedName("speaking_rate") val speakingRate: Double,
    @SerializedName("prompt_style") val promptStyle: String,
    @SerializedName("system_prompt") val systemPrompt: String? = null,
    @SerializedName("lipsync_model_key") val lipsyncModelKey: String? = null,
    @SerializedName("idle_video_key") val idleVideoKey: String? = null,
    @SerializedName("preview_cache_key") val previewCacheKey: String? = null
)

data class TtsAudioRequest(
    val text: String,
    val languageCode: String,
    val avatarKey: String,
    val speakingRate: Double? = null,
    val emotion: String? = null
)

data class TtsAudioStatusDto(
    @SerializedName("cache_key") val cacheKey: String,
    val status: String,
    @SerializedName("storage_url") val storageUrl: String? = null,
    @SerializedName("error_message") val errorMessage: String? = null
)

data class PracticeDashboardDto(
    val modalities: List<PracticeModalityDto> = emptyList(),
    val scenarios: List<PracticeScenarioDto> = emptyList(),
    val topics: List<TopicCardDto> = emptyList()
)

data class PracticeModalityDto(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconEmoji: String,
    val badge: String? = null
)

data class PracticeScenarioDto(
    val id: String,
    val title: String,
    val durationText: String,
    val level: String,
    val iconEmoji: String
)

data class TopicCardDto(
    val id: String,
    val title: String,
    val category: String,
    val tutorName: String,
    val tutorAvatarUrl: String,
    val lessonCount: Int,
    val accentTag: String
)
