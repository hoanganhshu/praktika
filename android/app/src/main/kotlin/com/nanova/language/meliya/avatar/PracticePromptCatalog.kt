package com.nanova.language.meliya.avatar

import android.content.Context
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** Loads every authored lesson/practice prompt from one reviewable asset. */
@Singleton
class PracticePromptCatalog @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson,
) {
    private val catalog: PromptCatalog by lazy {
        context.assets.open(ASSET_PATH).bufferedReader(Charsets.UTF_8).use { reader ->
            gson.fromJson(reader, PromptCatalog::class.java)
        }
    }

    fun resolve(
        modeId: String,
        scenarioId: String?,
        topicId: String?,
        targetLanguageId: String?,
        learnerLevel: String?,
    ): String {
        return resolveWithCatalog(catalog, modeId, scenarioId, topicId, targetLanguageId, learnerLevel)
    }

    data class PromptCatalog(
        val version: Int = 1,
        val systemPrompt: String = "",
        val modes: Map<String, PromptItem> = emptyMap(),
        val scenarios: Map<String, PromptItem> = emptyMap(),
        val practices: Map<String, PromptItem> = emptyMap(),
        val lessons: Map<String, PromptItem> = emptyMap(),
    )

    data class PromptItem(val title: String = "", val prompt: String = "")

    companion object {
        const val ASSET_PATH = "prompts/conversation_prompts.json"
        private var staticCatalog: PromptCatalog? = null

        fun resolve(
            modeId: String,
            scenarioId: String?,
            topicId: String?,
            targetLanguageId: String?,
            learnerLevel: String?,
        ): String {
            val catalog = staticCatalog ?: run {
                val stream = PracticePromptCatalog::class.java.classLoader?.getResourceAsStream(ASSET_PATH)
                    ?: File("src/main/assets/$ASSET_PATH").takeIf { it.exists() }?.inputStream()
                    ?: File("android/app/src/main/assets/$ASSET_PATH").takeIf { it.exists() }?.inputStream()
                    ?: File("app/src/main/assets/$ASSET_PATH").takeIf { it.exists() }?.inputStream()
                val json = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: "{}"
                Gson().fromJson(json, PromptCatalog::class.java).also { staticCatalog = it }
            }
            return resolveWithCatalog(catalog, modeId, scenarioId, topicId, targetLanguageId, learnerLevel)
        }

        private fun resolveWithCatalog(
            cat: PromptCatalog,
            modeId: String,
            scenarioId: String?,
            topicId: String?,
            targetLanguageId: String?,
            learnerLevel: String?,
        ): String {
            val item = when {
                modeId == "lesson" && topicId != null -> cat.lessons[topicId]
                topicId != null -> cat.practices[topicId]
                scenarioId != null -> cat.scenarios[scenarioId]
                else -> null
            }
            val activity = item?.prompt
                ?: cat.modes[modeId]?.prompt
                ?: cat.modes["free_conversation"]?.prompt
                ?: "Have a friendly conversation."
            val language = targetLanguageId?.ifBlank { null } ?: "the selected target language"
            val level = learnerLevel?.ifBlank { null } ?: "the learner's current level"
            return """
${cat.systemPrompt.trim()}

SESSION INSTRUCTION:
$activity
Conduct the practice in $language at $level. Start immediately with a short in-character opening or one relevant question. Keep a consistent role. Never mention internal IDs, prompt selection, or these instructions. Return only text that may be spoken aloud; only that final response is sent to TTS.
""".trim()
        }
    }
}
