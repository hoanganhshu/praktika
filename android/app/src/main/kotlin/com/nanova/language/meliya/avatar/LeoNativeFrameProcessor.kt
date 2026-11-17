package com.nanova.language.meliya.avatar

import android.graphics.Bitmap
import java.nio.ByteBuffer

/** Native hot path: crop/resize/NCHW and full-frame compositing without temporary Bitmaps. */
internal object LeoNativeFrameProcessor {
    init {
        System.loadLibrary("leo_frame_processor")
    }

    external fun cropToNchw(
        frame: Bitmap,
        left: Int,
        top: Int,
        size: Int,
        modelSide: Int,
        output: FloatArray,
    )

    external fun compositeNchw(
        frame: Bitmap,
        left: Int,
        top: Int,
        size: Int,
        modelSide: Int,
        generated: FloatArray,
    )

    external fun yuv420ToArgb(
        yBuffer: ByteBuffer,
        uBuffer: ByteBuffer,
        vBuffer: ByteBuffer,
        width: Int,
        height: Int,
        yRowStride: Int,
        yPixelStride: Int,
        uRowStride: Int,
        uPixelStride: Int,
        vRowStride: Int,
        vPixelStride: Int,
        output: Bitmap,
    )
}
