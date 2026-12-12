package com.local.comfyapp

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Matrix
import android.media.ExifInterface
import android.content.SharedPreferences
import java.io.ByteArrayOutputStream
import java.io.File
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min

internal fun loadTargetMask(prefs: SharedPreferences, key: String, source: String?): String =
    if (source != null && prefs.getString("${key}_source", null) == source) prefs.getString(key, "").orEmpty() else ""

internal class TargetMaskDraft(private val prefs: SharedPreferences, private val key: String, private val source: String?) {
    var encoded by mutableStateOf(loadTargetMask(prefs, key, source))
        private set
    var editorOpen by mutableStateOf(false)
        private set
    fun openEditor() { editorOpen = true }
    fun dismissEditor() { editorOpen = false }
    fun clear() { encoded = ""; prefs.edit().remove(key).remove("${key}_source").apply() }
    fun save(strokes: List<MaskStroke>) {
        encoded = if (strokes.any { !it.erase }) encodeMaskStrokes(strokes) else ""
        prefs.edit().putString(key, encoded).putString("${key}_source", source).apply()
        editorOpen = false
    }
}

@Composable
internal fun rememberTargetMaskDraft(prefs: SharedPreferences, key: String, source: String?): TargetMaskDraft =
    remember(key, source) { TargetMaskDraft(prefs, key, source) }

@Composable
internal fun TargetMaskDialogHost(draft: TargetMaskDraft, image: Bitmap?) {
    if (draft.editorOpen && image != null) MaskEditorDialog(
        image = image,
        initialStrokes = runCatching { decodeMaskStrokes(draft.encoded) }.getOrDefault(emptyList()),
        onDismiss = draft::dismissEditor,
        onSave = draft::save
    )
}

/** Render an opaque grayscale mask: white selects pixels to regenerate. */
internal fun renderMaskBitmap(width: Int, height: Int, strokes: List<MaskStroke>): Bitmap {
    require(width > 0 && height > 0)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    canvas.drawColor(AndroidColor.BLACK)
    strokes.forEach { stroke ->
        if (stroke.points.isNotEmpty()) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (stroke.erase) AndroidColor.BLACK else AndroidColor.WHITE
                style = Paint.Style.STROKE
                strokeWidth = stroke.width * min(width, height)
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            val path = Path().apply {
                moveTo(stroke.points.first().x * width, stroke.points.first().y * height)
                stroke.points.drop(1).forEach { lineTo(it.x * width, it.y * height) }
            }
            if (stroke.points.size == 1) {
                val p = stroke.points.first()
                canvas.drawCircle(p.x * width, p.y * height, paint.strokeWidth / 2f, Paint(paint).apply { style = Paint.Style.FILL })
            } else canvas.drawPath(path, paint)
        }
    }
    return bitmap
}

/** Match the secure loader's EXIF transpose without writing plaintext mask files. */
internal fun renderMaskForSecureUpload(source: File, encodedStrokes: String): ByteArray {
    val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
    android.graphics.BitmapFactory.decodeFile(source.absolutePath, bounds)
    require(bounds.outWidth > 0 && bounds.outHeight > 0) { "Cannot read source dimensions for the selected area." }
    val scale = min(1f, 1400f / maxOf(bounds.outWidth, bounds.outHeight))
    val mask = renderMaskBitmap((bounds.outWidth * scale).toInt().coerceAtLeast(1), (bounds.outHeight * scale).toInt().coerceAtLeast(1), decodeMaskStrokes(encodedStrokes))
    val orientation = runCatching { ExifInterface(source.absolutePath).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) }
        .getOrDefault(ExifInterface.ORIENTATION_NORMAL)
    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.setScale(1f, -1f)
        ExifInterface.ORIENTATION_TRANSPOSE -> { matrix.setRotate(90f); matrix.postScale(-1f, 1f) }
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
        ExifInterface.ORIENTATION_TRANSVERSE -> { matrix.setRotate(-90f); matrix.postScale(-1f, 1f) }
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
    }
    val oriented = if (matrix.isIdentity) mask else Bitmap.createBitmap(mask, 0, 0, mask.width, mask.height, matrix, true)
    return try {
        ByteArrayOutputStream().use { stream ->
            check(oriented.compress(Bitmap.CompressFormat.PNG, 100, stream)) { "Could not encode the selected area." }
            stream.toByteArray()
        }
    } finally {
        if (oriented !== mask) oriented.recycle()
        mask.recycle()
    }
}

@Composable
internal fun MaskStrokeOverlay(image: Bitmap, strokes: List<MaskStroke>, modifier: Modifier = Modifier) {
    if (strokes.isEmpty()) return
    Canvas(modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
        val bounds = fittedMaskImageBounds(size.width, size.height, image.width, image.height) ?: return@Canvas
        strokes.forEach { stroke ->
            val points = stroke.points.map { Offset(bounds.left + it.x * bounds.width, bounds.top + it.y * bounds.height) }
            val color = if (stroke.erase) Color.Transparent else Color(0xFFE53935).copy(alpha = .56f)
            val blend = if (stroke.erase) BlendMode.Clear else BlendMode.Src
            val width = stroke.width * min(bounds.width, bounds.height)
            if (points.size == 1) drawCircle(color, width / 2f, points.first(), blendMode = blend)
            else points.zipWithNext().forEach { (a, b) ->
                drawLine(color = color, start = a, end = b, strokeWidth = width, cap = StrokeCap.Round, blendMode = blend)
            }
        }
    }
}

@Composable
internal fun MaskEditorDialog(
    image: Bitmap,
    initialStrokes: List<MaskStroke>,
    onDismiss: () -> Unit,
    onSave: (List<MaskStroke>) -> Unit
) {
    var strokes by remember(image) { mutableStateOf(initialStrokes) }
    var erase by remember { mutableStateOf(false) }
    var moving by remember { mutableStateOf(false) }
    var brushWidth by remember { mutableStateOf(.045f) }
    var zoom by remember { mutableStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Column(
                modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
                    .navigationBarsPadding().padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Paint edit area", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Painted area regenerates; the rest stays from the source.",
                    style = MaterialTheme.typography.bodyMedium
                )

                Box(
                    Modifier.weight(1f).fillMaxWidth().clipToBounds()
                    .background(MaterialTheme.colorScheme.surface)
                ) {
                    Box(Modifier.fillMaxSize().graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                        translationX = pan.x
                        translationY = pan.y
                    }) {
                        Image(
                            image.asImageBitmap(),
                            contentDescription = "Source image with selected edit area overlay",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                        Canvas(
                            Modifier.fillMaxSize()
                                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                .pointerInput(image, erase, brushWidth, moving, zoom) {
                                    fun point(offset: Offset): MaskPoint? {
                                        val bounds = fittedMaskImageBounds(size.width.toFloat(), size.height.toFloat(), image.width, image.height)
                                            ?: return null
                                        val mapped = bounds.imagePoint(offset.x, offset.y, image.width, image.height) ?: return null
                                        return MaskPoint(mapped.first / image.width, mapped.second / image.height)
                                    }
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        down.consume()
                                        if (moving) {
                                            var last = down.position
                                            while (true) {
                                                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                                                val delta = change.position - last
                                                if (delta != Offset.Zero) {
                                                    val maxX = size.width * (zoom - 1f) / 2f
                                                    val maxY = size.height * (zoom - 1f) / 2f
                                                    pan = Offset(
                                                        (pan.x + delta.x).coerceIn(-maxX, maxX),
                                                        (pan.y + delta.y).coerceIn(-maxY, maxY)
                                                    )
                                                }
                                                last = change.position
                                                change.consume()
                                                if (!change.pressed) break
                                            }
                                        } else {
                                            val first = point(down.position)
                                            if (first == null) return@awaitEachGesture
                                            var stroke = MaskStroke(erase, brushWidth, listOf(first))
                                            strokes = strokes + stroke
                                            while (true) {
                                                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                                                val mapped = point(change.position)
                                                if (mapped != null) {
                                                    val latest = stroke.points.lastOrNull()
                                                    if (latest == null || latest != mapped) {
                                                        stroke = stroke.copy(points = stroke.points + mapped)
                                                        strokes = strokes.dropLast(1) + stroke
                                                    }
                                                }
                                                change.consume()
                                                if (!change.pressed) break
                                            }
                                        }
                                    }
                                }
                        ) {
                            val bounds = fittedMaskImageBounds(size.width, size.height, image.width, image.height)
                                ?: return@Canvas
                            strokes.forEach { stroke ->
                                val points = stroke.points.map { Offset(bounds.left + it.x * bounds.width, bounds.top + it.y * bounds.height) }
                                val color = if (stroke.erase) Color.Transparent else Color(0xFFE53935).copy(alpha = .56f)
                                val blend = if (stroke.erase) BlendMode.Clear else BlendMode.Src
                                val width = stroke.width * min(bounds.width, bounds.height)
                                if (points.size == 1) drawCircle(color, width / 2f, points.first(), blendMode = blend)
                                else points.zipWithNext().forEach { (a, b) ->
                                    drawLine(color = color, start = a, end = b, strokeWidth = width, cap = StrokeCap.Round, blendMode = blend)
                                }
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    val brushSelected = !moving && !erase
                    val eraseSelected = !moving && erase
                    if (brushSelected) Button(onClick = { moving = false; erase = false }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Paint") }
                    else OutlinedButton(onClick = { moving = false; erase = false }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Paint") }
                    if (eraseSelected) Button(onClick = { moving = false; erase = true }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Erase") }
                    else OutlinedButton(onClick = { moving = false; erase = true }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Erase") }
                    if (moving) Button(onClick = { moving = true }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Pan") }
                    else OutlinedButton(onClick = { moving = true }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Pan") }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Brush", modifier = Modifier.width(64.dp), style = MaterialTheme.typography.labelLarge)
                    Slider(value = brushWidth, onValueChange = { brushWidth = it }, valueRange = .008f.. .20f, modifier = Modifier.weight(1f))
                    Text("${(brushWidth * 100).toInt()}%", modifier = Modifier.width(40.dp), style = MaterialTheme.typography.labelMedium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Zoom", modifier = Modifier.width(64.dp), style = MaterialTheme.typography.labelLarge)
                    Slider(value = zoom, onValueChange = { zoom = it; if (it <= 1f) pan = Offset.Zero }, valueRange = 1f..3f, modifier = Modifier.weight(1f))
                    Text("${zoom.toInt()}x", modifier = Modifier.width(40.dp), style = MaterialTheme.typography.labelMedium)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { strokes = strokes.dropLast(1) }, enabled = strokes.isNotEmpty(), modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("Undo stroke")
                    }
                    OutlinedButton(onClick = { strokes = emptyList(); pan = Offset.Zero; zoom = 1f }, enabled = strokes.isNotEmpty(), modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("Clear all")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(52.dp)) { Text("Cancel") }
                    Button(onClick = { onSave(strokes) }, modifier = Modifier.weight(1f).height(52.dp)) { Text("Apply mask") }
                }
            }
        }
    }
}
