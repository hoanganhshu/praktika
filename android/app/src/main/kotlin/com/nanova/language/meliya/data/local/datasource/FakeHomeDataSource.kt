package com.nanova.language.meliya.data.local.datasource

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.nanova.language.meliya.data.local.dto.PracticeCatalogDto
import com.nanova.language.meliya.data.local.dto.UserProfileDto
import com.nanova.language.meliya.data.local.dto.VocabularyCatalogDto
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeHomeDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    fun getPracticeCatalog(): PracticeCatalogDto {
        val root = context.assets.open("mock/learning_data.json").bufferedReader().use { JsonParser.parseReader(it).asJsonObject }
        return checkNotNull(gson.fromJson(root.get("practice"), PracticeCatalogDto::class.java)) {
            "Mock JSON section could not be parsed: practice"
        }
    }
    fun getUserProfile(): UserProfileDto {
        val root = context.assets.open("mock/learning_data.json").bufferedReader().use { JsonParser.parseReader(it).asJsonObject }
        return checkNotNull(gson.fromJson(root.get("profile"), UserProfileDto::class.java)) {
            "Mock JSON section could not be parsed: profile"
        }
    }
    fun getVocabulary(): VocabularyCatalogDto {
        val root = context.assets.open("mock/learning_data.json").bufferedReader().use { JsonParser.parseReader(it).asJsonObject }
        return checkNotNull(gson.fromJson(root.get("vocabulary"), VocabularyCatalogDto::class.java)) {
            "Mock JSON section could not be parsed: vocabulary"
        }
    }

    private fun <T> read(path: String, type: Class<T>): T {
        val json = context.assets.open(path).bufferedReader().use { it.readText() }
        return checkNotNull(gson.fromJson(json, type)) { "Mock JSON could not be parsed: $path" }
    }
}
