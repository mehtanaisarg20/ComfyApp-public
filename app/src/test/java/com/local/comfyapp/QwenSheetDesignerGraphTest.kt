package com.local.comfyapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class QwenSheetDesignerGraphTest {
    @Test fun referenceSlotsAreOmittedWhenAbsent() {
        for (count in 0..3) {
            val graph = buildQwenSheetDesignerGraph("{}", count, 42, "model.safetensors", "encoder.safetensors")
            val inputs = graph.getJSONObject("6").getJSONObject("inputs")
            assertFalse(inputs.getBoolean("use_layout_image"))
            for (i in 1..3) assertEquals(i <= count, inputs.has("reference_image_$i"))
            assertFalse(graph.toString().contains("SaveImage"))
            val slots = mutableMapOf("__comfyapp_secure_primary__" to "primary")
            repeat(count) { slots["__comfyapp_secure_reference_${it + 1}__"] = "reference_${it + 1}" }
            val secure = transformWorkflowForSecureTransport(graph, "test-request", slots)
            assertEquals("ComfyAppSecureLoadImage", secure.getJSONObject("1").getString("class_type"))
            assertEquals("ComfyAppSecurePreviewImage", secure.getJSONObject("12").getString("class_type"))
            assertFalse(secure.toString().contains("\"class_type\":\"LoadImage\""))
        }
    }

    @Test fun rejectsUnsupportedReferenceCounts() {
        assertThrows(IllegalArgumentException::class.java) {
            buildQwenSheetDesignerGraph("{}", 4, 1, "model", "encoder")
        }
    }

    @Test fun legacyDesignerUsesNativeEncoderAndOrderedReferences() {
        val graph = buildQwenSheetDesignerGraph("{}", 2, 1, "model", "encoder", legacyV12 = true)
        assertEquals("QwenImage21CharacterSheetDesignerReferenceV12", graph.getJSONObject("6").getString("class_type"))
        val encoder = graph.getJSONObject("7")
        assertEquals("TextEncodeQwenImage21", encoder.getString("class_type"))
        assertEquals("6", encoder.getJSONObject("inputs").getJSONArray("images.image_1").getString(0))
        assertEquals(3, encoder.getJSONObject("inputs").getJSONArray("images.image_1").getInt(1))
        assertEquals("2", encoder.getJSONObject("inputs").getJSONArray("images.image_2").getString(0))
        assertEquals("21", encoder.getJSONObject("inputs").getJSONArray("images.image_3").getString(0))
        assertEquals("23", encoder.getJSONObject("inputs").getJSONArray("images.image_4").getString(0))
    }

    @Test fun v13EncoderGetsItsPlanAndSeparatedImageRoles() {
        val graph = buildQwenSheetDesignerGraph("{}", 1, 5, "model", "encoder")
        val inputs = graph.getJSONObject("7").getJSONObject("inputs")
        assertFalse(graph.getJSONObject("6").getJSONObject("inputs").getBoolean("use_layout_image"))
        assertEquals("6", inputs.getJSONArray("reference_plan").getString(0))
        assertEquals(5, inputs.getJSONArray("reference_plan").getInt(1))
        assertEquals("6", inputs.getJSONArray("layout_image").getString(0))
        assertEquals("2", inputs.getJSONArray("character_image").getString(0))
        assertEquals("21", inputs.getJSONArray("reference_image_1").getString(0))
    }

    @Test fun prunaProfileAddsAdapterSamplerAndAttentionForBothDesignerVersions() {
        for (legacy in listOf(false, true)) {
            val graph = buildQwenSheetDesignerGraph("{}", 1, 5, "model.safetensors", "encoder.safetensors",
                steps = 8, legacyV12 = legacy)
            applyQwen21OptionalLoras(graph, true, "style.safetensors", 0.4f, true, "detail.safetensors", 0.3f)
            applyQwenSheetDesignerPruna(graph, enabled = true)

            assertEquals("SamplerCustom", graph.getJSONObject("10").getString("class_type"))
            assertEquals(QWEN21_PRUNA_8STEP_LORA,
                graph.getJSONObject("42").getJSONObject("inputs").getString("lora_name"))
            assertEquals(1.0, graph.getJSONObject("42").getJSONObject("inputs").getDouble("strength_model"), 0.0)
            assertEquals("41", graph.getJSONObject("42").getJSONObject("inputs").getJSONArray("model").getString(0))
            assertEquals("42", graph.getJSONObject("43").getJSONObject("inputs").getJSONArray("model").getString(0))
            assertEquals("comfy kitchen attention", graph.getJSONObject("43").getJSONObject("inputs").getString("attention"))
            assertEquals("43", graph.getJSONObject("9").getJSONObject("inputs").getJSONArray("model").getString(0))
            assertEquals("44", graph.getJSONObject("10").getJSONObject("inputs").getJSONArray("sampler").getString(0))
            assertEquals("45", graph.getJSONObject("10").getJSONObject("inputs").getJSONArray("sigmas").getString(0))
            assertEquals(QWEN21_PRUNA_8STEP_SIGMAS, graph.getJSONObject("45").getJSONObject("inputs").getString("sigmas"))
            assertEquals("QwenImage21Cache", graph.getJSONObject("9").getString("class_type"))
            val secured = transformWorkflowForSecureTransport(graph, "pruna-test",
                mapOf("__comfyapp_secure_primary__" to "primary",
                    "__comfyapp_secure_reference_1__" to "reference_1"))
            assertEquals("ComfyAppSecurePreviewImage", secured.getJSONObject("12").getString("class_type"))
        }
    }

    @Test fun standardProfileLeavesDesignerSamplerAndModelUnchanged() {
        val graph = buildQwenSheetDesignerGraph("{}", 0, 5, "model.safetensors", "encoder.safetensors")
        applyQwenSheetDesignerPruna(graph, enabled = false)
        assertEquals("KSampler", graph.getJSONObject("10").getString("class_type"))
        assertEquals("3", graph.getJSONObject("9").getJSONObject("inputs").getJSONArray("model").getString(0))
        assertFalse(graph.has("42"))
        assertFalse(graph.has("43"))
    }

    @Test fun fastCatalogModesKeepDesignerVersionAndUseFixedPrunaProfile() {
        val pairs = listOf(
            WorkflowMode.Qwen21SheetDesignerV13 to WorkflowMode.Qwen21SheetDesignerV13Fast,
            WorkflowMode.Qwen21SheetDesignerV12 to WorkflowMode.Qwen21SheetDesignerV12Fast
        )
        pairs.forEach { (original, fast) ->
            assertTrue(original.isQwenSheetDesigner())
            assertTrue(fast.isQwenSheetDesigner())
            assertEquals(original, fast.qwen21OriginalMode())
            assertEquals(fast, original.qwen21FastMode())
            assertTrue(fast.isQwen21Fast())
            assertEquals(8, ModelFamily.QwenImage21.defaultStepsFor(fast))
            assertTrue(ModelFamily.QwenImage21.workflowLabel(fast).contains("Pruna Experimental"))
            assertTrue(ModelFamily.QwenImage21.workflowDescription(fast).contains("quality not validated"))
            assertTrue(ModelFamily.QwenImage21.executionSummary(fast, QwenPerformanceProfile.Custom, 25).contains("fixed 8 steps"))
        }
        assertEquals(WorkflowMode.Qwen21SheetDesignerV12,
            WorkflowMode.Qwen21SheetDesignerV12Fast.qwen21GraphMode())
    }
}
