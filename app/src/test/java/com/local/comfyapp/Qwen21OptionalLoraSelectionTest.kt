package com.local.comfyapp

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class Qwen21OptionalLoraSelectionTest {
    @Test fun disabledSlotsCannotReachFastGraph() {
        val graph = JSONObject(java.io.File("src/main/assets/qwen_21_edit_api.json").readText())
        applyQwen21OptionalLoras(graph, false, "old.safetensors", 1f, false, "other.safetensors", 1f)
        applyQwen21FastAcceleration(graph, false)
        validateQwen21OptionalLoraSelection(graph, false, false)
        assertEquals("p_qwen_image_2.1_8step_v0.1_comfyui.safetensors", graph.getJSONObject("42").getJSONObject("inputs").getString("lora_name"))
        graph.put("40", JSONObject().put("class_type", "LoraLoaderModelOnly"))
        assertThrows(IllegalArgumentException::class.java) { validateQwen21OptionalLoraSelection(graph, false, false) }
    }

    @Test fun enabledSlotsMatchSubmittedSettings() {
        for (first in listOf(false, true)) for (second in listOf(false, true)) {
            val graph = JSONObject(java.io.File("src/main/assets/qwen_21_edit_api.json").readText())
            applyQwen21OptionalLoras(graph, first, "one.safetensors", 0.5f, second, "two.safetensors", 0.5f)
            applyQwen21FastAcceleration(graph, false)
            validateQwen21OptionalLoraSelection(graph, first, second)
        }
    }
}
