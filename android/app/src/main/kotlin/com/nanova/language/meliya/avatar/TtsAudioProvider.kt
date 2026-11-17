package com.nanova.language.meliya.avatar

/**
 * Provider-neutral TTS boundary. A Google Cloud implementation can be added
 * later without changing the Leo prompt, model, or lip-sync runtime.
 */
interface TtsAudioProvider {
    suspend fun synthesize(
        text: String,
        languageCode: String,
        avatarKey: String = LeoAvatarContract.AVATAR_KEY,
    ): SynthesizedSpeech
}

data class SynthesizedSpeech(
    /** Normalized [-1, 1], mono, exactly 24 kHz. */
    val pcm24kMono: FloatArray,
    val spokenText: String,
    val languageCode: String,
)
