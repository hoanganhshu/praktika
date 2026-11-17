package com.nanova.language.meliya.domain.usecase

import com.nanova.language.meliya.domain.model.NotificationPreferences
import com.nanova.language.meliya.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetNotificationPreferencesUseCase @Inject constructor(
    private val repository: NotificationRepository
) {
    operator fun invoke(): Flow<NotificationPreferences> = repository.getNotificationPreferences()
}

class SetStreakReminderUseCase @Inject constructor(
    private val repository: NotificationRepository
) {
    suspend operator fun invoke(enabled: Boolean) = repository.setStreakReminder(enabled)
}

class SetDailyReminderUseCase @Inject constructor(
    private val repository: NotificationRepository
) {
    suspend operator fun invoke(enabled: Boolean) = repository.setDailyReminder(enabled)
}

class SetSmartReminderUseCase @Inject constructor(
    private val repository: NotificationRepository
) {
    suspend operator fun invoke(enabled: Boolean) = repository.setSmartReminder(enabled)
}

class SetWordOfDayReminderUseCase @Inject constructor(
    private val repository: NotificationRepository
) {
    suspend operator fun invoke(enabled: Boolean) = repository.setWordOfDayReminder(enabled)
}
