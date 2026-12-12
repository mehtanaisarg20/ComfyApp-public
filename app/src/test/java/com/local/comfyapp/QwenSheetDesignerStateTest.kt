package com.local.comfyapp

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QwenSheetDesignerStateTest {
    @Test fun preservesSelectedViewsAndReferenceRoles() {
        val state = JSONObject(buildSheetDesignerState(
            listOf(SheetDesignerView.FaceFront, SheetDesignerView.BodyBack),
            listOf(SheetDesignerReferenceRole.Face, SheetDesignerReferenceRole.ClothingBack),
            768, "Keep the tattoo"
        ))
        assertEquals("body_back", state.getJSONArray("views").getString(1))
        assertEquals("clothing_back", state.getJSONObject("reference_roles").getString("reference_image_2"))
        assertEquals("same_character", state.getJSONObject("reference_roles").getString("reference_image_3"))
        assertEquals("Keep the tattoo", state.getJSONObject("part_prompts").getString("other"))
    }

    @Test fun rejectsEmptyDuplicateAndInvalidSizes() {
        assertThrows(IllegalArgumentException::class.java) { buildSheetDesignerState(emptyList(), emptyList(), 768, "") }
        assertThrows(IllegalArgumentException::class.java) { buildSheetDesignerState(listOf(SheetDesignerView.Feet, SheetDesignerView.Feet), emptyList(), 768, "") }
        assertThrows(IllegalArgumentException::class.java) { buildSheetDesignerState(listOf(SheetDesignerView.Feet), emptyList(), 777, "") }
    }
}
