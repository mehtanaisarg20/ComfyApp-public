package com.local.comfyapp

import org.junit.Assert.assertEquals
import org.junit.Test

class PoseStudioAddressTest {
    @Test fun bareHostsUseComfyUiPort() {
        assertEquals("http://192.0.2.2:8188", poseStudioBaseAddress("192.0.2.2"))
        assertEquals("http://laptop.local:8188", poseStudioBaseAddress("http://laptop.local/"))
    }

    @Test fun explicitPortsAndSchemesArePreserved() {
        assertEquals("https://example.ts.net:10000", poseStudioBaseAddress("https://example.ts.net:10000/"))
        assertEquals("http://198.51.100.5:8188", poseStudioBaseAddress("198.51.100.5:8188"))
        assertEquals("http://[fd7a::1]:8188", poseStudioBaseAddress("http://[fd7a::1]"))
    }
}
