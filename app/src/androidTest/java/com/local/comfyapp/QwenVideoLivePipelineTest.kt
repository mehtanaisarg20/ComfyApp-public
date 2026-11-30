package com.local.comfyapp

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class QwenVideoLivePipelineTest {
    @Test fun completedPhysicalJobHasOneDurablePlayableResult() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val job = checkNotNull(VideoJobStore.read(context.filesDir)) { "No completed live job is checkpointed." }
        assertEquals(VideoJobState.Completed.name, job.getString("videoState"))
        assertTrue(job.getBoolean("resultStored"))
        val resultId = job.getLong("resultId")
        val history = JSONArray(context.getSharedPreferences("comfyapp", Context.MODE_PRIVATE)
            .getString("history_items", "[]") ?: "[]")
        val matches = (0 until history.length()).mapNotNull { history.optJSONObject(it) }
            .filter { it.optLong("id") == resultId && it.optString("mediaType") == "Video" }
        assertEquals(1, matches.size)
        val result = File(matches.single().getString("resultPath"))
        assertTrue(result.isFile && result.length() > 0L)
        val retriever = android.media.MediaMetadataRetriever()
        try {
            retriever.setDataSource(result.absolutePath)
            assertEquals("320", retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH))
            assertEquals("320", retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT))
            val duration = retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            assertTrue("Output must be within one frame of 2 seconds: $duration ms", duration in 1917L..2084L)
            assertTrue(retriever.getFrameAtTime(0, android.media.MediaMetadataRetriever.OPTION_CLOSEST) != null)
        } finally {
            retriever.release()
        }
    }

    @Test fun encryptedPreviewRunsAgainstConfiguredComfyUi() = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val prefs = context.getSharedPreferences("comfyapp", Context.MODE_PRIVATE)
        val address = InstrumentationRegistry.getArguments().getString("comfy.address")
            ?: throw AssertionError("Pass -e comfy.address <laptop-ip>:8188.")
        val jobId = UUID.randomUUID().toString()
        val oldPrefs = prefs.all.toMap()
        val oldJob = VideoJobStore.read(context.filesDir)
        val testDir = File(context.filesDir, "comfy_video_edits/$jobId").apply { mkdirs() }
        val frames = File(testDir, "source_frames").apply { mkdirs() }
        try {
            for (index in 0 until 24) {
                val bitmap = Bitmap.createBitmap(640, 640, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                canvas.drawColor(Color.rgb(60, 82, 106))
                canvas.drawCircle(320f + index * 2f, 300f, 90f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(218, 90, 54)
                })
                File(frames, "frame_${index.toString().padStart(2, '0')}.png").outputStream().use {
                    assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
                bitmap.recycle()
            }
            val sourceVideo = File(testDir, "qa-source.mp4")
            encodeQwenVideoFrames(frames, sourceVideo, 320, 320) { false }
            val job = JSONObject().put("schemaVersion", VideoJobRecord.VERSION).put("jobId", jobId)
                .put("resultId", VideoJobRecord.stableResultId(jobId)).put("video", sourceVideo.absolutePath)
                .put("reference", "").put("mode", QwenVideoMode.EditAnything.name)
                .put("prompt", "Make the orange circle blue; keep motion and background unchanged.")
                .put("trim", 0).put("seed", 1337).put("nextFrame", 0)
                .put("started", System.currentTimeMillis()).put("createdAt", System.currentTimeMillis())
                .put("intent", "preview").put("videoState", VideoJobState.Previewing.name)
                .put("serverAddress", address).put("preserveAudio", false)
                .put("temporalStrategy", QwenTemporalStrategy.Independent.name)
            VideoJobStore.write(context.filesDir, job)
            prefs.edit().putString("comfy_address", address).putString("qwen_video_job", job.toString())
                .putString("qwen_video_stage", "preview").commit()
            context.startForegroundService(Intent(context, ComfyKeepAliveService::class.java).apply {
                action = ComfyKeepAliveService.ACTION_QWEN_VIDEO
            })
            val deadline = System.currentTimeMillis() + 10 * 60_000L
            while (System.currentTimeMillis() < deadline && prefs.getString("qwen_video_stage", "") !in setOf("ready", "failed")) {
                delay(1000)
            }
            assertEquals("ready", prefs.getString("qwen_video_stage", ""))
            val previewPath = prefs.getString("qwen_video_preview_path", null)
            assertTrue("an encrypted ComfyUI result should be checkpointed on the phone", previewPath?.let(::File)?.isFile == true)
            assertTrue("a frame child should have been durably acknowledged", VideoJobStore.read(context.filesDir)
                ?.optJSONObject("pendingAck") == null)
        } finally {
            val editor = prefs.edit().clear()
            oldPrefs.forEach { (key, value) -> when (value) {
                is Boolean -> editor.putBoolean(key, value)
                is Float -> editor.putFloat(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is String -> editor.putString(key, value)
                is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
            } }
            editor.commit()
            if (oldJob != null) VideoJobStore.write(context.filesDir, oldJob)
            else File(context.filesDir, "qwen_video_job.json").delete()
            testDir.deleteRecursively()
        }
    }

    @Test fun encryptedFrameJobsCompleteAndPersistOneHistoryEntry() = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val prefs = context.getSharedPreferences("comfyapp", Context.MODE_PRIVATE)
        val address = InstrumentationRegistry.getArguments().getString("comfy.address")
            ?: prefs.getString("comfy_address", null)
            ?: throw AssertionError("Pass -e comfy.address <laptop-ip>:8188; emulator defaults are not used.")
        val jobId = UUID.randomUUID().toString()
        val testDir = File(context.filesDir, "comfy_video_edits/$jobId").apply { mkdirs() }
        val frames = File(testDir, "source_frames").apply { mkdirs() }
        for (index in 0 until 24) {
            val bitmap = Bitmap.createBitmap(640, 640, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.rgb(84, 111, 132))
            canvas.drawRect(256f + index, 256f, 384f + index, 384f,
                Paint().apply { color = Color.rgb(220, 90, 54) })
            File(frames, "frame_${index.toString().padStart(2, '0')}.png").outputStream().use {
                assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
            bitmap.recycle()
        }
        val sourceVideo = File(testDir, "synthetic-source.mp4")
        encodeQwenVideoFrames(frames, sourceVideo, 320, 320) { false }
        val resultId = VideoJobRecord.stableResultId(jobId)
        val job = JSONObject().put("schemaVersion", VideoJobRecord.VERSION).put("jobId", jobId)
            .put("resultId", resultId).put("video", sourceVideo.absolutePath).put("reference", "")
            .put("mode", QwenVideoMode.EditAnything.name).put("prompt", "Turn the small orange square red; keep everything else unchanged.")
            .put("trim", 0).put("seed", 1337).put("nextFrame", 0).put("started", System.currentTimeMillis())
            .put("intent", "preview").put("videoState", VideoJobState.Previewing.name)
            .put("serverAddress", address).put("preserveAudio", true)
            .put("temporalStrategy", QwenTemporalStrategy.Previous.name)
        VideoJobStore.write(context.filesDir, job)
        prefs.edit().putString("comfy_address", address).putString("qwen_video_job", job.toString())
            .putString("qwen_video_stage", "preview").remove("qwen_video_child_index")
            .remove("qwen_video_child_prompt").remove("qwen_video_child_request")
            .remove("qwen_video_child_key").remove("qwen_video_pending_ack").commit()

        fun start() = context.startForegroundService(Intent(context, ComfyKeepAliveService::class.java).apply {
            action = ComfyKeepAliveService.ACTION_QWEN_VIDEO
        })
        start()
        suspend fun waitFor(vararg stages: String) {
            val deadline = System.currentTimeMillis() + 45 * 60_000L
            while (System.currentTimeMillis() < deadline) {
                val record = VideoJobStore.read(context.filesDir)
                val state = runCatching { VideoJobState.valueOf(record?.optString("videoState").orEmpty()) }.getOrNull()
                val stage = state?.let(VideoJobRecord::legacyStage) ?: (prefs.getString("qwen_video_stage", "") ?: "")
                if (stage == "failed") throw AssertionError(record?.optString("status") ?: prefs.getString("qwen_video_status", "job failed"))
                if (stage in stages) return
                delay(2000)
            }
            throw AssertionError("Timed out in video stage ${prefs.getString("qwen_video_stage", "")}: ${prefs.getString("qwen_video_status", "")}")
        }

        waitFor("ready")
        val previewPath = prefs.getString("qwen_video_preview_path", null)
        assertTrue("preview frame should be checkpointed on device", previewPath?.let(::File)?.isFile == true)
        val readyJob = JSONObject(prefs.getString("qwen_video_job", "") ?: "")
            .put("intent", "render").put("videoState", VideoJobState.Rendering.name)
        VideoJobStore.write(context.filesDir, readyJob)
        prefs.edit().putString("qwen_video_job", readyJob.toString()).putString("qwen_video_stage", "render").commit()
        start()
        waitFor("complete")
        assertEquals(resultId, prefs.getLong("qwen_video_result_id", 0L))
        val history = JSONArray(prefs.getString("history_items", "[]") ?: "[]")
        val matches = (0 until history.length()).mapNotNull { history.optJSONObject(it) }
            .filter { it.optLong("id") == resultId && it.optString("mediaType") == "Video" }
        assertEquals("one recovered/completed job should create one history record", 1, matches.size)
        assertTrue("video output must exist", File(matches.single().getString("resultPath")).isFile)
    }
}
