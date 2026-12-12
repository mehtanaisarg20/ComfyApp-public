package com.local.comfyapp

import org.json.JSONArray
import org.json.JSONObject

internal const val QWEN_POSE_STUDIO_LORA = "VNCCS_QI2_PoseStudioV1.1.safetensors"

internal fun buildQwenPoseStudioGraph(
    poseJson: String,
    steps: Int,
    cfg: Double,
    seed: Long,
    width: Int,
    height: Int,
    extraPrompt: String = "",
    cacheDevice: String = "auto",
    cacheDtype: String = "int8"
): JSONObject {
    require(poseJson.isNotBlank()) { "Open the 3D Pose Studio and apply a pose first." }
    require(steps in 1..40 && cfg in 1.0..12.0)
    require(width in 64..4096 && height in 64..4096 && width % 16 == 0 && height % 16 == 0)
    require(poseJson.length <= 12_000_000) { "Pose state is unexpectedly large." }
    runCatching { JSONObject(poseJson) }.getOrElse {
        throw IllegalArgumentException("Pose state must be valid JSON.", it)
    }
    fun link(id: String, slot: Int = 0) = JSONArray().put(id).put(slot)
    fun node(type: String, inputs: JSONObject) = JSONObject().put("class_type", type).put("inputs", inputs)
    return JSONObject().apply {
        put("1", node("LoadImage", JSONObject().put("image", "__comfyapp_secure_primary__")))
        put("2", node("UNETLoader", JSONObject().put("unet_name", "qwen_image_2.1_int8_convrot.safetensors").put("weight_dtype", "default")))
        put("3", node("LoraLoaderModelOnly", JSONObject().put("model", link("2")).put("lora_name", QWEN_POSE_STUDIO_LORA).put("strength_model", 1.0)))
        put("4", node("CLIPLoader", JSONObject().put("clip_name", "qwen3vl_8b_w4a8.safetensors").put("type", "qwen_image").put("device", "default")))
        put("5", node("VAELoader", JSONObject().put("vae_name", "qwen_image_2.1_vae_bf16.safetensors")))
        put("6", node("FisherQwenFreePose", JSONObject().put("clip", link("4")).put("vae", link("5"))
            .put("reference_image", link("1")).put("width", width).put("height", height)
            .put("reference_resolution", maxOf(width, height)).put("extra_prompt", extraPrompt)
            .put("pose_json", poseJson)))
        put("7", node("QwenImage21Cache", JSONObject().put("model", link("3")).put("device", cacheDevice).put("dtype", cacheDtype)))
        put("8", node("KSampler", JSONObject().put("model", link("7")).put("positive", link("6", 0))
            .put("negative", link("6", 1)).put("latent_image", link("6", 2)).put("seed", seed)
            .put("steps", steps).put("cfg", cfg).put("sampler_name", "euler").put("scheduler", "simple").put("denoise", 1.0)))
        put("9", node("VAEDecode", JSONObject().put("samples", link("8")).put("vae", link("5"))))
        put("10", node("PreviewImage", JSONObject().put("images", link("9"))))
    }
}

internal fun applyQwenPoseStudioPruna(graph: JSONObject, enabled: Boolean): JSONObject =
    if (enabled) applyQwen21FastAcceleration(graph, alreadyPruna = false) else graph
