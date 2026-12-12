package com.local.comfyapp

import org.junit.Assert.assertEquals
import org.junit.Test

class LoraChoiceFilterTest {
    private val choices = listOf("first.safetensors", "qwen21_gpt26_fotomovil_6k.safetensors", "last.safetensors")

    @Test fun filtersWithoutCaseSensitivityAndIgnoresOuterWhitespace() {
        assertEquals(
            listOf("qwen21_gpt26_fotomovil_6k.safetensors"),
            filterLoraChoices(choices, "  FOTOMOVIL  ")
        )
    }

    @Test fun blankSearchReturnsAllChoices() {
        assertEquals(choices, filterLoraChoices(choices, "   "))
    }
}
