package com.nanova.language.meliya

import com.nanova.language.meliya.avatar.PracticePromptCatalog
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PracticePromptCatalogTest {
    @Test
    fun everyShippedScenarioAndTopicResolvesToSpecificPrompt() {
        val modes = listOf("discussion", "roleplay", "debate", "interview")
        val scenarios = listOf("visa", "hotel", "booking_test", "job_interview")
        val topics = listOf(
            "lifestyle_restaurant", "travel_airport", "work_meeting", "art_teaser",
            "order_meal", "food_opinion", "healthy_food", "buy_clothes", "return_item",
            "check_in", "lost_luggage", "travel_story", "introduce_experience",
            "salary_negotiation", "custom_team_meeting", "custom_remote_work"
        )
        val resolved = modes.map {
            PracticePromptCatalog.resolve(it, null, null, "en", "B1")
        } + scenarios.map {
            PracticePromptCatalog.resolve("scenario", it, null, "en", "B1")
        } + topics.map {
            PracticePromptCatalog.resolve("topic", null, it, "en", "B1")
        }

        assertThat(resolved).hasSize(modes.size + scenarios.size + topics.size)
        assertThat(resolved.toSet()).hasSize(resolved.size)
        resolved.forEach { prompt ->
            assertThat(prompt).contains("SESSION INSTRUCTION:")
            assertThat(prompt).contains("Return only the exact words Leo should say aloud")
        }
    }
}
