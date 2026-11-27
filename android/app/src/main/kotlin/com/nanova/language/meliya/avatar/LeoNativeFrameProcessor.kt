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

    external fun compositeNchwBlended(
        frame: Bitmap,
        left: Int,
        top: Int,
        size: Int,
        modelSide: Int,
        generated: FloatArray,
        mouthOnly: Boolean,
    )

    /**
     * Composite onto a transparent full-size overlay. The original decoded
     * video remains below it, so the live path avoids copying every source
     * pixel from YUV to ARGB on every frame. The feather removes the visible
     * rectangular crop boundary.
     */
    external fun compositeNchwFeathered(
        overlay: Bitmap,
        left: Int,
        top: Int,
        size: Int,
        modelSide: Int,
        generated: FloatArray,
        featherPx: Int,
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

    /** Convert the detached NV21 decoder buffer into an ARGB display frame. */
    external fun nv21ToArgb(
        nv21: ByteArray,
        width: Int,
        height: Int,
        output: Bitmap,
    )

    /**
     * Hot live path: sample just the tracked face box from MediaCodec's YUV
     * planes.  Converting the full 1248x704 source frame first costs more
     * than the 128px lip model itself on mid-range phones.
     */
    external fun yuv420CropToNchw(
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
        left: Int,
        top: Int,
        size: Int,
        modelSide: Int,
        output: FloatArray,
    )
}
