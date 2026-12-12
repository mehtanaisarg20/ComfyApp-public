package com.local.comfyapp

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GenerationFavoritesTest {
    @Test
    fun favoriteKeepsPromptModelAndLoraButDropsPrivateMediaPaths() {
        val request = GenerationRequest(
            modelFamily = ModelFamily.QwenImage21,
            workflowMode = WorkflowMode.Qwen21CreateFast,
            imagePath = "private/source.jpg",
            poseImagePath = "private/pose.jpg",
            prompt = "Keep the subject, change the jacket",
            negative = "blur",
            steps = 8,
            cfg = 1f,
            megapixels = 1f,
            denoise = 1f,
            seed = "1337",
            lora1Enabled = true,
            selectedLora1 = "style.safetensors",
            lora1Strength = 0.7f,
            lora2Enabled = false,
            selectedLora2 = "unused.safetensors",
            lora2Strength = 0f,
            qwen21ReferencePaths = listOf("private/identity.jpg"),
            sheetDesignerReferencePaths = listOf("private/sheet.jpg"),
            maskStrokes = "private-mask-data"
        )

        val favorite = createGenerationFavorite("Daily edit", encodeGenerationSnapshot(request))!!
        val saved = JSONObject(favorite.snapshot)
        val restored = decodeQueuedRequest(saved)

        assertEquals("Daily edit", favorite.name)
        assertEquals(request.modelFamily, restored.modelFamily)
        assertEquals(request.workflowMode, restored.workflowMode)
        assertEquals(request.prompt, restored.prompt)
        assertEquals(request.selectedLora1, restored.selectedLora1)
        assertEquals(request.lora1Strength, restored.lora1Strength)
        assertEquals("", restored.imagePath)
        assertEquals(null, restored.poseImagePath)
        assertTrue(restored.qwen21ReferencePaths.isEmpty())
        assertTrue(restored.sheetDesignerReferencePaths.isEmpty())
        assertEquals("", restored.maskStrokes)
        assertFalse(favorite.snapshot.contains("private/"))
    }

    @Test
    fun namedFavoritesRoundTripAndBlankNamesAreRejected() {
        val request = GenerationRequest(
            modelFamily = ModelFamily.Flux2Klein9B,
            workflowMode = WorkflowMode.FluxEdit,
            imagePath = "",
            poseImagePath = null,
            prompt = "Studio portrait",
            negative = "",
            steps = 8,
            cfg = 1f,
            megapixels = 1f,
            denoise = 1f,
            seed = "",
            lora1Enabled = false,
            selectedLora1 = "None",
            lora1Strength = 0f,
            lora2Enabled = false,
            selectedLora2 = "None",
            lora2Strength = 0f
        )
        assertEquals(null, createGenerationFavorite("  ", encodeGenerationSnapshot(request)))

        val favorite = createGenerationFavorite("Portrait", encodeGenerationSnapshot(request))!!
        val loaded = decodeGenerationFavorites(encodeGenerationFavorites(listOf(favorite)))
        assertEquals(listOf(favorite), loaded)
    }
}
