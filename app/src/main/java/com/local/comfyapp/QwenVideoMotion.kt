package com.local.comfyapp

import android.graphics.Bitmap
import kotlin.math.hypot
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.imgproc.Imgproc
import org.opencv.video.DISOpticalFlow

internal enum class QwenTemporalStrategy { Independent, Previous, Motion }

/** Returns null when the motion field is too uncertain to use as a reference. */
internal fun warpPreviousQwenFrame(
    previousSource: Bitmap,
    currentSource: Bitmap,
    previousEdit: Bitmap,
    contentRect: android.graphics.Rect = android.graphics.Rect(0, 0, 640, 640),
    onConfidence: (Float) -> Unit = {}
): Bitmap? {
    if (listOf(previousSource, currentSource, previousEdit).any { it.width != 640 || it.height != 640 }) return null
    if (contentRect.left < 0 || contentRect.top < 0 || contentRect.right > 640 || contentRect.bottom > 640 ||
        contentRect.width() < 16 || contentRect.height() < 16) return null
    System.loadLibrary(Core.NATIVE_LIBRARY_NAME)
    val mats = ArrayList<Mat>()
    fun mat(type: Int): Mat = Mat(640, 640, type).also(mats::add)
    try {
        val previousRgba = mat(CvType.CV_8UC4)
        val currentRgba = mat(CvType.CV_8UC4)
        val editedRgba = mat(CvType.CV_8UC4)
        Utils.bitmapToMat(previousSource, previousRgba)
        Utils.bitmapToMat(currentSource, currentRgba)
        Utils.bitmapToMat(previousEdit, editedRgba)
        val previousGray = mat(CvType.CV_8UC1)
        val currentGray = mat(CvType.CV_8UC1)
        Imgproc.cvtColor(previousRgba, previousGray, Imgproc.COLOR_RGBA2GRAY)
        Imgproc.cvtColor(currentRgba, currentGray, Imgproc.COLOR_RGBA2GRAY)
        val forward = mat(CvType.CV_32FC2)
        val backward = mat(CvType.CV_32FC2)
        val algorithm = DISOpticalFlow.create(DISOpticalFlow.PRESET_FAST)
        try {
        algorithm.calc(previousGray, currentGray, forward)
        algorithm.calc(currentGray, previousGray, backward)
        val f = FloatArray(640 * 640 * 2)
        val b = FloatArray(640 * 640 * 2)
        forward.get(0, 0, f)
        backward.get(0, 0, b)
        val xMap = FloatArray(640 * 640)
        val yMap = FloatArray(640 * 640)
        val valid = BooleanArray(640 * 640)
        var reliable = 0
        for (y in contentRect.top until contentRect.bottom) for (x in contentRect.left until contentRect.right) {
            val at = y * 640 + x
            val oldX = x + b[2 * at]
            val oldY = y + b[2 * at + 1]
            val px = oldX.toInt()
            val py = oldY.toInt()
            if (px in contentRect.left until contentRect.right && py in contentRect.top until contentRect.bottom) {
                val reverse = 2 * (py * 640 + px)
                if (hypot((b[2 * at] + f[reverse]).toDouble(),
                        (b[2 * at + 1] + f[reverse + 1]).toDouble()) < 2.5) {
                    valid[at] = true
                    reliable++
                    xMap[at] = oldX
                    yMap[at] = oldY
                }
            }
        }
        val confidence = reliable.toFloat() / (contentRect.width() * contentRect.height())
        onConfidence(confidence)
        if (confidence < 0.85f) return null
        val xMat = mat(CvType.CV_32FC1)
        val yMat = mat(CvType.CV_32FC1)
        xMat.put(0, 0, xMap)
        yMat.put(0, 0, yMap)
        val warpedMat = mat(CvType.CV_8UC4)
        Imgproc.remap(editedRgba, warpedMat, xMat, yMat, Imgproc.INTER_LINEAR)
        val warped = Bitmap.createBitmap(640, 640, Bitmap.Config.ARGB_8888)
        Utils.matToBitmap(warpedMat, warped)
        val pixels = IntArray(640 * 640)
        val original = IntArray(640 * 640)
        warped.getPixels(pixels, 0, 640, 0, 0, 640, 640)
        previousEdit.getPixels(original, 0, 640, 0, 0, 640, 640)
        for (index in pixels.indices) if (!valid[index]) pixels[index] = original[index]
        warped.setPixels(pixels, 0, 640, 0, 0, 640, 640)
        return warped
        } finally {
            algorithm.clear()
        }
    } finally {
        mats.forEach(Mat::release)
    }
}
