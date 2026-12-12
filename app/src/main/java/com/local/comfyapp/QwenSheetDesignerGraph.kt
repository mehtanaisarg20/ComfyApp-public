package com.local.comfyapp

import org.json.JSONArray
import org.json.JSONObject

/** Builds the reference designer's API graph; secure transport rewrites image nodes before submission. */
internal fun buildQwenSheetDesignerGraph(
    stateJson: String,
    referenceCount: Int,
    seed: Long,
    unetName: String,
    encoderName: String,
    steps: Int = 30,
    cfg: Double = 1.0,
    cacheDevice: String = "auto",
    cacheDtype: String = "int8",
    legacyV12: Boolean = false
): JSONObject {
    require(referenceCount in 0..3)
    require(steps in 1..100 && cfg > 0.0)
    JSONObject(stateJson)
    fun link(id: String, slot: Int = 0) = JSONArray().put(id).put(slot)
    fun node(type: String, inputs: JSONObject) = JSONObject().put("class_type", type).put("inputs", inputs)
    val graph = JSONObject()
    graph.put("1", node("LoadImage", JSONObject().put("image", "__comfyapp_secure_primary__")))
    graph.put("2", node("JoinImageWithAlpha", JSONObject().put("image", link("1")).put("alpha", link("1", 1))))
    graph.put("3", node("UNETLoader", JSONObject().put("unet_name", unetName).put("weight_dtype", "default")))
    graph.put("4", node("CLIPLoader", JSONObject().put("clip_name", encoderName).put("type", "qwen_image").put("device", "default")))
    graph.put("5", node("VAELoader", JSONObject().put("vae_name", "qwen_image_2.1_vae_bf16.safetensors")))
    val designer = JSONObject().put("state_json", stateJson).put("character_image", link("2"))
        .put("use_layout_image", false).put("style", "none").put("batch_out", false)
    if (!legacyV12) designer.put("sheet_size_mode", "auto").put("sheet_width", 1536).put("sheet_height", 864)
    val encode = JSONObject().put("clip", link("4")).put("vae", link("5"))
        .put("prompt", link("6")).put("negative_prompt", "").put("resolution", 1024)
    if (legacyV12) {
        // V1.2's supplied graph encodes the generated sheet layout first, then
        // the character image and role references. Keep this order explicit.
        encode.put("images.image_1", link("6", 3)).put("images.image_2", link("2"))
    } else {
        encode.put("reference_plan", link("6", 5))
            .put("layout_image", link("6", 3))
            .put("character_image", link("2"))
    }
    repeat(referenceCount) { index ->
        val id = (20 + index * 2).toString()
        val joined = (21 + index * 2).toString()
        graph.put(id, node("LoadImage", JSONObject().put("image", "__comfyapp_secure_reference_${index + 1}__")))
        graph.put(joined, node("JoinImageWithAlpha", JSONObject().put("image", link(id)).put("alpha", link(id, 1))))
        designer.put("reference_image_${index + 1}", link(joined))
        if (legacyV12) encode.put("images.image_${index + 3}", link(joined))
        else encode.put("reference_image_${index + 1}", link(joined))
    }
    graph.put("6", node(if (legacyV12) "QwenImage21CharacterSheetDesignerReferenceV12" else "QwenImage21CharacterSheetDesignerReferenceV13", designer))
    graph.put("7", node(if (legacyV12) "TextEncodeQwenImage21" else "QwenImage21CharacterSheetEncode", encode))
    graph.put("8", node("EmptyLatentImage", JSONObject().put("width", link("6", 1)).put("height", link("6", 2)).put("batch_size", 1)))
    graph.put("9", node("QwenImage21Cache", JSONObject().put("model", link("3")).put("device", cacheDevice).put("dtype", cacheDtype)))
    graph.put("10", node("KSampler", JSONObject().put("model", link("9")).put("positive", link("7"))
        .put("negative", link("7", 1)).put("latent_image", link("8")).put("seed", seed)
        .put("steps", steps).put("cfg", cfg).put("sampler_name", "euler").put("scheduler", "simple").put("denoise", 1.0)))
    graph.put("11", node("VAEDecode", JSONObject().put("samples", link("10")).put("vae", link("5"))))
    graph.put("12", node("PreviewImage", JSONObject().put("images", link("11"))))
    return graph
}

internal fun applyQwenSheetDesignerPruna(graph: JSONObject, enabled: Boolean): JSONObject =
    if (enabled) applyQwen21FastAcceleration(graph, alreadyPruna = false) else graph
