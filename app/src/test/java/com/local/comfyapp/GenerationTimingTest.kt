package com.local.comfyapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GenerationTimingTest {
    @Test
    fun executionDurationUsesComfyStartAndSuccessTimestamps() {
        val duration = comfyExecutionDurationMs(
            listOf(
                ComfyStatusTimestamp("execution_start", 1000L),
                ComfyStatusTimestamp("executed", 2500L),
                ComfyStatusTimestamp("execution_success", 91234L)
            )
        )

        assertEquals(90234L, duration)
    }

    @Test
    fun executionDurationRequiresAValidCompletedRun() {
        assertNull(comfyExecutionDurationMs(listOf(ComfyStatusTimestamp("execution_start", 2000L))))
        assertNull(
            comfyExecutionDurationMs(
                listOf(
                    ComfyStatusTimestamp("execution_start", 4000L),
                    ComfyStatusTimestamp("execution_success", 3000L)
                )
            )
        )
    }

    @Test
    fun durationFormattingIsReadableAndClampsNegativeValues() {
        assertEquals("7 sec", formatGenerationDuration(7200L))
        assertEquals("2:05", formatGenerationDuration(125000L))
        assertEquals("1:01:01", formatGenerationDuration(3661000L))
        assertEquals("0 sec", formatGenerationDuration(-1L))
    }

    @Test
    fun acceptedJobsAreRetainedAcrossTransportFailuresButNotExplicitAbortOrComfyFailure() {
        assertTrue(shouldRetainAcceptedGeneration(true, false, java.io.IOException("network lost")))
        assertFalse(shouldRetainAcceptedGeneration(false, false, java.io.IOException("upload failed")))
        assertFalse(shouldRetainAcceptedGeneration(true, true, java.io.IOException("network lost")))
        assertFalse(shouldRetainAcceptedGeneration(true, false, ComfyExecutionFailedException("node failed")))
    }

    @Test
    fun userCancellationNeverEntersRemoteRecoveryRetryPath() {
        assertTrue(shouldRetryGenerationRecovery(true, false, java.io.IOException("network lost")))
        assertFalse(shouldRetryGenerationRecovery(true, true, java.io.IOException("Generation aborted.")))
        assertFalse(shouldRetryGenerationRecovery(false, false, java.io.IOException("upload failed")))
        assertFalse(shouldRetryGenerationRecovery(true, false, ComfyExecutionFailedException("node failed")))
    }
}
