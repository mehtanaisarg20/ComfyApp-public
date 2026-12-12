package com.local.comfyapp

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QwenPoseStudioGraphTest {
    @Test fun graphUsesSecureCharacterReferenceAndMannequinPoseOnly() {
        val pose = "{\"kind\":\"vnccs-free-pose\",\"poseReference\":\"data:image/png;base64,AA==\"}"
        val graph = buildQwenPoseStudioGraph(pose, 25, 1.0, 17, 768, 1024)
        assertEquals(QWEN_POSE_STUDIO_LORA, graph.getJSONObject("3").getJSONObject("inputs").getString("lora_name"))
        assertEquals(pose, graph.getJSONObject("6").getJSONObject("inputs").getString("pose_json"))
        assertEquals("__comfyapp_secure_primary__", graph.getJSONObject("1").getJSONObject("inputs").getString("image"))
        assertFalse(graph.toString().contains("SaveImage"))
        val secured = transformWorkflowForSecureTransport(graph, "r", mapOf("__comfyapp_secure_primary__" to "primary"))
        assertEquals("ComfyAppSecureLoadImage", secured.getJSONObject("1").getString("class_type"))
        assertEquals("ComfyAppSecurePreviewImage", secured.getJSONObject("10").getString("class_type"))
    }

    @Test fun posePayloadMustBeJsonAndBounded() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            buildQwenPoseStudioGraph("not-json", 25, 1.0, 1, 1024, 1024)
        }
    }

    @Test fun fastProfileAddsPrunaToPoseModelWithoutChangingPoseConditioning() {
        val pose = "{\"kind\":\"vnccs-free-pose\",\"poseReference\":\"data:image/png;base64,AA==\"}"
        val graph = buildQwenPoseStudioGraph(pose, 8, 1.0, 17, 768, 1024)
        applyQwen21OptionalLoras(graph, false, "", 0f, false, "", 0f)
        applyQwenPoseStudioPruna(graph, enabled = true)

        assertEquals("FisherQwenFreePose", graph.getJSONObject("6").getString("class_type"))
        assertEquals(pose, graph.getJSONObject("6").getJSONObject("inputs").getString("pose_json"))
        assertEquals("SamplerCustom", graph.getJSONObject("8").getString("class_type"))
        assertEquals(QWEN21_PRUNA_8STEP_LORA, graph.getJSONObject("42").getJSONObject("inputs").getString("lora_name"))
        assertEquals(1.0, graph.getJSONObject("42").getJSONObject("inputs").getDouble("strength_model"), 0.0)
        assertEquals("3", graph.getJSONObject("42").getJSONObject("inputs").getJSONArray("model").getString(0))
        assertEquals(QWEN_POSE_STUDIO_LORA, graph.getJSONObject("3").getJSONObject("inputs").getString("lora_name"))
        assertEquals("comfy kitchen attention", graph.getJSONObject("43").getJSONObject("inputs").getString("attention"))
        assertEquals("43", graph.getJSONObject("7").getJSONObject("inputs").getJSONArray("model").getString(0))
        assertEquals(QWEN21_PRUNA_8STEP_SIGMAS, graph.getJSONObject("45").getJSONObject("inputs").getString("sigmas"))
        assertEquals(1.0, graph.getJSONObject("8").getJSONObject("inputs").getDouble("cfg"), 0.0)
        assertEquals("ComfyAppSecurePreviewImage", transformWorkflowForSecureTransport(
            graph, "pose-pruna-test", mapOf("__comfyapp_secure_primary__" to "primary")
        ).getJSONObject("10").getString("class_type"))
    }

    @Test fun explicitFastCatalogModeMapsToPoseStudioAndFixedEightSteps() {
        val original = WorkflowMode.Qwen21PoseStudio
        val fast = WorkflowMode.Qwen21PoseStudioFast
        assertTrue(original.isQwen21PoseStudio())
        assertTrue(fast.isQwen21PoseStudio())
        assertTrue(fast.isQwen21Fast())
        assertEquals(original, fast.qwen21OriginalMode())
        assertEquals(fast, original.qwen21FastMode())
        assertEquals(8, ModelFamily.QwenImage21.defaultStepsFor(fast))
        assertTrue(ModelFamily.QwenImage21.executionSummary(fast, QwenPerformanceProfile.Custom, 25).contains("fixed 8 steps"))
        assertTrue(ModelFamily.QwenImage21.workflowLabel(fast).contains("Pruna Experimental"))
        assertTrue(ModelFamily.QwenImage21.workflowDescription(fast).contains("stacked pose LoRA"))
        assertTrue(ModelFamily.QwenImage21.workflowDescription(fast).contains("quality not validated"))
    }
}
