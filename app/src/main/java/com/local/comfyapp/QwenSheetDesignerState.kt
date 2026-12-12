package com.local.comfyapp

import org.json.JSONArray
import org.json.JSONObject

internal enum class SheetDesignerView(val id: String, val label: String) {
    FaceFront("face_front", "Face front"), FaceLeft("face_left", "Face left"),
    FaceRight("face_right", "Face right"), FaceThreeQuarterLeft("face_3q_left", "Face 3/4 left"),
    FaceThreeQuarterRight("face_3q_right", "Face 3/4 right"), FaceBack("face_back", "Head back"),
    BodyFront("body_front", "Body front"), BodyLeft("body_left", "Body side"),
    BodyBack("body_back", "Body back"), ClothingFront("clothing_front", "Clothing front"),
    ClothingBack("clothing_back", "Clothing back"), Hands("hands", "Hands"), Feet("feet", "Feet")
}

internal enum class SheetDesignerReferenceRole(val id: String, val label: String) {
    SameCharacter("same_character", "Same character"), Face("face", "Face"), Head("head", "Head and hair"),
    Clothing("clothing", "Clothing"), ClothingFront("clothing_front", "Clothing front"),
    ClothingBack("clothing_back", "Clothing back"), Hands("hands", "Hands"), Footwear("footwear", "Footwear")
}

internal fun buildSheetDesignerState(
    views: List<SheetDesignerView>,
    referenceRoles: List<SheetDesignerReferenceRole>,
    bodyHeight: Int,
    otherDirection: String
): String {
    require(views.isNotEmpty() && views.distinct().size == views.size) { "Select at least one unique view." }
    require(referenceRoles.size <= 3) { "The designer supports at most three additional references." }
    require(bodyHeight in 32..4096 && bodyHeight % 32 == 0) { "Body height must be a multiple of 32." }
    require(otherDirection.length <= 1000) { "Additional direction must be at most 1000 characters." }
    val roles = JSONObject()
    repeat(3) { index -> roles.put("reference_image_${index + 1}", referenceRoles.getOrNull(index)?.id ?: "same_character") }
    val prompts = JSONObject()
    if (otherDirection.isNotBlank()) prompts.put("other", otherDirection)
    return JSONObject().put("schema_version", 3)
        .put("views", JSONArray(views.map { it.id }))
        .put("size", JSONObject().put("mode", "auto").put("body_height", bodyHeight)
            .put("manual_width", 2208).put("manual_height", 1280))
        .put("part_prompts", prompts).put("reference_roles", roles)
        .put("hand_state", "reference").put("clothing_mode", "worn")
        .put("clothing_type", "reference").put("footwear_state", "reference").toString()
}
