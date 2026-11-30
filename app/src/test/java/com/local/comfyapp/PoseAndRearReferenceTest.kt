package com.local.comfyapp

import java.io.File
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class PoseAndRearReferenceTest {
    @Test fun prunaPoseReplacementUsesActionAsCanvasAndIdentityAsSecondReference() {
        val graph = JSONObject(File("src/main/assets/qwen_21_pose_api.json").readText())
        configureQwen21PrunaPoseReplacementGraph(
            graph,
            actionImageName = "action.png",
            replacementImageName = "replacement.png",
            skeletonEnabled = true
        )
        val conditioning = graph.getJSONObject("8").getJSONObject("inputs")
        assertEquals("action.png", graph.getJSONObject("1").getJSONObject("inputs").getString("image"))
        assertEquals("replacement.png", graph.getJSONObject("2").getJSONObject("inputs").getString("image"))
        assertEquals("4", conditioning.getJSONArray("images.image_1").getString(0))
        assertEquals("13", conditioning.getJSONArray("images.image_2").getString(0))
        assertEquals("3", conditioning.getJSONArray("images.image_3").getString(0))
        val pose = graph.getJSONObject("3").getJSONObject("inputs")
        assertEquals("1", pose.getJSONArray("image").getString(0))
        assertEquals("disable", pose.getString("detect_face"))
        assertEquals("enable", pose.getString("detect_hand"))
    }

    @Test fun prunaPoseReplacementCanRemoveSkeletonNodeAndPromptRoleTogether() {
        val graph = JSONObject(File("src/main/assets/qwen_21_pose_api.json").readText())
        configureQwen21PrunaPoseReplacementGraph(graph, "action.png", "replacement.png", skeletonEnabled = false)
        val conditioning = graph.getJSONObject("8").getJSONObject("inputs")
        assertFalse(graph.has("3"))
        assertFalse(conditioning.has("images.image_3"))
        val prompt = buildQwen21PrunaPoseReplacementPrompt("preserve the red jacket", skeletonEnabled = false)
        assertFalse(prompt.contains("<image3>"))
        assertTrue(prompt.contains("from <image1>"))
        assertTrue(prompt.endsWith("Additional direction: preserve the red jacket"))
    }

    @Test fun prunaPoseReplacementPromptAssignsActionAndAppearanceRoles() {
        val prompt = buildQwen21PrunaPoseReplacementPrompt("", skeletonEnabled = true)
        assertTrue(prompt.startsWith("Replace the person in <image1> with the person from <image2>"))
        assertTrue(prompt.contains("guided by <image3>"))
        assertTrue(prompt.contains("Preserve the scene, framing, camera, and lighting of <image1>"))
        assertTrue(prompt.contains("not an overlay or an additional person"))
    }

    @Test fun prunaPoseGraphKeepsOptionalLoraChainsValidAcrossToggleCombinations() {
        listOf(
            false to false,
            true to false,
            false to true,
            true to true
        ).forEach { (first, second) ->
            val graph = JSONObject(File("src/main/assets/qwen_21_pose_api.json").readText())
            configureQwen21PrunaPoseReplacementGraph(graph, "action.png", "replacement.png", skeletonEnabled = true)
            applyQwen21OptionalLoras(graph, first, "first.safetensors", 0.6f, second, "second.safetensors", 0.4f)
            applyQwen21FastAcceleration(graph, alreadyPruna = false)
            val cacheModel = graph.getJSONObject("9").getJSONObject("inputs").getJSONArray("model")
            assertEquals("43", cacheModel.getString(0))
            assertEquals("comfy kitchen attention", graph.getJSONObject("43").getJSONObject("inputs").getString("attention"))
            val acceleration = graph.getJSONObject("42").getJSONObject("inputs")
            assertEquals("p_qwen_image_2.1_8step_v0.1_comfyui.safetensors", acceleration.getString("lora_name"))
            val expectedOptionalTail = when {
                first && second -> "41"
                first -> "40"
                second -> "41"
                else -> "5"
            }
            assertEquals(expectedOptionalTail, acceleration.getJSONArray("model").getString(0))
            (40..43).forEach { id ->
                val node = graph.optJSONObject(id.toString())
                if (node != null) {
                    val upstream = node.getJSONObject("inputs").optJSONArray("model")?.optString(0)
                    if (upstream != null) assertTrue("Dangling model link $upstream", graph.has(upstream))
                }
            }
        }
    }

    @Test fun posePhotoSwitchChangesActualConditioningAndCanToggleRepeatedly() {
        val graph = JSONObject(File("src/main/assets/qwen_21_pose_api.json").readText())
        repeat(3) {
            configureQwen21PoseReference(graph, true)
            assertFalse(graph.has("3"))
            assertEquals("13", graph.getJSONObject("8").getJSONObject("inputs").getJSONArray("images.image_2").getString(0))
            assertEquals("2", graph.getJSONObject("13").getJSONObject("inputs").getJSONArray("image").getString(0))
            configureQwen21PoseReference(graph, false)
            assertFalse(graph.has("13"))
            assertEquals("3", graph.getJSONObject("8").getJSONObject("inputs").getJSONArray("images.image_2").getString(0))
            val detector = graph.getJSONObject("3")
            assertEquals("DWPreprocessor", detector.getString("class_type"))
            assertEquals("disable", detector.getJSONObject("inputs").getString("detect_face"))
            assertEquals("enable", detector.getJSONObject("inputs").getString("detect_hand"))
            assertEquals("2", detector.getJSONObject("inputs").getJSONArray("image").getString(0))
        }
    }

    @Test fun rearViewUsesRearCanvasAndRetainsFrontIdentityReference() {
        assertTrue(humanCreatorUsesBackCanvas("Back view, full body"))
        assertFalse(humanCreatorUsesBackCanvas("Front-left three-quarter view, full body"))
        for (nativeTags in listOf(false, true)) {
            val prompt = buildHumanCreatorPanelPrompt("Alex", "Back view, full body", "blue studio", nativeTags)
            val front = if (nativeTags) "<image2>" else "Picture 2"
            val back = if (nativeTags) "<image1>" else "Picture 1"
            assertTrue(prompt.contains("$front is the front-view identity reference"))
            assertTrue(prompt.contains("Use $back as the canvas"))
            assertTrue(prompt.contains("faces away from the camera"))
            assertTrue(prompt.contains("blue studio"))
            assertEquals(!nativeTags, prompt.contains("<sks>"))
        }
    }

    @Test fun posePromptDescribesTheSelectedConditionAndAllowsBodyMovement() {
        for (photo in listOf(true, false)) {
            val prompt = buildQwenPoseTransferPrompt("keep the jacket", photo, true)
            assertEquals(!photo, prompt.contains("pose keypoint map"))
            assertTrue(prompt.contains("<image1>"))
            assertTrue(prompt.contains("<image2>"))
            assertTrue(prompt.contains("garment folds move naturally"))
            assertFalse(prompt.contains("framing, and lighting"))
            assertTrue(prompt.endsWith("Additional direction: keep the jacket"))
        }
    }
}
