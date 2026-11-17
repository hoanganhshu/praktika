package com.nanova.language.meliya.data.repository

import com.nanova.language.meliya.data.remote.PraktikaApiService
import com.nanova.language.meliya.domain.model.LessonConversationSeed
import com.nanova.language.meliya.domain.model.LessonConversationLine
import com.nanova.language.meliya.domain.model.LessonPracticeActivity
import com.nanova.language.meliya.domain.model.LessonVocabularyEntry
import com.nanova.language.meliya.domain.model.LessonSentenceEntry
import com.nanova.language.meliya.domain.model.LessonGrammarEntry
import com.nanova.language.meliya.domain.repository.LessonContentRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LessonContentRepositoryImpl @Inject constructor(
    private val api: PraktikaApiService
) : LessonContentRepository {
    override suspend fun getConversationSeed(lessonId: String): LessonConversationSeed {
        val lesson = api.getLearningLesson(lessonId)
        val dialogue = lesson.dialogue.map { line ->
            LessonConversationLine(
                id = line.id,
                sender = if (line.learnerTurn) "user" else "tutor",
                text = line.chineseText,
                translation = line.vietnameseText
            )
        }
        val fallback = lesson.sentences.map { sentence ->
            LessonConversationLine(sentence.id, "tutor", sentence.chineseText, sentence.vietnameseText)
        }
        return LessonConversationSeed(
            lessonTitle = lesson.title,
            hintPrompt = lesson.dialogue.firstOrNull { it.learnerTurn }?.vietnameseText
                ?: lesson.learningObjective,
            messages = (dialogue.ifEmpty { fallback }),
            activities = lesson.activities.map { activity ->
                val options = (activity.content["options"] as? List<*>)
                    ?.mapNotNull { it as? String }.orEmpty()
                LessonPracticeActivity(
                    id = activity.id,
                    type = activity.activityType,
                    instructionVi = activity.instructionVi,
                    prompt = activity.content["promptVi"] as? String ?: activity.content["word"] as? String,
                    options = options,
                    correctIndex = (activity.content["correctIndex"] as? Number)?.toInt(),
                    targetText = activity.content["targetText"] as? String,
                    targetPinyin = activity.content["targetPinyin"] as? String,
                    passScore = activity.passScore
                )
            },
            vocabulary = lesson.vocabulary.map { word ->
                LessonVocabularyEntry(word.simplified, word.pinyin, word.vietnameseMeaning, word.exampleZh, word.exampleVi)
            },
            sentences = lesson.sentences.map { sentence ->
                LessonSentenceEntry(sentence.chineseText, sentence.pinyin, sentence.vietnameseText)
            },
            grammar = lesson.grammar.map { grammar ->
                LessonGrammarEntry(grammar.title, grammar.explanationVi, grammar.pattern)
            }
        )
    }
}
