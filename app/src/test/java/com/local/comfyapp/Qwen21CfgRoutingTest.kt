package com.local.comfyapp

import java.io.File
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class Qwen21CfgRoutingTest {
    @Test fun nativeEditSubmitsSelectedCfgWithoutChangingDefaultOrSteps() {
        val api = Class.forName("com.local.comfyapp.ComfyApi")
        val instance = api.getDeclaredField("INSTANCE").apply { isAccessible = true }.get(null)
        val build = api.declaredMethods.single { it.name == "buildQwen21Workflow" }.apply { isAccessible = true }
        val aspect = build.parameterTypes[14].enumConstants.first()
        val cache = build.parameterTypes[17].enumConstants.first { (it as Enum<*>).name == "AutoInt8" }
        val template = File("src/main/assets/qwen_21_edit_api.json").readText()
        for (cfg in listOf(1f, 3.5f)) {
            val graph = build.invoke(instance, template, WorkflowMode.QwenEdit, "source", null,
                "Change only the background", "", "1337", emptyList<String>(), emptyList<String>(),
                false, false, false, true, false, aspect, 25, cfg, cache,
                false, "", 0f, false, "", 0f) as JSONObject
            val sampler = graph.getJSONObject("8").getJSONObject("inputs")
            assertEquals(cfg.toDouble(), sampler.getDouble("cfg"), 0.0001)
            assertEquals(25, sampler.getInt("steps"))
        }
    }
}
