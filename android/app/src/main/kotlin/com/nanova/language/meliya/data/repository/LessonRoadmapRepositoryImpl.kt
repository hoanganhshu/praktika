package com.nanova.language.meliya.data.repository

import com.nanova.language.meliya.data.local.datasource.FakeLessonRoadmapDataSource
import com.nanova.language.meliya.data.mapper.LessonRoadmapMapper
import com.nanova.language.meliya.domain.model.LessonRoadmap
import com.nanova.language.meliya.domain.repository.LessonRoadmapRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LessonRoadmapRepositoryImpl @Inject constructor(
    private val localDataSource: FakeLessonRoadmapDataSource,
    private val mapper: LessonRoadmapMapper
) : LessonRoadmapRepository {
    override fun observeRoadmap(): Flow<LessonRoadmap> = flow {
        // HSK1 is currently product-owned JSON. Backend sync is deliberately disabled until the
        // database, seed import and production content contract are ready.
        val studyPlan = localDataSource.getStudyPlan()
        val lessons = localDataSource.getLessons()
        emit(mapper.map(studyPlan, lessons))
    }.flowOn(Dispatchers.IO)
}
