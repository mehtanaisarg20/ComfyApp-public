package com.local.comfyapp

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF

internal data class QwenVideoFrameGroup(val indices: List<Int>)

internal fun qwenVideoFrameGroups(frameCount: Int = 24, groupSize: Int = 4): List<QwenVideoFrameGroup> {
    require(frameCount > 0 && groupSize == 4)
    return (0 until frameCount step groupSize).map { start ->
        QwenVideoFrameGroup((start until minOf(start + groupSize, frameCount)).toList())
    }
}

internal fun buildQwenVideoPoseGrid(
    frames: List<Bitmap>,
    contentWidth: Int,
    contentHeight: Int
): Bitmap {
    require(frames.size == 4) { "A Qwen video grid must contain four source frames." }
    require(contentWidth > 0 && contentHeight > 0 && contentWidth % 32 == 0 && contentHeight % 32 == 0)
    require(frames.all { it.width == 640 && it.height == 640 && !it.isRecycled })
    val grid = Bitmap.createBitmap(contentWidth * 2, contentHeight * 2, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(grid)
    val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
    val source = Rect((640 - contentWidth) / 2, (640 - contentHeight) / 2,
        (640 + contentWidth) / 2, (640 + contentHeight) / 2)
    frames.forEachIndexed { index, frame ->
        val x = (index % 2) * contentWidth
        val y = (index / 2) * contentHeight
        canvas.drawBitmap(frame, source, RectF(x.toFloat(), y.toFloat(),
            (x + contentWidth).toFloat(), (y + contentHeight).toFloat()), paint)
    }
    return grid
}

internal fun splitQwenVideoPoseGrid(
    grid: Bitmap,
    contentWidth: Int,
    contentHeight: Int
): List<Bitmap> {
    require(contentWidth > 0 && contentHeight > 0 && contentWidth % 32 == 0 && contentHeight % 32 == 0)
    require(grid.width == contentWidth * 2 && grid.height == contentHeight * 2 && !grid.isRecycled) {
        "Qwen changed the frame grid dimensions; no tiles were accepted."
    }
    return List(4) { index ->
        val left = (index % 2) * contentWidth
        val top = (index / 2) * contentHeight
        val tile = Bitmap.createBitmap(grid, left, top, contentWidth, contentHeight)
        val padded = Bitmap.createBitmap(640, 640, Bitmap.Config.ARGB_8888)
        padded.eraseColor(Color.BLACK)
        Canvas(padded).drawBitmap(tile, null, Rect((640 - contentWidth) / 2, (640 - contentHeight) / 2,
            (640 + contentWidth) / 2, (640 + contentHeight) / 2), Paint(Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG))
        tile.recycle()
        padded
    }
}
