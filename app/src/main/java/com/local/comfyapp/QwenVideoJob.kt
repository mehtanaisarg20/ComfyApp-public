package com.local.comfyapp

import android.util.AtomicFile
import org.json.JSONObject
import java.io.File
import java.util.UUID

internal enum class VideoJobState {
    Preparing, Previewing, AwaitingApproval, Rendering, Pausing, Paused,
    Reconnecting, Encoding, Cancelling, Cancelled, Completed, Failed
}

internal fun isQwenVideoBusyStage(stage: String): Boolean = stage in setOf(
    "preview", "render", "pausing", "paused", "reconnecting", "encoding", "cancelling"
)

internal fun isQwenVideoHdrTransfer(transfer: Int?): Boolean =
    transfer == android.media.MediaFormat.COLOR_TRANSFER_ST2084 ||
        transfer == android.media.MediaFormat.COLOR_TRANSFER_HLG

internal object VideoJobRecord {
    const val VERSION = 4

    fun migrate(legacy: JSONObject, serverAddress: String): JSONObject {
        val job = JSONObject(legacy.toString())
        if (!job.has("schemaVersion")) {
            val oldStage = job.optString("stage", "")
            val preferenceStage = job.optString("legacyStage", "")
            val stage = (if (oldStage.isNotBlank()) oldStage else preferenceStage).ifBlank { "preview" }
            job.put("intent", if (stage == "preview" || stage == "ready") "preview" else "render")
            job.put("videoState", stateForLegacy(stage).name)
            job.put("resumeState", if (stage == "pausing" || stage == "paused") "Rendering" else "")
            job.put("schemaVersion", VERSION)
        }
        if (!job.has("serverAddress")) job.put("serverAddress", serverAddress)
        if (!job.has("resultId")) job.put("resultId", stableResultId(job.optString("jobId")))
        if (!job.has("preflightDone")) job.put("preflightDone", false)
        if (!job.has("createdAt")) job.put("createdAt", job.optLong("started", System.currentTimeMillis()))
        if (!job.has("submissionState")) job.put("submissionState", "idle")
        if (!job.has("cancelRequested")) job.put("cancelRequested", false)
        if (!job.has("pipelineVersion")) job.put("pipelineVersion", 1)
        job.put("schemaVersion", VERSION)
        return job
    }

    fun stateForLegacy(value: String): VideoJobState = when (value) {
        "preview" -> VideoJobState.Previewing
        "ready" -> VideoJobState.AwaitingApproval
        "render" -> VideoJobState.Rendering
        "pausing" -> VideoJobState.Pausing
        "paused" -> VideoJobState.Paused
        "cancelling" -> VideoJobState.Cancelling
        "complete", "completed" -> VideoJobState.Completed
        "cancelled", "canceled" -> VideoJobState.Cancelled
        "failed" -> VideoJobState.Failed
        "reconnecting" -> VideoJobState.Reconnecting
        "encoding" -> VideoJobState.Encoding
        else -> VideoJobState.Preparing
    }

    fun legacyStage(state: VideoJobState): String = when (state) {
        VideoJobState.AwaitingApproval -> "ready"
        VideoJobState.Previewing, VideoJobState.Preparing -> "preview"
        VideoJobState.Rendering, VideoJobState.Reconnecting -> "render"
        VideoJobState.Pausing -> "pausing"
        VideoJobState.Paused -> "paused"
        VideoJobState.Encoding -> "encoding"
        VideoJobState.Cancelling -> "cancelling"
        VideoJobState.Completed -> "complete"
        VideoJobState.Cancelled -> "cancelled"
        VideoJobState.Failed -> "failed"
    }

    fun active(state: VideoJobState): Boolean = state !in setOf(
        VideoJobState.Completed, VideoJobState.Cancelled, VideoJobState.Failed
    )

    fun migrateLegacyCredentials(job: JSONObject, legacy: JSONObject): JSONObject {
        if (!job.has("child")) {
            val index = legacy.optInt("childIndex", -1)
            val prompt = legacy.optString("childPrompt").takeIf { it.isNotBlank() }
            val request = legacy.optString("childRequest").takeIf { it.isNotBlank() }
            val key = legacy.optString("childKey").takeIf { it.isNotBlank() }
            if (index >= 0 && prompt != null && request != null && key != null) {
                job.put("child", JSONObject().put("frame", index).put("promptId", prompt)
                    .put("requestId", request).put("key", key).put("submissionState", "submitted"))
            }
        }
        if (!job.has("pendingAck")) {
            val ack = legacy.optJSONObject("pendingAck")
            if (ack != null) job.put("pendingAck", JSONObject(ack.toString()))
        }
        return job
    }

    fun stableResultId(jobId: String): Long = runCatching {
        UUID.fromString(jobId).leastSignificantBits and Long.MAX_VALUE
    }.getOrDefault(jobId.hashCode().toLong() and Long.MAX_VALUE)
}

internal object VideoJobStore {
    private const val FILE_NAME = "qwen_video_job.json"

    fun read(directory: File): JSONObject? = runCatching {
        val atomic = AtomicFile(File(directory, FILE_NAME))
        if (!atomic.baseFile.exists()) return null
        JSONObject(atomic.openRead().bufferedReader(Charsets.UTF_8).use { it.readText() })
    }.getOrElse { throw IllegalStateException("Saved video job is damaged; recovery data was retained.", it) }

    fun write(directory: File, job: JSONObject) {
        val atomic = AtomicFile(File(directory, FILE_NAME))
        val stream = atomic.startWrite()
        try {
            stream.write(job.toString().toByteArray(Charsets.UTF_8))
            stream.fd.sync()
            atomic.finishWrite(stream)
        } catch (error: Throwable) {
            atomic.failWrite(stream)
            throw error
        }
    }

    fun migrateAndWrite(directory: File, legacy: JSONObject, serverAddress: String): JSONObject {
        val old = read(directory)?.takeIf { it.optString("jobId") == legacy.optString("jobId") }
        return VideoJobRecord.migrate(old ?: legacy, serverAddress).also { write(directory, it) }
    }
}
