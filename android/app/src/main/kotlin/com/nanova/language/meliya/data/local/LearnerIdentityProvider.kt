package com.nanova.language.meliya.data.local

import com.nanova.language.meliya.data.remote.CreateLearnerRequest
import com.nanova.language.meliya.data.remote.PraktikaApiService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/** Provides one anonymous development learner per installation until server auth replaces it. */
@Singleton
class LearnerIdentityProvider @Inject constructor(
    private val api: PraktikaApiService,
    private val preferences: UserPreferencesDataSource
) {
    private val creationMutex = Mutex()

    suspend fun getOrCreateId(): String = creationMutex.withLock {
        preferences.learnerId.first() ?: run {
            val createdId = api.createLearner(CreateLearnerRequest()).id
            preferences.setLearnerId(createdId)
            createdId
        }
    }
}
