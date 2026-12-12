package com.local.comfyapp

import org.junit.Assert.assertEquals
import org.junit.Test

class GenerationQueueSnapshotTest {
    @Test
    fun requestSnapshotPreservesNullablePathsAndWorkflowSettings() {
        val request = GenerationRequest(
            modelFamily = ModelFamily.QwenImage21,
            workflowMode = WorkflowMode.Qwen21CreateFast,
            imagePath = "",
            poseImagePath = null,
            prompt = "red kite",
            negative = "text",
            steps = 8,
            cfg = 1f,
            megapixels = 1f,
            denoise = 1f,
            seed = "1337",
            lora1Enabled = false,
            selectedLora1 = "unused-one.safetensors",
            lora1Strength = 0f,
            lora2Enabled = false,
            selectedLora2 = "unused-two.safetensors",
            lora2Strength = 0f,
            qwenPerformanceProfile = QwenPerformanceProfile.Fast,
            qwen21CacheMode = Qwen21CacheMode.AutoInt8,
            qwenOptionalExtra1Enabled = true,
            qwenOptionalSelectedExtra1 = "custom.safetensors",
            qwenOptionalExtra1Strength = 0.65f,
            qwen21ReferencePaths = listOf("/private/reference-a.png", "/private/reference-b.png"),
            qwen21ReferenceRoles = listOf("identity", "clothing"),
            videoPath = null,
            maskStrokes = encodeMaskStrokes(listOf(MaskStroke(false, .1f, listOf(MaskPoint(.2f, .3f)))))
        )

        assertEquals(request, decodeQueuedRequest(encodeQueuedRequest(request)))
    }

    @Test
    fun olderQueueRecordDefaultsToNoMask() {
        assertEquals("", decodeQueuedRequest(org.json.JSONObject()).maskStrokes)
    }
}
