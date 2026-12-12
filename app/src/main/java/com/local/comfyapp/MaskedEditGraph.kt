package com.local.comfyapp

import org.json.JSONArray
import org.json.JSONObject

internal const val SECURE_MASK_PLACEHOLDER = "__comfyapp_secure_mask__"

internal fun supportsTargetMask(family: ModelFamily, mode: WorkflowMode): Boolean =
    (family == ModelFamily.QwenImage21 && mode in setOf(WorkflowMode.Qwen21EditFast, WorkflowMode.Qwen21CharacterReplacementFast)) ||
        (family == ModelFamily.Flux2Klein9B && mode == WorkflowMode.FluxEdit)

/** Modify only a newly built, explicitly masked workflow. */
internal fun configureMaskedEditGraph(graph: JSONObject, family: ModelFamily, mode: WorkflowMode) {
    val prefix = "comfyapp_mask_"
    require(graph.keys().asSequence().none { it.startsWith(prefix) }) { "Reserved mask node ID already in use" }
    fun link(id: String, output: Int = 0) = JSONArray().put(id).put(output)
    fun add(id: String, type: String, inputs: JSONObject) {
        graph.put(prefix + id, JSONObject().put("class_type", type).put("inputs", inputs))
    }
    val source: JSONArray
    val vae: JSONArray
    val samplerId: String
    val outputId: String
    when {
        family == ModelFamily.QwenImage21 && mode == WorkflowMode.Qwen21EditFast -> {
            source = link("2"); vae = link("5"); samplerId = "8"; outputId = "10"
        }
        family == ModelFamily.QwenImage21 && mode == WorkflowMode.Qwen21CharacterReplacementFast -> {
            source = link("4"); vae = link("7"); samplerId = "10"; outputId = "12"
        }
        family == ModelFamily.Flux2Klein9B && mode == WorkflowMode.FluxEdit -> {
            source = link("75:80"); vae = link("75:72"); samplerId = "75:64"; outputId = "9"
        }
        else -> error("Masked editing is not supported for this workflow")
    }
    var alignedSource = source
    if (family == ModelFamily.QwenImage21) {
        add("source", "ImageScaleToTotalPixels", JSONObject().put("image", source)
            .put("upscale_method", "lanczos").put("megapixels", 0.9384765625).put("resolution_steps", 32))
        alignedSource = link(prefix + "source")
        val encoder = graph.getJSONObject(if (mode == WorkflowMode.Qwen21EditFast) "6" else "8").getJSONObject("inputs")
        encoder.put("images.image_1", alignedSource).put("resolution", 0)
    }
    add("load", "LoadImage", JSONObject().put("image", SECURE_MASK_PLACEHOLDER))
    add("size", "GetImageSize", JSONObject().put("image", alignedSource))
    add("resize", "ImageScale", JSONObject().put("image", link(prefix + "load"))
        .put("upscale_method", "bilinear").put("width", link(prefix + "size"))
        .put("height", link(prefix + "size", 1)).put("crop", "disabled"))
    add("mask", "ImageToMask", JSONObject().put("image", link(prefix + "resize")).put("channel", "red"))
    add("encode", "VAEEncode", JSONObject().put("pixels", alignedSource).put("vae", vae))
    add("latent", "SetLatentNoiseMask", JSONObject().put("samples", link(prefix + "encode")).put("mask", link(prefix + "mask")))
    val sampler = graph.getJSONObject(samplerId)
    val inputs = sampler.getJSONObject("inputs")
    inputs.put("latent_image", link(prefix + "latent"))
    when (sampler.getString("class_type")) {
        "SamplerCustom" -> {
            sampler.put("class_type", "LanPaint_SamplerCustom")
            inputs.put("LanPaint_NumSteps", 2).put("LanPaint_PromptMode", "Prompt First").put("LanPaint_Info", "")
        }
        "SamplerCustomAdvanced" -> {
            sampler.put("class_type", "LanPaint_SamplerCustomAdvanced")
            inputs.put("LanPaint_NumSteps", 2).put("LanPaint_Lambda", 16.0).put("LanPaint_StepSize", 0.2)
                .put("LanPaint_Beta", 1.0).put("LanPaint_Friction", 15.0).put("LanPaint_PromptMode", "Prompt First")
                .put("LanPaint_EarlyStop", 1).put("LanPaint_Info", "").put("LanPaint_InnerThreshold", 0.0).put("LanPaint_InnerPatience", 1)
        }
        else -> error("Unsupported masked sampler ${sampler.getString("class_type")}")
    }
    val outputInputs = graph.getJSONObject(outputId).getJSONObject("inputs")
    val generated = outputInputs.getJSONArray("images")
    add("composite", "ImageCompositeMasked", JSONObject().put("destination", alignedSource).put("source", generated)
        .put("x", 0).put("y", 0).put("resize_source", true).put("mask", link(prefix + "mask")))
    outputInputs.put("images", link(prefix + "composite"))
}
