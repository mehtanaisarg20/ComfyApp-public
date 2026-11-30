package com.local.comfyapp

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.opengl.EGL14
import android.opengl.EGLExt
import android.opengl.GLES20
import android.opengl.GLUtils
import android.view.Surface
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

internal fun encodeQwenVideoFrames(framesDir: File, output: File, width: Int, height: Int,
                                   cancelled: () -> Boolean) {
    require(width in 16..640 && height in 16..640 && width % 2 == 0 && height % 2 == 0) {
        "The selected video dimensions are not supported by the phone encoder."
    }
    val temp = File(output.parentFile, "${output.name}.part")
    val format = MediaFormat.createVideoFormat("video/avc", width, height).apply {
        setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
        setInteger(MediaFormat.KEY_BIT_RATE, 1_800_000)
        setInteger(MediaFormat.KEY_FRAME_RATE, 12)
        setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
    }
    val encoder = MediaCodec.createEncoderByType("video/avc")
    var inputSurface: Surface? = null
    var egl: EglInput? = null
    var muxer: MediaMuxer? = null
    var track = -1
    var formatChanged = false
    var encoded = false
    val info = MediaCodec.BufferInfo()
    val deadline = System.nanoTime() + TimeUnit.MINUTES.toNanos(3)
    fun checkActive() {
        if (cancelled()) throw InterruptedException("Video encoding cancelled.")
        if (System.nanoTime() > deadline) throw IOException("Phone video encoder timed out.")
    }
    fun drain(endOfStream: Boolean): Boolean {
        while (true) {
            checkActive()
            when (val index = encoder.dequeueOutputBuffer(info, 10_000L)) {
                MediaCodec.INFO_TRY_AGAIN_LATER -> if (!endOfStream) return false
                MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    check(!formatChanged) { "Phone encoder changed output format more than once." }
                    muxer = MediaMuxer(temp.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
                    track = muxer!!.addTrack(encoder.outputFormat)
                    muxer!!.start()
                    formatChanged = true
                }
                else -> if (index >= 0) {
                    val buffer = encoder.getOutputBuffer(index)
                        ?: throw IOException("Phone encoder returned an empty output buffer.")
                    if (info.size > 0) {
                        check(track >= 0) { "Phone encoder did not provide an output track." }
                        buffer.position(info.offset)
                        buffer.limit(info.offset + info.size)
                        muxer!!.writeSampleData(track, buffer, info)
                    }
                    val eos = info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0
                    encoder.releaseOutputBuffer(index, false)
                    if (eos) return true
                }
            }
        }
    }

    try {
        encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        inputSurface = encoder.createInputSurface()
        encoder.start()
        egl = EglInput(inputSurface, width, height)
        for (frame in 0 until 24) {
            checkActive()
            val frameFile = File(framesDir, "frame_${frame.toString().padStart(2, '0')}.png")
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(frameFile.absolutePath, bounds)
            if (bounds.outWidth != 640 || bounds.outHeight != 640) {
                throw IOException("Frame ${frame + 1} is missing or has incorrect dimensions.")
            }
            val bitmap = BitmapFactory.decodeFile(frameFile.absolutePath)
                ?: throw IOException("Could not decode video frame ${frame + 1}.")
            try {
                val crop = android.graphics.Rect((640 - width) / 2, (640 - height) / 2,
                    (640 + width) / 2, (640 + height) / 2)
                val cropped = Bitmap.createBitmap(bitmap, crop.left, crop.top, crop.width(), crop.height())
                try { egl.draw(cropped, frame * 1_000_000_000L / 12L) }
                finally { if (cropped !== bitmap) cropped.recycle() }
            } finally { bitmap.recycle() }
            drain(false)
        }
        checkActive()
        egl.finish()
        encoder.signalEndOfInputStream()
        while (!drain(true)) checkActive()
        encoded = true
    } finally {
        runCatching { egl?.close() }
        runCatching { encoder.stop() }
        runCatching { encoder.release() }
        runCatching { inputSurface?.release() }
        runCatching { muxer?.stop() }
        runCatching { muxer?.release() }
        if (!encoded) temp.delete()
    }

    if (!formatChanged || !temp.isFile || temp.length() == 0L) {
        temp.delete()
        throw IOException("Phone encoder produced no video file.")
    }
    validateQwenEncodedVideo(temp, width, height, 24, 12)
    val atomic = android.util.AtomicFile(output)
    val stream = atomic.startWrite()
    try {
        temp.inputStream().use { input -> input.copyTo(stream) }
        stream.fd.sync()
        atomic.finishWrite(stream)
        temp.delete()
    } catch (error: Throwable) {
        atomic.failWrite(stream)
        temp.delete()
        throw error
    }
}

internal fun validateQwenEncodedVideo(file: File, width: Int, height: Int, expectedFrames: Int, fps: Int) {
    val extractor = android.media.MediaExtractor()
    try {
        extractor.setDataSource(file.absolutePath)
        val track = (0 until extractor.trackCount).firstOrNull {
            extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith("video/") == true
        } ?: throw IOException("Encoded video has no video track.")
        val format = extractor.getTrackFormat(track)
        if (format.getInteger(MediaFormat.KEY_WIDTH) != width || format.getInteger(MediaFormat.KEY_HEIGHT) != height) {
            throw IOException("Encoded video dimensions do not match the requested output.")
        }
        extractor.selectTrack(track)
        var count = 0
        var previousPts = -1L
        while (extractor.sampleTime >= 0L) {
            val pts = extractor.sampleTime
            if (pts <= previousPts) throw IOException("Encoded video timestamps are not strictly increasing.")
            previousPts = pts
            count++
            extractor.advance()
        }
        if (count != expectedFrames) throw IOException("Expected $expectedFrames encoded frames, found $count.")
        val durationUs = previousPts + 1_000_000L / fps
        val expectedDurationUs = expectedFrames * 1_000_000L / fps
        if (kotlin.math.abs(durationUs - expectedDurationUs) > 1_000_000L / fps) {
            throw IOException("Encoded video duration is outside the expected frame interval.")
        }
    } finally {
        extractor.release()
    }
}

private class EglInput(private val surface: Surface, private val width: Int, private val height: Int) : AutoCloseable {
    private val display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
    private val config: android.opengl.EGLConfig
    private val context: android.opengl.EGLContext
    private val window: android.opengl.EGLSurface
    private val texture = IntArray(1)
    private val program: Int
    private val position: Int
    private val texCoord: Int
    private val vertices = java.nio.ByteBuffer.allocateDirect(16 * 4)
        .order(java.nio.ByteOrder.nativeOrder()).asFloatBuffer()
    private val vertexData = floatArrayOf(
        -1f, -1f, 0f, 1f, 1f, -1f, 1f, 1f,
        -1f, 1f, 0f, 0f, 1f, 1f, 1f, 0f
    )

    init {
        check(display != EGL14.EGL_NO_DISPLAY) { "Could not initialize phone video encoder display." }
        check(EGL14.eglInitialize(display, IntArray(2), 0, IntArray(2), 0)) { "Could not initialize video graphics." }
        val configs = arrayOfNulls<android.opengl.EGLConfig>(1)
        val count = IntArray(1)
        val attrs = intArrayOf(EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
            EGL_RECORDABLE_ANDROID, 1,
            EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8, EGL14.EGL_BLUE_SIZE, 8,
            EGL14.EGL_ALPHA_SIZE, 8, EGL14.EGL_NONE)
        check(EGL14.eglChooseConfig(display, attrs, 0, configs, 0, 1, count, 0) && count[0] > 0) {
            "Phone cannot configure video rendering."
        }
        config = checkNotNull(configs[0])
        context = EGL14.eglCreateContext(display, config, EGL14.EGL_NO_CONTEXT,
            intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE), 0)
        check(context != EGL14.EGL_NO_CONTEXT) { "Could not create video rendering context." }
        window = EGL14.eglCreateWindowSurface(display, config, surface, intArrayOf(EGL14.EGL_NONE), 0)
        check(window != EGL14.EGL_NO_SURFACE) { "Could not attach video encoder surface." }
        check(EGL14.eglMakeCurrent(display, window, window, context)) { "Could not activate video encoder surface." }
        GLES20.glGenTextures(1, texture, 0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture[0])
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        program = linkProgram()
        position = GLES20.glGetAttribLocation(program, "aPosition")
        texCoord = GLES20.glGetAttribLocation(program, "aTexCoord")
        GLES20.glViewport(0, 0, width, height)
    }

    fun draw(bitmap: Bitmap, timestampNs: Long) {
        GLES20.glUseProgram(program)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture[0])
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
        vertices.clear(); vertices.put(vertexData).position(0)
        vertices.position(0)
        GLES20.glEnableVertexAttribArray(position)
        GLES20.glVertexAttribPointer(position, 2, GLES20.GL_FLOAT, false, 16, vertices)
        vertices.position(2)
        GLES20.glEnableVertexAttribArray(texCoord)
        GLES20.glVertexAttribPointer(texCoord, 2, GLES20.GL_FLOAT, false, 16, vertices)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        check(EGLExt.eglPresentationTimeANDROID(display, window, timestampNs)) { "Could not timestamp output frame." }
        check(EGL14.eglSwapBuffers(display, window)) { "Could not send frame to the phone encoder." }
    }

    fun finish() {
        check(EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT))
    }

    override fun close() {
        runCatching { EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT) }
        runCatching { GLES20.glDeleteTextures(1, texture, 0) }
        runCatching { GLES20.glDeleteProgram(program) }
        runCatching { EGL14.eglDestroySurface(display, window) }
        runCatching { EGL14.eglDestroyContext(display, context) }
        runCatching { EGL14.eglTerminate(display) }
    }

    private fun linkProgram(): Int {
        val vertex = compile(GLES20.GL_VERTEX_SHADER,
            "attribute vec2 aPosition; attribute vec2 aTexCoord; varying vec2 vTexCoord; void main(){gl_Position=vec4(aPosition,0.0,1.0);vTexCoord=aTexCoord;}")
        val fragment = compile(GLES20.GL_FRAGMENT_SHADER,
            "precision mediump float; varying vec2 vTexCoord; uniform sampler2D uTexture; void main(){gl_FragColor=texture2D(uTexture,vTexCoord);}")
        val id = GLES20.glCreateProgram()
        GLES20.glAttachShader(id, vertex); GLES20.glAttachShader(id, fragment); GLES20.glLinkProgram(id)
        val status = IntArray(1); GLES20.glGetProgramiv(id, GLES20.GL_LINK_STATUS, status, 0)
        check(status[0] == GLES20.GL_TRUE) { "Could not create video renderer: ${GLES20.glGetProgramInfoLog(id)}" }
        GLES20.glDeleteShader(vertex); GLES20.glDeleteShader(fragment)
        return id
    }

    private fun compile(type: Int, source: String): Int {
        val id = GLES20.glCreateShader(type)
        GLES20.glShaderSource(id, source); GLES20.glCompileShader(id)
        val status = IntArray(1); GLES20.glGetShaderiv(id, GLES20.GL_COMPILE_STATUS, status, 0)
        check(status[0] == GLES20.GL_TRUE) { "Could not compile video renderer: ${GLES20.glGetShaderInfoLog(id)}" }
        return id
    }

    private companion object {
        const val EGL_RECORDABLE_ANDROID = 0x3142
    }
}
