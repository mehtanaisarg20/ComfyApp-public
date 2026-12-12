package com.local.comfyapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MaskStrokesTest {
    @Test fun roundTripsBrushAndEraser() {
        val strokes = listOf(
            MaskStroke(false, .05f, listOf(MaskPoint(.25f, .5f), MaskPoint(1f, 0f))),
            MaskStroke(true, .1f, listOf(MaskPoint(.5f, .75f)))
        )
        assertEquals(strokes, decodeMaskStrokes(encodeMaskStrokes(strokes)))
    }

    @Test fun rejectsInvalidMask() {
        assertThrows(IllegalArgumentException::class.java) {
            decodeMaskStrokes("""{"version":1,"strokes":[{"erase":false,"width":0.1,"points":[[1.5,0]]}]}""")
        }
        assertThrows(IllegalArgumentException::class.java) { decodeMaskStrokes("""{"version":2,"strokes":[]}""") }
    }
}
