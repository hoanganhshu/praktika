package com.nanova.language.meliya.data.remote

import javax.inject.Inject

/**
 * Thin, provider-neutral client boundary for generated avatar speech.
 *
 * Audio playback intentionally remains separate: callers must only play a URL after the server
 * reports READY. This keeps Google/provider details and credentials entirely on the backend.
 */
class TtsAudioRemoteDataSource @Inject constructor(
    private val api: PraktikaApiService
) {
    suspend fun request(
        text: String,
        languageCode: String,
        avatarKey: String,
        speakingRate: Double? = null,
        emotion: String? = null
    ): TtsAudioStatusDto = api.requestTtsAudio(
        TtsAudioRequest(
            text = text,
            languageCode = languageCode,
            avatarKey = avatarKey,
            speakingRate = speakingRate,
            emotion = emotion
        )
    )

    suspend fun status(cacheKey: String): TtsAudioStatusDto = api.getTtsAudioStatus(cacheKey)
}
