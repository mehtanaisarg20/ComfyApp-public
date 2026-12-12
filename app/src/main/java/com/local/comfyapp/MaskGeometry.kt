package com.local.comfyapp

import kotlin.math.min

/** Maps touch coordinates on a fitted preview to the original image. */
internal data class MaskImageBounds(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float
) {
    fun imagePoint(x: Float, y: Float, imageWidth: Int, imageHeight: Int): Pair<Float, Float>? {
        if (imageWidth <= 0 || imageHeight <= 0 || width <= 0f || height <= 0f ||
            !x.isFinite() || !y.isFinite() || x < left || y < top || x > left + width || y > top + height
        ) return null
        return Pair(
            ((x - left) / width * imageWidth).coerceIn(0f, (imageWidth - 1).toFloat()),
            ((y - top) / height * imageHeight).coerceIn(0f, (imageHeight - 1).toFloat())
        )
    }
}

internal fun fittedMaskImageBounds(viewWidth: Float, viewHeight: Float, imageWidth: Int, imageHeight: Int): MaskImageBounds? {
    if (!viewWidth.isFinite() || !viewHeight.isFinite() || viewWidth <= 0f || viewHeight <= 0f || imageWidth <= 0 || imageHeight <= 0) return null
    val scale = min(viewWidth / imageWidth, viewHeight / imageHeight)
    val width = imageWidth * scale
    val height = imageHeight * scale
    return MaskImageBounds((viewWidth - width) / 2f, (viewHeight - height) / 2f, width, height)
}
