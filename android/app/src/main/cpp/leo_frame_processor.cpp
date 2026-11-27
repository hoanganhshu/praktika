#include <jni.h>
#include <android/bitmap.h>
#include <algorithm>
#include <cmath>
#include <cstdint>

namespace {
struct LockedBitmap {
    JNIEnv* env;
    jobject bitmap;
    AndroidBitmapInfo info{};
    void* pixels = nullptr;
    LockedBitmap(JNIEnv* e, jobject b) : env(e), bitmap(b) {
        if (AndroidBitmap_getInfo(env, bitmap, &info) != ANDROID_BITMAP_RESULT_SUCCESS ||
            info.format != ANDROID_BITMAP_FORMAT_RGBA_8888 ||
            AndroidBitmap_lockPixels(env, bitmap, &pixels) != ANDROID_BITMAP_RESULT_SUCCESS) {
            env->ThrowNew(env->FindClass("java/lang/IllegalArgumentException"),
                          "Expected lockable ARGB_8888 bitmap");
            pixels = nullptr;
        }
    }
    ~LockedBitmap() { if (pixels) AndroidBitmap_unlockPixels(env, bitmap); }
};

inline float channel(uint32_t p, int shift) { return float((p >> shift) & 0xff); }
inline float lerp(float a, float b, float t) { return a + (b - a) * t; }

uint32_t bilinearPixel(const LockedBitmap& image, float x, float y) {
    x = std::clamp(x, 0.0f, float(image.info.width - 1));
    y = std::clamp(y, 0.0f, float(image.info.height - 1));
    const int x0 = int(std::floor(x)), y0 = int(std::floor(y));
    const int x1 = std::min(x0 + 1, int(image.info.width - 1));
    const int y1 = std::min(y0 + 1, int(image.info.height - 1));
    const float tx = x - x0, ty = y - y0;
    auto row = [&](int py) { return reinterpret_cast<const uint32_t*>(
        static_cast<const uint8_t*>(image.pixels) + py * image.info.stride); };
    const uint32_t p00 = row(y0)[x0], p10 = row(y0)[x1];
    const uint32_t p01 = row(y1)[x0], p11 = row(y1)[x1];
    auto sample = [&](int shift) {
        return lerp(lerp(channel(p00, shift), channel(p10, shift), tx),
                    lerp(channel(p01, shift), channel(p11, shift), tx), ty);
    };
    const int r = int(std::round(sample(0)));
    const int g = int(std::round(sample(8)));
    const int b = int(std::round(sample(16)));
    return 0xff000000u | uint32_t(b << 16) | uint32_t(g << 8) | uint32_t(r);
}
}

extern "C" JNIEXPORT void JNICALL
Java_com_nanova_language_meliya_avatar_LeoNativeFrameProcessor_cropToNchw(
    JNIEnv* env, jobject, jobject bitmap, jint left, jint top, jint size,
    jint modelSide, jfloatArray output) {
    LockedBitmap frame(env, bitmap);
    if (!frame.pixels || modelSide <= 0 ||
        env->GetArrayLength(output) != 3 * modelSide * modelSide) return;
    jfloat* dst = env->GetFloatArrayElements(output, nullptr);
    const int plane = modelSide * modelSide;
    for (int y = 0; y < modelSide; ++y) {
        const float sy = top + ((y + 0.5f) * size / modelSide) - 0.5f;
        for (int x = 0; x < modelSide; ++x) {
            const float sx = left + ((x + 0.5f) * size / modelSide) - 0.5f;
            const uint32_t p = bilinearPixel(frame, sx, sy);
            const int i = y * modelSide + x;
            dst[i] = channel(p, 0);
            dst[plane + i] = channel(p, 8);
            dst[2 * plane + i] = channel(p, 16);
        }
    }
    env->ReleaseFloatArrayElements(output, dst, 0);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nanova_language_meliya_avatar_LeoNativeFrameProcessor_compositeNchw(
    JNIEnv* env, jobject, jobject bitmap, jint left, jint top, jint size,
    jint modelSide, jfloatArray generated) {
    LockedBitmap frame(env, bitmap);
    if (!frame.pixels || modelSide <= 0 ||
        env->GetArrayLength(generated) != 3 * modelSide * modelSide) return;
    jfloat* src = env->GetFloatArrayElements(generated, nullptr);
    const int plane = modelSide * modelSide;
    for (int y = 0; y < size; ++y) {
        auto* row = reinterpret_cast<uint32_t*>(static_cast<uint8_t*>(frame.pixels) +
                                                (top + y) * frame.info.stride);
        const float sy = ((y + 0.5f) * modelSide / size) - 0.5f;
        const int y0 = std::clamp(int(std::floor(sy)), 0, modelSide - 1);
        const int y1 = std::min(y0 + 1, modelSide - 1);
        const float ty = sy - std::floor(sy);
        for (int x = 0; x < size; ++x) {
            const float sx = ((x + 0.5f) * modelSide / size) - 0.5f;
            const int x0 = std::clamp(int(std::floor(sx)), 0, modelSide - 1);
            const int x1 = std::min(x0 + 1, modelSide - 1);
            const float tx = sx - std::floor(sx);
            auto sample = [&](int base) {
                return lerp(lerp(src[base + y0*modelSide+x0], src[base + y0*modelSide+x1], tx),
                            lerp(src[base + y1*modelSide+x0], src[base + y1*modelSide+x1], tx), ty);
            };
            const int r = std::clamp(int(std::round(sample(0))), 0, 255);
            const int g = std::clamp(int(std::round(sample(plane))), 0, 255);
            const int b = std::clamp(int(std::round(sample(2*plane))), 0, 255);
            row[left + x] = 0xff000000u | uint32_t(b << 16) | uint32_t(g << 8) | uint32_t(r);
        }
    }
    env->ReleaseFloatArrayElements(generated, src, JNI_ABORT);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nanova_language_meliya_avatar_LeoNativeFrameProcessor_compositeNchwBlended(
    JNIEnv* env, jobject, jobject bitmap, jint left, jint top, jint size,
    jint modelSide, jfloatArray generated, jboolean mouthOnly) {
    LockedBitmap frame(env, bitmap);
    if (!frame.pixels || modelSide <= 0 || size <= 0 || left < 0 || top < 0 ||
        left + size > int(frame.info.width) || top + size > int(frame.info.height) ||
        env->GetArrayLength(generated) != 3 * modelSide * modelSide) return;
    jfloat* src = env->GetFloatArrayElements(generated, nullptr);
    const int plane = modelSide * modelSide;
    const float feather = std::max(8.0f, size * 0.08f);
    const float cx = size * 0.5f;
    const float cy = size * 0.36f;
    const float rx = size * 0.36f;
    const float ry = size * 0.24f;
    for (int y = 0; y < size; ++y) {
        auto* row = reinterpret_cast<uint32_t*>(static_cast<uint8_t*>(frame.pixels) +
                                                (top + y) * frame.info.stride);
        const float sy = ((y + 0.5f) * modelSide / size) - 0.5f;
        const int y0 = std::clamp(int(std::floor(sy)), 0, modelSide - 1);
        const int y1 = std::min(y0 + 1, modelSide - 1);
        const float ty = sy - std::floor(sy);
        for (int x = 0; x < size; ++x) {
            float cov;
            if (mouthOnly) {
                const float dx = (x - cx) / rx;
                const float dy = (y - cy) / ry;
                const float dist = std::sqrt(dx * dx + dy * dy);
                if (dist >= 1.0f) continue;
                cov = std::clamp((1.0f - dist) / 0.35f, 0.0f, 1.0f);
            } else {
                const int edge = std::min(std::min(x, y), std::min(size - 1 - x, size - 1 - y));
                cov = std::clamp(edge / feather, 0.0f, 1.0f);
            }
            cov = cov * cov * (3.0f - 2.0f * cov);
            if (cov <= 0.001f) continue;

            const float sx = ((x + 0.5f) * modelSide / size) - 0.5f;
            const int x0 = std::clamp(int(std::floor(sx)), 0, modelSide - 1);
            const int x1 = std::min(x0 + 1, modelSide - 1);
            const float tx = sx - std::floor(sx);
            auto sample = [&](int base) {
                return lerp(lerp(src[base + y0*modelSide+x0], src[base + y0*modelSide+x1], tx),
                            lerp(src[base + y1*modelSide+x0], src[base + y1*modelSide+x1], tx), ty);
            };
            const float sr = std::clamp(sample(0), 0.0f, 255.0f);
            const float sg = std::clamp(sample(plane), 0.0f, 255.0f);
            const float sb = std::clamp(sample(2*plane), 0.0f, 255.0f);
            const uint32_t bg = row[left + x];
            const float br = channel(bg, 0);
            const float bg_c = channel(bg, 8);
            const float bb = channel(bg, 16);
            const int r = std::clamp(int(std::round(lerp(br, sr, cov))), 0, 255);
            const int g = std::clamp(int(std::round(lerp(bg_c, sg, cov))), 0, 255);
            const int b = std::clamp(int(std::round(lerp(bb, sb, cov))), 0, 255);
            row[left + x] = 0xff000000u | uint32_t(b << 16) | uint32_t(g << 8) | uint32_t(r);
        }
    }
    env->ReleaseFloatArrayElements(generated, src, JNI_ABORT);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nanova_language_meliya_avatar_LeoNativeFrameProcessor_compositeNchwFeathered(
    JNIEnv* env, jobject, jobject bitmap, jint left, jint top, jint size,
    jint modelSide, jfloatArray generated, jint featherPx) {
    LockedBitmap frame(env, bitmap);
    if (!frame.pixels || modelSide <= 0 || size <= 0 || left < 0 || top < 0 ||
        left + size > int(frame.info.width) || top + size > int(frame.info.height) ||
        env->GetArrayLength(generated) != 3 * modelSide * modelSide) return;
    jfloat* src = env->GetFloatArrayElements(generated, nullptr);
    const int plane = modelSide * modelSide;
    const float feather = float(std::max(1, int(featherPx)));
    for (int y = 0; y < size; ++y) {
        auto* row = reinterpret_cast<uint32_t*>(static_cast<uint8_t*>(frame.pixels) +
                                                (top + y) * frame.info.stride);
        const float sy = ((y + 0.5f) * modelSide / size) - 0.5f;
        const int y0 = std::clamp(int(std::floor(sy)), 0, modelSide - 1);
        const int y1 = std::min(y0 + 1, modelSide - 1);
        const float ty = sy - std::floor(sy);
        for (int x = 0; x < size; ++x) {
            const float sx = ((x + 0.5f) * modelSide / size) - 0.5f;
            const int x0 = std::clamp(int(std::floor(sx)), 0, modelSide - 1);
            const int x1 = std::min(x0 + 1, modelSide - 1);
            const float tx = sx - std::floor(sx);
            auto sample = [&](int base) {
                return lerp(lerp(src[base + y0*modelSide+x0], src[base + y0*modelSide+x1], tx),
                            lerp(src[base + y1*modelSide+x0], src[base + y1*modelSide+x1], tx), ty);
            };
            const int r = std::clamp(int(std::round(sample(0))), 0, 255);
            const int g = std::clamp(int(std::round(sample(plane))), 0, 255);
            const int b = std::clamp(int(std::round(sample(2*plane))), 0, 255);
            const int edge = std::min(std::min(x, y), std::min(size - 1 - x, size - 1 - y));
            // Bitmap.Config.ARGB_8888 is premultiplied on Android. Writing an
            // opaque RGB value with a small alpha produces a bright rectangular
            // halo once ImageView blends the overlay over TextureView. Use a
            // smooth alpha ramp and premultiply its colour channels first.
            float coverage = std::clamp(edge / feather, 0.0f, 1.0f);
            coverage = coverage * coverage * (3.0f - 2.0f * coverage);
            const uint32_t a = uint32_t(std::round(255.0f * coverage));
            const uint32_t pr = uint32_t(std::round(r * coverage));
            const uint32_t pg = uint32_t(std::round(g * coverage));
            const uint32_t pb = uint32_t(std::round(b * coverage));
            row[left + x] = (a << 24) | (pb << 16) | (pg << 8) | pr;
        }
    }
    env->ReleaseFloatArrayElements(generated, src, JNI_ABORT);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nanova_language_meliya_avatar_LeoNativeFrameProcessor_yuv420ToArgb(
    JNIEnv* env, jobject,
    jobject yBuffer, jobject uBuffer, jobject vBuffer,
    jint width, jint height,
    jint yRowStride, jint yPixelStride,
    jint uRowStride, jint uPixelStride,
    jint vRowStride, jint vPixelStride,
    jobject outputBitmap) {
    auto* yData = static_cast<const uint8_t*>(env->GetDirectBufferAddress(yBuffer));
    auto* uData = static_cast<const uint8_t*>(env->GetDirectBufferAddress(uBuffer));
    auto* vData = static_cast<const uint8_t*>(env->GetDirectBufferAddress(vBuffer));
    if (!yData || !uData || !vData || width <= 0 || height <= 0) {
        env->ThrowNew(env->FindClass("java/lang/IllegalArgumentException"),
                      "YUV planes must be direct non-empty buffers");
        return;
    }
    LockedBitmap output(env, outputBitmap);
    if (!output.pixels || int(output.info.width) != width ||
        int(output.info.height) != height) return;

    for (int row = 0; row < height; ++row) {
        auto* dst = reinterpret_cast<uint32_t*>(
            static_cast<uint8_t*>(output.pixels) + row * output.info.stride);
        const int chromaRow = row >> 1;
        for (int column = 0; column < width; ++column) {
            const int chromaColumn = column >> 1;
            int y = int(yData[row * yRowStride + column * yPixelStride]) - 16;
            const int u = int(uData[chromaRow * uRowStride +
                                    chromaColumn * uPixelStride]) - 128;
            const int v = int(vData[chromaRow * vRowStride +
                                    chromaColumn * vPixelStride]) - 128;
            y = std::max(0, y);
            const int y1192 = 1192 * y;
            const int red = std::clamp(y1192 + 1634 * v, 0, 262143);
            const int green = std::clamp(y1192 - 833 * v - 400 * u, 0, 262143);
            const int blue = std::clamp(y1192 + 2066 * u, 0, 262143);
            const uint32_t r = uint32_t((red >> 10) & 0xff);
            const uint32_t g = uint32_t((green >> 10) & 0xff);
            const uint32_t b = uint32_t((blue >> 10) & 0xff);
            // RGBA_8888 bytes on little-endian Android: R, G, B, A.
            dst[column] = 0xff000000u | (b << 16) | (g << 8) | r;
        }
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_nanova_language_meliya_avatar_LeoNativeFrameProcessor_nv21ToArgb(
    JNIEnv* env, jobject, jbyteArray nv21, jint width, jint height,
    jobject outputBitmap) {
    if (width <= 0 || height <= 0 || env->GetArrayLength(nv21) < width * height * 3 / 2) return;
    LockedBitmap output(env, outputBitmap);
    if (!output.pixels || int(output.info.width) != width || int(output.info.height) != height) return;
    auto* data = reinterpret_cast<const uint8_t*>(env->GetByteArrayElements(nv21, nullptr));
    const int ySize = width * height;
    for (int row = 0; row < height; ++row) {
        auto* dst = reinterpret_cast<uint32_t*>(
            static_cast<uint8_t*>(output.pixels) + row * output.info.stride);
        const int chromaRow = (row >> 1) * width;
        for (int column = 0; column < width; ++column) {
            const int chroma = ySize + chromaRow + (column & ~1);
            const int y = std::max(0, int(data[row * width + column]) - 16);
            const int v = int(data[chroma]) - 128;
            const int u = int(data[chroma + 1]) - 128;
            const int y1192 = 1192 * y;
            const uint32_t r = uint32_t((std::clamp(y1192 + 1634 * v, 0, 262143) >> 10) & 0xff);
            const uint32_t g = uint32_t((std::clamp(y1192 - 833 * v - 400 * u, 0, 262143) >> 10) & 0xff);
            const uint32_t b = uint32_t((std::clamp(y1192 + 2066 * u, 0, 262143) >> 10) & 0xff);
            dst[column] = 0xff000000u | (b << 16) | (g << 8) | r;
        }
    }
    env->ReleaseByteArrayElements(nv21, reinterpret_cast<jbyte*>(const_cast<uint8_t*>(data)), JNI_ABORT);
}

extern "C" JNIEXPORT void JNICALL
Java_com_nanova_language_meliya_avatar_LeoNativeFrameProcessor_yuv420CropToNchw(
    JNIEnv* env, jobject,
    jobject yBuffer, jobject uBuffer, jobject vBuffer,
    jint width, jint height,
    jint yRowStride, jint yPixelStride,
    jint uRowStride, jint uPixelStride,
    jint vRowStride, jint vPixelStride,
    jint left, jint top, jint size, jint modelSide, jfloatArray output) {
    auto* yData = static_cast<const uint8_t*>(env->GetDirectBufferAddress(yBuffer));
    auto* uData = static_cast<const uint8_t*>(env->GetDirectBufferAddress(uBuffer));
    auto* vData = static_cast<const uint8_t*>(env->GetDirectBufferAddress(vBuffer));
    if (!yData || !uData || !vData || width <= 0 || height <= 0 || size <= 0 || modelSide <= 0 ||
        env->GetArrayLength(output) != 3 * modelSide * modelSide) return;
    jfloat* dst = env->GetFloatArrayElements(output, nullptr);
    const int plane = modelSide * modelSide;
    auto sample = [&](int sx, int sy, int channelIndex) -> float {
        sx = std::clamp(sx, 0, int(width) - 1);
        sy = std::clamp(sy, 0, int(height) - 1);
        const int cy = sy >> 1;
        const int cx = sx >> 1;
        const int yy = std::max(0, int(yData[sy * yRowStride + sx * yPixelStride]) - 16);
        const int u = int(uData[cy * uRowStride + cx * uPixelStride]) - 128;
        const int v = int(vData[cy * vRowStride + cx * vPixelStride]) - 128;
        const int y1192 = 1192 * yy;
        if (channelIndex == 0) return float(std::clamp((y1192 + 1634 * v) >> 10, 0, 255));
        if (channelIndex == 1) return float(std::clamp((y1192 - 833 * v - 400 * u) >> 10, 0, 255));
        return float(std::clamp((y1192 + 2066 * u) >> 10, 0, 255));
    };
    for (int oy = 0; oy < modelSide; ++oy) {
        const float sy = top + ((oy + 0.5f) * size / modelSide) - 0.5f;
        const int y0 = std::clamp(int(std::floor(sy)), 0, int(height) - 1);
        const int y1 = std::min(y0 + 1, int(height) - 1);
        const float ty = sy - std::floor(sy);
        for (int ox = 0; ox < modelSide; ++ox) {
            const float sx = left + ((ox + 0.5f) * size / modelSide) - 0.5f;
            const int x0 = std::clamp(int(std::floor(sx)), 0, int(width) - 1);
            const int x1 = std::min(x0 + 1, int(width) - 1);
            const float tx = sx - std::floor(sx);
            auto interpolate = [&](int channel) {
                return lerp(lerp(sample(x0, y0, channel), sample(x1, y0, channel), tx),
                            lerp(sample(x0, y1, channel), sample(x1, y1, channel), tx), ty);
            };
            const int i = oy * modelSide + ox;
            dst[i] = interpolate(0);
            dst[plane + i] = interpolate(1);
            dst[2 * plane + i] = interpolate(2);
        }
    }
    env->ReleaseFloatArrayElements(output, dst, 0);
}
