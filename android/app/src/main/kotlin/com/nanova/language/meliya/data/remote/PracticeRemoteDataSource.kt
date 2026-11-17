package com.nanova.language.meliya.data.remote

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PracticeRemoteDataSource @Inject constructor(private val api: PraktikaApiService) {
    suspend fun fetchDashboard(): PracticeDashboardDto = api.getPracticeDashboard()
}
