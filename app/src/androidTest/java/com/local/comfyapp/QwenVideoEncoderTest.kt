package com.local.comfyapp

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.media.MediaMetadataRetriever
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class QwenVideoEncoderTest {
    @Test fun surfaceEncoderWritesTwentyFourTimedFramesAndCropsPadding() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val dir = File(context.cacheDir, "qwen-video-encoder-test").apply { mkdirs() }
        val output = File(dir, "roundtrip.mp4")
        try {
            for (index in 0 until 24) {
                val bitmap = Bitmap.createBitmap(640, 640, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                canvas.drawColor(Color.BLACK)
                val color = Color.rgb(200 + index % 40, 30 + index * 5, 70)
                canvas.drawRect(160f, 0f, 480f, 640f, Paint().apply { this.color = color })
                File(dir, "frame_${index.toString().padStart(2, '0')}.png").outputStream().use {
                    assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
                bitmap.recycle()
            }
            encodeQwenVideoFrames(dir, output, 320, 640) { false }
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(output.absolutePath)
                assertEquals("320", retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH))
                assertEquals("640", retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT))
                val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
                assertTrue("expected about 2 seconds, got $duration ms", duration in 1900L..2100L)
                val first = retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST)
                val last = retriever.getFrameAtTime(1_900_000L, MediaMetadataRetriever.OPTION_CLOSEST)
                assertTrue(first != null && last != null)
                assertTrue("last frame should differ from first", first!!.getPixel(160, 320) != last!!.getPixel(160, 320))
                first.recycle(); last.recycle()
            } finally { retriever.release() }
        } finally { dir.deleteRecursively() }
    }

    @Test fun encoderCancellationRemovesPartialOutput() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val dir = File(context.cacheDir, "qwen-video-cancel-test").apply { mkdirs() }
        val output = File(dir, "cancelled.mp4")
        try {
            for (index in 0 until 24) {
                val bitmap = Bitmap.createBitmap(640, 640, Bitmap.Config.ARGB_8888)
                bitmap.eraseColor(Color.DKGRAY)
                File(dir, "frame_${index.toString().padStart(2, '0')}.png").outputStream().use {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                }
                bitmap.recycle()
            }
            var checks = 0
            val result = runCatching { encodeQwenVideoFrames(dir, output, 640, 640) { ++checks > 5 } }
            assertTrue("cancel should interrupt encode", result.isFailure)
            assertFalse("cancelled encode must not leave a result", output.exists())
            assertFalse("cancelled encode must not leave a partial file", File(dir, "cancelled.mp4.part").exists())
        } finally { dir.deleteRecursively() }
    }
}
