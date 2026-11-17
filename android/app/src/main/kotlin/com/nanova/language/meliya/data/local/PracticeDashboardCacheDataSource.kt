package com.nanova.language.meliya.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.nanova.language.meliya.data.remote.PracticeDashboardDto
import com.google.gson.Gson
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PracticeDashboardCacheDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val gson: Gson
) {
    suspend fun read(): PracticeDashboardDto? {
        val json = dataStore.data.first()[DASHBOARD_CACHE] ?: return null
        return runCatching { gson.fromJson(json, PracticeDashboardDto::class.java) }.getOrNull()
    }

    suspend fun write(dashboard: PracticeDashboardDto) {
        dataStore.edit { it[DASHBOARD_CACHE] = gson.toJson(dashboard) }
    }

    private companion object {
        val DASHBOARD_CACHE = stringPreferencesKey("practice_dashboard_cache")
    }
}
