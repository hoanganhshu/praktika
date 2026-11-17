package com.nanova.language.meliya.di

import com.nanova.language.meliya.data.repository.LanguageRepositoryImpl
import com.nanova.language.meliya.data.repository.PracticeRepositoryImpl
import com.nanova.language.meliya.data.repository.PremiumRepositoryImpl
import com.nanova.language.meliya.data.repository.OnboardingRepositoryImpl
import com.nanova.language.meliya.data.repository.ConversationRepositoryImpl
import com.nanova.language.meliya.data.repository.TutorRepositoryImpl
import com.nanova.language.meliya.data.repository.UserRepositoryImpl
import com.nanova.language.meliya.data.repository.VocabularyRepositoryImpl
import com.nanova.language.meliya.data.repository.NotificationRepositoryImpl
import com.nanova.language.meliya.data.repository.AppLanguageRepositoryImpl
import com.nanova.language.meliya.data.repository.RemoteDayStreakRepositoryImpl
import com.nanova.language.meliya.data.repository.MockLearningPlanRepositoryImpl
import com.nanova.language.meliya.data.repository.RemoteFlashcardRepositoryImpl
import com.nanova.language.meliya.data.repository.LessonRoadmapRepositoryImpl
import com.nanova.language.meliya.data.repository.LessonContentRepositoryImpl
import com.nanova.language.meliya.data.repository.LearnerProgressRepositoryImpl
import com.nanova.language.meliya.data.repository.MockAccountSettingsRepositoryImpl
import com.nanova.language.meliya.domain.repository.LanguageRepository
import com.nanova.language.meliya.domain.repository.PracticeRepository
import com.nanova.language.meliya.domain.repository.PremiumRepository
import com.nanova.language.meliya.domain.repository.OnboardingRepository
import com.nanova.language.meliya.domain.repository.ConversationRepository
import com.nanova.language.meliya.domain.repository.TutorRepository
import com.nanova.language.meliya.domain.repository.UserRepository
import com.nanova.language.meliya.domain.repository.VocabularyRepository
import com.nanova.language.meliya.domain.repository.NotificationRepository
import com.nanova.language.meliya.domain.repository.AppLanguageRepository
import com.nanova.language.meliya.domain.repository.DayStreakRepository
import com.nanova.language.meliya.domain.repository.LearningPlanRepository
import com.nanova.language.meliya.domain.repository.FlashcardRepository
import com.nanova.language.meliya.domain.repository.LessonRoadmapRepository
import com.nanova.language.meliya.domain.repository.LessonContentRepository
import com.nanova.language.meliya.domain.repository.LearnerProgressRepository
import com.nanova.language.meliya.domain.repository.AccountSettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindLanguageRepository(impl: LanguageRepositoryImpl): LanguageRepository
    @Binds @Singleton abstract fun bindPracticeRepository(impl: PracticeRepositoryImpl): PracticeRepository
    @Binds @Singleton abstract fun bindTutorRepository(impl: TutorRepositoryImpl): TutorRepository
    @Binds @Singleton abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository
    @Binds @Singleton abstract fun bindVocabularyRepository(impl: VocabularyRepositoryImpl): VocabularyRepository
    @Binds @Singleton abstract fun bindPremiumRepository(impl: PremiumRepositoryImpl): PremiumRepository
    @Binds @Singleton abstract fun bindOnboardingRepository(impl: OnboardingRepositoryImpl): OnboardingRepository
    @Binds @Singleton abstract fun bindConversationRepository(impl: ConversationRepositoryImpl): ConversationRepository
    @Binds @Singleton abstract fun bindNotificationRepository(impl: NotificationRepositoryImpl): NotificationRepository
    @Binds @Singleton abstract fun bindAppLanguageRepository(impl: AppLanguageRepositoryImpl): AppLanguageRepository
    @Binds @Singleton abstract fun bindDayStreakRepository(impl: RemoteDayStreakRepositoryImpl): DayStreakRepository
    @Binds @Singleton abstract fun bindLearningPlanRepository(impl: MockLearningPlanRepositoryImpl): LearningPlanRepository
    @Binds @Singleton abstract fun bindFlashcardRepository(impl: RemoteFlashcardRepositoryImpl): FlashcardRepository
    @Binds @Singleton abstract fun bindLessonRoadmapRepository(impl: LessonRoadmapRepositoryImpl): LessonRoadmapRepository
    @Binds @Singleton abstract fun bindLessonContentRepository(impl: LessonContentRepositoryImpl): LessonContentRepository
    @Binds @Singleton abstract fun bindLearnerProgressRepository(impl: LearnerProgressRepositoryImpl): LearnerProgressRepository
    @Binds @Singleton abstract fun bindAccountSettingsRepository(impl: MockAccountSettingsRepositoryImpl): AccountSettingsRepository
}
