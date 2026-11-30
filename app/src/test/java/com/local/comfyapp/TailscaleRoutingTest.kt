package com.local.comfyapp

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TailscaleRoutingTest {
    private fun isTail(address: String): Boolean {
        val api = Class.forName("com.local.comfyapp.ComfyApi")
        val instance = api.getDeclaredField("INSTANCE").apply { isAccessible = true }.get(null)
        val method = api.declaredMethods.single { it.name.startsWith("isTailscaleAddress") }
            .apply { isAccessible = true }
        return method.invoke(instance, address) as Boolean
    }

    private fun callAddressMethod(name: String, address: String): String {
        val api = Class.forName("com.local.comfyapp.ComfyApi")
        val instance = api.getDeclaredField("INSTANCE").apply { isAccessible = true }.get(null)
        val method = api.declaredMethods.single { it.name.startsWith(name) }.apply { isAccessible = true }
        return method.invoke(instance, address) as String
    }

    @Test fun recognizesTailnetIpv4WithOptionalSchemeAndPort() {
        assertTrue(isTail("100.64.0.2:8188"))
        assertTrue(isTail("http://100.64.0.2:8188"))
        assertTrue(isTail("100.64.0.1"))
        assertTrue(isTail("100.127.255.254:8188"))
    }

    @Test fun recognizesTailscaleMagicDnsAndKeepsLanAddressesLocal() {
        assertTrue(isTail("http://laptop.example.ts.net.:8188"))
        assertFalse(isTail("192.168.1.42:8188"))
        assertFalse(isTail("10.0.0.4:8188"))
        assertFalse(isTail("100.63.255.255:8188"))
        assertFalse(isTail("100.128.0.1:8188"))
    }

    @Test fun preservesTailscaleHttpsAndUsesSecureWebsocketScheme() {
        val address = "https://laptop.example.ts.net:10000"
        assertTrue(isTail(address))
        assertTrue(callAddressMethod("displayAddress", address).startsWith("https://"))
        assertTrue(callAddressMethod("normalizeWs", address).startsWith("wss://"))
    }
}
