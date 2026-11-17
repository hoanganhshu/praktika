package com.nanova.language.meliya.data.repository

import com.nanova.language.meliya.data.local.UserPreferencesDataSource
import com.nanova.language.meliya.data.local.datasource.FakeHomeDataSource
import com.nanova.language.meliya.domain.model.VocabularyFlashcard
import com.nanova.language.meliya.domain.repository.FlashcardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/** Local review queue sourced from the unfinished vocabulary node in learning_data.json. */
@Singleton
class RemoteFlashcardRepositoryImpl @Inject constructor(
    private val fakeHomeDataSource: FakeHomeDataSource,
    private val preferences: UserPreferencesDataSource
) : FlashcardRepository {
    private val cards = MutableStateFlow<List<VocabularyFlashcard>>(emptyList())

    override fun observeCardsForToday(): Flow<List<VocabularyFlashcard>> = cards.asStateFlow()
        .onStart { refreshLocalQueue() }

    override suspend fun toggleBookmark(cardId: String) {
        preferences.toggleSavedVocabulary(cardId)
        cards.update { current -> current.map { card ->
            if (card.id == cardId) card.copy(isBookmarked = !card.isBookmarked) else card
        } }
    }

    override suspend fun review(cardId: String, quality: Int) {
        require(quality in 0..5) { "quality must be between 0 and 5" }
        cards.update { current -> current.filterNot { it.id == cardId } }
    }

    private fun refreshLocalQueue() {
        val catalog = fakeHomeDataSource.getVocabulary()
        val dueIds = catalog.todayWordIds.toSet()
        cards.value = catalog.words
            .filter { catalog.currentLearningNodeId in it.sourceNodeIds }
            .filter { dueIds.isEmpty() || it.id in dueIds }
            .sortedBy { catalog.todayWordIds.indexOf(it.id).let { index -> if (index < 0) Int.MAX_VALUE else index } }
            .map { word ->
            VocabularyFlashcard(
                id = word.id,
                word = word.word,
                phonetic = word.phonetic,
                definition = word.definition.ifBlank { word.vietnameseMeaning },
                vietnameseMeaning = word.vietnameseMeaning
            )
        }
    }
}
