package com.local.comfyapp

import org.json.JSONArray
import org.json.JSONObject

internal data class MaskPoint(val x: Float, val y: Float)

/** Coordinates and brush width are fractions of the source image's dimensions. */
internal data class MaskStroke(val erase: Boolean, val width: Float, val points: List<MaskPoint>)

internal fun encodeMaskStrokes(strokes: List<MaskStroke>): String = JSONObject().apply {
    put("version", 1)
    put("strokes", JSONArray().apply {
        strokes.forEach { stroke ->
            put(JSONObject().apply {
                put("erase", stroke.erase)
                put("width", stroke.width.toDouble())
                put("points", JSONArray().apply {
                    stroke.points.forEach { point -> put(JSONArray().put(point.x.toDouble()).put(point.y.toDouble())) }
                })
            })
        }
    })
}.toString()

internal fun decodeMaskStrokes(value: String): List<MaskStroke> {
    if (value.isBlank()) return emptyList()
    val json = JSONObject(value)
    require(json.getInt("version") == 1) { "Unsupported mask format" }
    val strokes = json.getJSONArray("strokes")
    return List(strokes.length()) { index ->
        val stroke = strokes.getJSONObject(index)
        val width = stroke.getDouble("width").toFloat()
        require(width.isFinite() && width > 0f && width <= 1f) { "Invalid brush width" }
        val points = stroke.getJSONArray("points")
        require(points.length() > 0) { "Empty mask stroke" }
        MaskStroke(stroke.getBoolean("erase"), width, List(points.length()) { pointIndex ->
            val pair = points.getJSONArray(pointIndex)
            val x = pair.getDouble(0).toFloat()
            val y = pair.getDouble(1).toFloat()
            require(x.isFinite() && y.isFinite() && x in 0f..1f && y in 0f..1f) { "Invalid mask point" }
            MaskPoint(x, y)
        })
    }
}
