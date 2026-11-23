package com.nanova.language.meliya.avatar

/** All character-specific assets required by the on-device lip-sync pipeline. */
data class AvatarRuntimeProfile(
    val key: String,
    val idleVideoAsset: String,
    val idleBoxesAsset: String,
    val idleVideoFrames: Int,
    val cropSize: Int,
    val modelProfiles: List<LeoAvatarContract.ModelProfile>,
)

object AvatarCatalog {
    private val leo = AvatarRuntimeProfile(
        key = "leo",
        idleVideoAsset = "avatars/leo_idle_24fps.mp4",
        idleBoxesAsset = "avatars/leo_idle_boxes.csv",
        idleVideoFrames = 240,
        cropSize = 204,
        modelProfiles = LeoAvatarContract.MODEL_PROFILES,
    )
    private val stella = AvatarRuntimeProfile(
        key = "stella",
        idleVideoAsset = "avatars/stella_idle_24fps.mp4",
        idleBoxesAsset = "avatars/stella_idle_boxes.csv",
        idleVideoFrames = 240,
        cropSize = 221,
        modelProfiles = listOf(
            LeoAvatarContract.ModelProfile(
                key = "stella_128",
                version = "stella-compact-128-best-v1",
                imageSize = 128,
                modelAsset = "models/stella_lipsync_compact_128_best_fp32.tflite",
                idleCropAsset = null,
            ),
            LeoAvatarContract.ModelProfile(
                key = "stella_224",
                version = "stella-compact-224-best-v1",
                imageSize = 224,
                modelAsset = "models/stella_lipsync_compact_224_best_fp32.tflite",
                idleCropAsset = null,
            )
        ),
    )

    fun require(key: String): AvatarRuntimeProfile = when (key) {
        stella.key -> stella
        else -> leo
    }
}
