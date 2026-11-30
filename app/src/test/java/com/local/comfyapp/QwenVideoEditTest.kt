package com.local.comfyapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QwenVideoEditTest {
    @Test fun videoModeIsOnlyInQwen21Catalog() {
        val mode = WorkflowMode.Qwen21VideoEdit
        assertTrue(mode in ModelFamily.QwenImage21.workspaceModes())
        assertFalse(mode in ModelFamily.LegacyQwen.workspaceModes())
        assertFalse(mode in ModelFamily.WanVideo.workspaceModes())
        assertEquals("qwen_21_edit_fast_api.json", ModelFamily.QwenImage21.workflowGraphAsset(mode))
        assertEquals(ModelFamily.QwenImage21, mode.legacyModelFamily())
    }

    @Test fun personPromptKeepsCurrentFrameInControl() {
        val prompt = qwenVideoFramePrompt(QwenVideoMode.ReplacePerson, "Keep the red bag", true, true, true)
        assertTrue(prompt.contains("Picture 1 is the current source-video frame"))
        assertTrue(prompt.contains("complete appearance, including face, hair, body, and clothing"))
        assertTrue(prompt.contains("Picture 3 is the approved first edited frame"))
        assertTrue(prompt.contains("Keep the red bag"))
        assertTrue(prompt.contains("previous edited frame for appearance continuity"))
        assertTrue(prompt.contains("Do not copy the anchor or temporal reference's pose"))
    }

    @Test fun generalEditWithoutReferenceDoesNotInventOne() {
        val prompt = qwenVideoFramePrompt(QwenVideoMode.EditAnything, "Change the car to yellow", false, false)
        assertTrue(prompt.contains("Change the car to yellow"))
        assertFalse(prompt.contains("Picture 2"))
        assertFalse(prompt.contains("previous edited frame"))
    }

    @Test fun firstTemporalFrameDoesNotClaimAnAbsentPreviousFrame() {
        val prompt = qwenVideoFramePrompt(QwenVideoMode.EditAnything, "Warm the scene", false, true)
        assertTrue(prompt.contains("Picture 2 is the approved first edited frame"))
        assertFalse(prompt.contains("previous edited frame"))
    }

    @Test fun motionReferenceHasItsOwnExplicitRole() {
        val prompt = qwenVideoFramePrompt(QwenVideoMode.ReplacePerson, "", true, true, hasMotionReference = true)
        assertTrue(prompt.contains("Picture 3 is the approved first edited frame"))
        assertTrue(prompt.contains("motion-aligned previous edit"))
    }

    @Test fun poseGridAssignsSourcePersonAndSkeletonDistinctRoles() {
        val prompt = qwenVideoPoseGridPrompt(QwenVideoMode.ReplacePerson, "preserve the red bag", true)
        assertTrue(prompt.contains("<image1> is the source-frame grid"))
        assertTrue(prompt.contains("<image2> is the replacement character reference"))
        assertTrue(prompt.contains("complete visible appearance, face, hair, body, and clothing"))
        assertTrue(prompt.contains("<image3> is the pose guide"))
        assertTrue(prompt.contains("Do not paste a static cutout"))
        assertTrue(prompt.contains("preserve the red bag"))
        assertTrue(prompt.contains("exactly one image with the same dimensions"))
    }

    @Test fun editGridDoesNotClaimMissingAppearanceOrPoseReferences() {
        val prompt = qwenVideoPoseGridPrompt(QwenVideoMode.EditAnything, "change the car color", false)
        assertTrue(prompt.contains("change the car color"))
        assertFalse(prompt.contains("<image2>"))
        assertFalse(prompt.contains("<image3>"))
    }

    @Test fun directRenderUsesSixChronologicalFourFrameBatches() {
        val groups = qwenVideoFrameGroups()
        assertEquals(6, groups.size)
        assertEquals((0..3).toList(), groups.first().indices)
        assertEquals((20..23).toList(), groups.last().indices)
        assertEquals((0..23).toList(), groups.flatMap { it.indices })
    }

    @Test fun gridContentGeometryIsUniformAndAlignedForQwen() {
        assertEquals(640 to 352, qwenVideoContentSize(768, 432))
        assertEquals(352 to 640, qwenVideoContentSize(432, 768))
        val (width, height) = qwenVideoContentSize(720, 1280)
        assertTrue(width % 32 == 0 && height % 32 == 0)
        assertTrue(maxOf(width, height) <= 640)
        assertEquals(720f / 1280f, width.toFloat() / height, 0.02f)
    }
}
