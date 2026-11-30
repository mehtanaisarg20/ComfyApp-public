package com.local.comfyapp

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QwenVideoJobTest {
    @Test
    fun readyAndFailedStagesExposeTheirActionInsteadOfCancel() {
        assertFalse(isQwenVideoBusyStage("ready"))
        assertFalse(isQwenVideoBusyStage("failed"))
        listOf("preview", "render", "pausing", "paused", "reconnecting", "encoding", "cancelling")
            .forEach { assertTrue("$it must remain non-editable while active", isQwenVideoBusyStage(it)) }
    }

    @Test fun hdrTransferFunctionsAreRejectedButSdrAndUnknownAreAllowed() {
        assertTrue(isQwenVideoHdrTransfer(android.media.MediaFormat.COLOR_TRANSFER_ST2084))
        assertTrue(isQwenVideoHdrTransfer(android.media.MediaFormat.COLOR_TRANSFER_HLG))
        assertFalse(isQwenVideoHdrTransfer(android.media.MediaFormat.COLOR_TRANSFER_SDR_VIDEO))
        assertFalse(isQwenVideoHdrTransfer(null))
    }

    @Test fun migratesLegacyPreviewAndKeepsExistingInputs() {
        val legacy = JSONObject().put("jobId", "00000000-0000-0000-0000-000000000123")
            .put("video", "phone-video.mp4").put("trim", 1200).put("nextFrame", 4)
        val migrated = VideoJobRecord.migrate(legacy, "192.168.1.2:8188")
        assertEquals(VideoJobRecord.VERSION, migrated.getInt("schemaVersion"))
        assertEquals("preview", migrated.getString("intent"))
        assertEquals("phone-video.mp4", migrated.getString("video"))
        assertEquals(4, migrated.getInt("nextFrame"))
        assertEquals(1, migrated.getInt("pipelineVersion"))
        assertEquals("192.168.1.2:8188", migrated.getString("serverAddress"))
        assertEquals(VideoJobRecord.stableResultId(migrated.getString("jobId")), migrated.getLong("resultId"))
    }

    @Test fun mapsAllPersistedStatesToExistingUiStages() {
        assertEquals("ready", VideoJobRecord.legacyStage(VideoJobState.AwaitingApproval))
        assertEquals("encoding", VideoJobRecord.legacyStage(VideoJobState.Encoding))
        assertEquals("cancelling", VideoJobRecord.legacyStage(VideoJobState.Cancelling))
        assertEquals(VideoJobState.Reconnecting, VideoJobRecord.stateForLegacy("reconnecting"))
        assertNotEquals(VideoJobRecord.legacyStage(VideoJobState.Completed), VideoJobRecord.legacyStage(VideoJobState.Failed))
    }

    @Test fun stableResultIdSurvivesProcessRestarts() {
        val id = VideoJobRecord.stableResultId("00000000-0000-0000-0000-000000000123")
        assertTrue(id > 0L)
        assertEquals(id, VideoJobRecord.stableResultId("00000000-0000-0000-0000-000000000123"))
    }

    @Test fun cancelledStateIsTerminalAndDoesNotMapBackToPreview() {
        assertEquals(VideoJobState.Cancelled, VideoJobRecord.stateForLegacy("cancelled"))
        assertEquals("cancelled", VideoJobRecord.legacyStage(VideoJobState.Cancelled))
        assertFalse(VideoJobRecord.active(VideoJobState.Cancelled))
        assertFalse(VideoJobRecord.active(VideoJobState.Completed))
    }

    @Test fun migratesLegacyChildCredentialsAndPendingReceiptIntoJobRecord() {
        val job = JSONObject().put("jobId", "job").put("schemaVersion", VideoJobRecord.VERSION)
        val legacy = JSONObject().put("childIndex", 7).put("childPrompt", "prompt-uuid")
            .put("childRequest", "request-id").put("childKey", "protected-key")
            .put("pendingAck", JSONObject().put("frame", 6).put("token", "result-token"))
        VideoJobRecord.migrateLegacyCredentials(job, legacy)
        assertEquals(7, job.getJSONObject("child").getInt("frame"))
        assertEquals("prompt-uuid", job.getJSONObject("child").getString("promptId"))
        assertEquals("protected-key", job.getJSONObject("child").getString("key"))
        assertEquals("result-token", job.getJSONObject("pendingAck").getString("token"))
    }

    @Test fun newPoseGridJobsAreVersionedWithoutRewritingLegacyPipeline() {
        val legacy = VideoJobRecord.migrate(JSONObject().put("jobId", "old"), "host:8188")
        val next = VideoJobRecord.migrate(JSONObject().put("jobId", "new").put("pipelineVersion", 2), "host:8188")
        assertEquals(1, legacy.getInt("pipelineVersion"))
        assertEquals(2, next.getInt("pipelineVersion"))
    }

    @Test fun migrationPreservesUnknownPipelineAndRecoveryFields() {
        val legacy = JSONObject().put("jobId", "job").put("pipelineVersion", 7)
            .put("acceptedFrames", org.json.JSONArray().put(2).put(3))
            .put("child", JSONObject().put("frame", 4).put("requestId", "request"))
        val migrated = VideoJobRecord.migrate(legacy, "host:8188")
        assertEquals(7, migrated.getInt("pipelineVersion"))
        assertEquals(2, migrated.getJSONArray("acceptedFrames").length())
        assertEquals("request", migrated.getJSONObject("child").getString("requestId"))
    }
}
