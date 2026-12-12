package com.local.comfyapp

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.File

class MaskedEditGraphTest {
    private fun template(name: String) = JSONObject(File("src/main/assets/$name").readText())

    @Test fun qwenFastUsesSourceAlignedMaskedLatentAndExistingPrunaSchedule() {
        val graph = template("qwen_21_edit_api.json")
        applyQwen21FastAcceleration(graph, false)
        configureMaskedEditGraph(graph, ModelFamily.QwenImage21, WorkflowMode.Qwen21EditFast)
        assertEquals("LanPaint_SamplerCustom", graph.getJSONObject("8").getString("class_type"))
        assertEquals("comfyapp_mask_latent", graph.getJSONObject("8").getJSONObject("inputs").getJSONArray("latent_image").getString(0))
        assertEquals("45", graph.getJSONObject("8").getJSONObject("inputs").getJSONArray("sigmas").getString(0))
        assertEquals(SECURE_MASK_PLACEHOLDER, graph.getJSONObject("comfyapp_mask_load").getJSONObject("inputs").getString("image"))
        assertEquals(0, graph.getJSONObject("6").getJSONObject("inputs").getInt("resolution"))
        assertEquals(0.9384765625, graph.getJSONObject("comfyapp_mask_source").getJSONObject("inputs").getDouble("megapixels"), 0.0000001)
        assertEquals("comfyapp_mask_composite", graph.getJSONObject("10").getJSONObject("inputs").getJSONArray("images").getString(0))
    }

    @Test fun unsupportedWorkflowIsRejected() {
        assertThrows(IllegalStateException::class.java) {
            configureMaskedEditGraph(JSONObject(), ModelFamily.QwenImage21, WorkflowMode.Qwen21CreateFast)
        }
    }

    @Test fun maskCapabilityIsLimitedToTheThreeIntendedFastEditWorkflows() {
        assertTrue(supportsTargetMask(ModelFamily.QwenImage21, WorkflowMode.Qwen21EditFast))
        assertTrue(supportsTargetMask(ModelFamily.QwenImage21, WorkflowMode.Qwen21CharacterReplacementFast))
        assertTrue(supportsTargetMask(ModelFamily.Flux2Klein9B, WorkflowMode.FluxEdit))
        assertEquals(false, supportsTargetMask(ModelFamily.QwenImage21, WorkflowMode.Qwen21CreateFast))
        assertEquals(false, supportsTargetMask(ModelFamily.Flux2Klein9B, WorkflowMode.PoseTransfer))
    }

    @Test fun replacementMaskUsesActionImageAsCanvasAndKeepsReferenceRouting() {
        val graph = template("qwen_21_pose_api.json")
        configureQwen21CharacterReplacementGraph(graph, "__comfyapp_secure_primary__", "__comfyapp_secure_pose__")
        applyQwen21FastAcceleration(graph, false)
        applyQwen21BodySwapLora(graph)
        configureMaskedEditGraph(graph, ModelFamily.QwenImage21, WorkflowMode.Qwen21CharacterReplacementFast)
        assertEquals("comfyapp_mask_latent", graph.getJSONObject("10").getJSONObject("inputs").getJSONArray("latent_image").getString(0))
        assertEquals("comfyapp_mask_source", graph.getJSONObject("8").getJSONObject("inputs").getJSONArray("images.image_1").getString(0))
        assertEquals("comfyapp_mask_composite", graph.getJSONObject("12").getJSONObject("inputs").getJSONArray("images").getString(0))
        val modelLoraStrengths = graph.keys().asSequence().mapNotNull { graph.optJSONObject(it) }
            .filter { it.optString("class_type") == "LoraLoaderModelOnly" }
            .map { it.getJSONObject("inputs").getDouble("strength_model") }.sorted()
        assertEquals(listOf(1.0, 1.0), modelLoraStrengths.toList())
    }

    @Test fun fluxMaskChangesSamplerButKeepsCompositeRestrictedToPaintedArea() {
        val graph = JSONObject(WORKFLOW_TEMPLATE)
        configureMaskedEditGraph(graph, ModelFamily.Flux2Klein9B, WorkflowMode.FluxEdit)
        assertEquals("LanPaint_SamplerCustomAdvanced", graph.getJSONObject("75:64").getString("class_type"))
        assertEquals("comfyapp_mask_latent", graph.getJSONObject("75:64").getJSONObject("inputs").getJSONArray("latent_image").getString(0))
        assertEquals("comfyapp_mask_composite", graph.getJSONObject("9").getJSONObject("inputs").getJSONArray("images").getString(0))
        assertEquals("75:80", graph.getJSONObject("comfyapp_mask_composite").getJSONObject("inputs").getJSONArray("destination").getString(0))
    }

    @Test fun exportSecureGraphsForLocalInference() {
        val out = File("build/masked-inference-graphs").apply { mkdirs() }
        fun export(name: String, graph: JSONObject, family: ModelFamily, mode: WorkflowMode) {
            configureMaskedEditGraph(graph, family, mode)
            transformWorkflowForSecureTransport(graph, "00000000-0000-4000-8000-000000000001", mapOf(
                "__comfyapp_secure_primary__" to "primary",
                "__comfyapp_secure_pose__" to "pose",
                SECURE_MASK_PLACEHOLDER to "mask"
            ))
            File(out, "$name.json").writeText(graph.toString(2))
        }
        val edit = template("qwen_21_edit_api.json")
        edit.getJSONObject("6").getJSONObject("inputs").put("prompt", "Change the red circle into a blue circle. Preserve everything else.")
        applyQwen21FastAcceleration(edit, false)
        export("qwen_edit", edit, ModelFamily.QwenImage21, WorkflowMode.Qwen21EditFast)

        val multiPersonEdit = template("qwen_21_edit_api.json")
        multiPersonEdit.getJSONObject("6").getJSONObject("inputs").put(
            "prompt",
            "Change only the left astronaut's suit to deep blue. Keep the right astronaut, both faces and poses, and the background unchanged."
        )
        applyQwen21FastAcceleration(multiPersonEdit, false)
        export("qwen_edit_multiperson", multiPersonEdit, ModelFamily.QwenImage21, WorkflowMode.Qwen21EditFast)

        val replacement = template("qwen_21_pose_api.json")
        configureQwen21CharacterReplacementGraph(replacement, "__comfyapp_secure_primary__", "__comfyapp_secure_pose__")
        replacement.getJSONObject("8").getJSONObject("inputs").put("prompt", "Replace the red circle in image 1 with the blue circle from image 2. Preserve the rest of image 1.")
        applyQwen21FastAcceleration(replacement, false)
        applyQwen21BodySwapLora(replacement)
        export("qwen_replacement", replacement, ModelFamily.QwenImage21, WorkflowMode.Qwen21CharacterReplacementFast)

        val flux = JSONObject(WORKFLOW_TEMPLATE)
        flux.getJSONObject("76").getJSONObject("inputs").put("image", "__comfyapp_secure_primary__")
        flux.getJSONObject("75:74").getJSONObject("inputs").put("text", "Change the red circle into a blue circle. Preserve everything else.")
        export("flux_edit", flux, ModelFamily.Flux2Klein9B, WorkflowMode.FluxEdit)
    }
}
