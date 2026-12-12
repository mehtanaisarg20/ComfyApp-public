package com.local.comfyapp

import org.json.JSONArray
import org.json.JSONObject
import android.content.SharedPreferences
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.UUID

internal data class GenerationFavorite(
    val id: String,
    val name: String,
    val snapshot: String
)

internal class GenerationFavoritesStore(private val prefs: SharedPreferences) {
    val items = mutableStateListOf<GenerationFavorite>().apply {
        addAll(decodeGenerationFavorites(prefs.getString("generation_favorites_v1", null)))
    }
    var isOpen by mutableStateOf(false)

    fun save(name: String, snapshot: String): Boolean {
        val favorite = createGenerationFavorite(name, snapshot) ?: return false
        items.add(0, favorite)
        prefs.edit().putString("generation_favorites_v1", encodeGenerationFavorites(items)).apply()
        return true
    }

    fun delete(favorite: GenerationFavorite) {
        items.removeAll { it.id == favorite.id }
        prefs.edit().putString("generation_favorites_v1", encodeGenerationFavorites(items)).apply()
    }

    fun apply(context: Context, snapshot: String): Boolean {
        if (restoreGenerationDraft(prefs, snapshot) == null) return false
        context.findActivity()?.recreate() ?: return false
        return true
    }
}

private fun Context.findActivity(): android.app.Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is android.app.Activity) return current
        current = current.baseContext
    }
    return current as? android.app.Activity
}

internal fun createGenerationFavorite(name: String, requestSnapshot: String): GenerationFavorite? {
    val cleanName = name.trim().take(48)
    if (cleanName.isBlank()) return null
    val snapshot = runCatching { JSONObject(requestSnapshot) }.getOrNull() ?: return null
    snapshot.put("imagePath", "")
        .put("poseImagePath", JSONObject.NULL)
        .put("videoPath", JSONObject.NULL)
        .put("qwen21ReferencePaths", JSONArray())
        .put("sheetDesignerReferencePaths", JSONArray())
        .put("maskStrokes", "")
    return GenerationFavorite(UUID.randomUUID().toString(), cleanName, snapshot.toString())
}

internal fun encodeGenerationFavorites(favorites: List<GenerationFavorite>): String = JSONArray().apply {
    favorites.forEach { favorite ->
        put(JSONObject()
            .put("id", favorite.id)
            .put("name", favorite.name)
            .put("snapshot", favorite.snapshot))
    }
}.toString()

internal fun decodeGenerationFavorites(encoded: String?): List<GenerationFavorite> {
    val entries = runCatching { JSONArray(encoded ?: "[]") }.getOrNull() ?: return emptyList()
    return buildList {
        for (index in 0 until entries.length()) {
            val entry = entries.optJSONObject(index) ?: continue
            val id = entry.optString("id").takeIf(String::isNotBlank) ?: continue
            val name = entry.optString("name").trim().takeIf(String::isNotBlank) ?: continue
            val snapshot = runCatching { JSONObject(entry.optString("snapshot")) }.getOrNull() ?: continue
            add(GenerationFavorite(id, name, snapshot.toString()))
        }
    }
}

internal fun restoreGenerationDraft(
    prefs: android.content.SharedPreferences,
    snapshot: String
): GenerationRequest? {
    val request = runCatching { decodeQueuedRequest(JSONObject(snapshot)) }.getOrNull() ?: return null
    val key = workspaceStateKey(request.modelFamily, request.workflowMode)
    val editor = prefs.edit()
        .putString("model_family", request.modelFamily.name)
        .putString("workflow_mode", request.workflowMode.name)
        .putString("${key}_prompt", request.prompt)
        .putString("${key}_negative", request.negative)
        .putInt("${key}_steps", request.steps)
        .putFloat("${key}_cfg", request.cfg)
        .putFloat("${key}_megapixels", request.megapixels)
        .putFloat("${key}_denoise", request.denoise)
        .putString("${key}_seed", request.seed)
        .putString("${key}_qwen_profile", request.qwenPerformanceProfile.name)
        .putString("${key}_qwen21_cache", request.qwen21CacheMode.name)
        .putBoolean("${key}_pose_skeleton_enabled", request.qwen21PoseSkeletonEnabled)
        .putBoolean("${key}_use_full_reference_photo", request.poseUseFullReferencePhoto)
        .putBoolean("${key}_copy_head_direction", request.expressionCopyHeadDirection)
        .putString("${key}_physique_scope", request.physiqueTransferScope.name)
        .putString("${key}_full_prompt", request.physiquePromptOverride)
        .putString("${key}_person_name", request.humanCreatorName)
    if (request.modelFamily.usesQwenOptionalLoras(request.workflowMode)) {
        editor.putBoolean("${key}_extra1_enabled", request.qwenOptionalExtra1Enabled)
            .putString("${key}_extra1_lora", request.qwenOptionalSelectedExtra1)
            .putFloat("${key}_extra1_strength", request.qwenOptionalExtra1Strength)
            .putBoolean("${key}_extra2_enabled", request.qwenOptionalExtra2Enabled)
            .putString("${key}_extra2_lora", request.qwenOptionalSelectedExtra2)
            .putFloat("${key}_extra2_strength", request.qwenOptionalExtra2Strength)
    } else if (request.workflowMode.loraCapability == LoraCapability.StandardTwo) {
        editor.putBoolean("${key}_lora1_enabled", request.lora1Enabled)
            .putString("${key}_lora1_name", request.selectedLora1)
            .putFloat("${key}_lora1_strength", request.lora1Strength)
            .putBoolean("${key}_lora2_enabled", request.lora2Enabled)
            .putString("${key}_lora2_name", request.selectedLora2)
            .putFloat("${key}_lora2_strength", request.lora2Strength)
    }
    editor.apply()
    return request
}
