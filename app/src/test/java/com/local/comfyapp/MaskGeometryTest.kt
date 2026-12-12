package com.local.comfyapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MaskGeometryTest {
    @Test fun mapsFittedLandscapeWithoutPaintingLetterbox() {
        val bounds = fittedMaskImageBounds(400f, 400f, 800, 400)!!
        assertEquals(100f, bounds.top, 0.001f)
        assertNull(bounds.imagePoint(200f, 50f, 800, 400))
        val center = bounds.imagePoint(200f, 200f, 800, 400)!!
        assertEquals(400f, center.first, 0.001f)
        assertEquals(200f, center.second, 0.001f)
    }

    @Test fun mapsPortraitAndClampsEdges() {
        val bounds = fittedMaskImageBounds(400f, 400f, 200, 400)!!
        assertEquals(100f, bounds.left, 0.001f)
        assertNull(bounds.imagePoint(50f, 200f, 200, 400))
        assertEquals(Pair(199f, 399f), bounds.imagePoint(300f, 400f, 200, 400))
    }

    @Test fun rejectsInvalidDimensionsAndTouches() {
        assertNull(fittedMaskImageBounds(0f, 400f, 800, 400))
        assertNull(fittedMaskImageBounds(Float.NaN, 400f, 800, 400))
        assertNull(fittedMaskImageBounds(400f, 400f, 0, 400))
        assertNull(fittedMaskImageBounds(400f, 400f, 800, 400)!!.imagePoint(Float.NaN, 200f, 800, 400))
    }
}
