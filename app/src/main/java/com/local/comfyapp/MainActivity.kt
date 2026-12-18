package com.local.comfyapp

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import android.graphics.RectF
import android.media.MediaMetadataRetriever
import android.media.MediaExtractor
import android.media.MediaCodec
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.MediaPlayer
import android.net.Uri
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.provider.MediaStore
import android.widget.VideoView
import android.view.WindowManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.webkit.JavascriptInterface
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowCompat
import androidx.core.content.FileProvider
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.IOException
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.ByteArrayOutputStream
import java.io.FileInputStream
import java.net.URI
import java.security.KeyStore
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import javax.net.SocketFactory
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

private val GalleryDisplayFont = FontFamily(Font(R.font.dm_sans_variable))

class MainActivity : ComponentActivity() {
    internal var retainedPoseView: WebView? = null
    internal var retainedPoseAddress: String? = null
    internal var retainedPoseReady: Boolean = false

    override fun onDestroy() {
        retainedPoseView?.let { view ->
            (view.parent as? android.view.ViewGroup)?.removeView(view)
            view.destroy()
        }
        retainedPoseView = null
        super.onDestroy()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 8189)
        }
        setContent {
            val prefs = getSharedPreferences("comfyapp", Context.MODE_PRIVATE)
            var darkTheme by remember { mutableStateOf(prefs.getBoolean("dark_theme", false)) }
            SideEffect {
                GalleryPalette.darkTheme = darkTheme
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
                window.statusBarColor = if (darkTheme) 0xFF0D1010.toInt() else 0xFFF4F3EF.toInt()
                window.navigationBarColor = if (darkTheme) 0xFF0D1010.toInt() else 0xFFF4F3EF.toInt()
            }
            MaterialTheme(
                colorScheme = if (darkTheme) darkColorScheme(
                    primary = GalleryPalette.Coral,
                    onPrimary = GalleryPalette.OnPrimary,
                    secondary = GalleryPalette.Teal,
                    onSecondary = GalleryPalette.Canvas,
                    background = GalleryPalette.Canvas,
                    onBackground = GalleryPalette.Ink,
                    surface = GalleryPalette.White,
                    onSurface = GalleryPalette.Ink,
                    surfaceVariant = GalleryPalette.SurfaceAlt,
                    onSurfaceVariant = GalleryPalette.Muted,
                    outline = GalleryPalette.Outline,
                    error = GalleryPalette.Error,
                    onError = GalleryPalette.Canvas
                ) else lightColorScheme(
                    primary = GalleryPalette.Coral,
                    onPrimary = GalleryPalette.OnPrimary,
                    secondary = GalleryPalette.Teal,
                    onSecondary = GalleryPalette.White,
                    background = GalleryPalette.Canvas,
                    onBackground = GalleryPalette.Ink,
                    surface = GalleryPalette.White,
                    onSurface = GalleryPalette.Ink,
                    surfaceVariant = GalleryPalette.SurfaceAlt,
                    onSurfaceVariant = GalleryPalette.Muted,
                    outline = GalleryPalette.Outline,
                    error = GalleryPalette.Error,
                    onError = GalleryPalette.White
                ),
                typography = Typography().let { type ->
                    type.copy(
                        displayLarge = type.displayLarge.copy(fontFamily = GalleryDisplayFont),
                        displayMedium = type.displayMedium.copy(fontFamily = GalleryDisplayFont),
                        displaySmall = type.displaySmall.copy(fontFamily = GalleryDisplayFont),
                        headlineLarge = type.headlineLarge.copy(fontFamily = GalleryDisplayFont),
                        headlineMedium = type.headlineMedium.copy(fontFamily = GalleryDisplayFont),
                        headlineSmall = type.headlineSmall.copy(fontFamily = GalleryDisplayFont),
                        titleLarge = type.titleLarge.copy(fontFamily = GalleryDisplayFont),
                        titleMedium = type.titleMedium.copy(fontFamily = GalleryDisplayFont),
                        titleSmall = type.titleSmall.copy(fontFamily = GalleryDisplayFont)
                    )
                }
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = GalleryPalette.Canvas) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(GalleryPalette.Canvas)
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        ComfyApp(
                            darkTheme = darkTheme,
                            onDarkThemeChange = { enabled ->
                                prefs.edit().putBoolean("dark_theme", enabled).apply()
                                darkTheme = enabled
                                GalleryPalette.darkTheme = enabled
                            }
                        )
                    }
                }
            }
        }
    }
}

internal object GalleryPalette {
    var darkTheme by mutableStateOf(false)
    val Canvas get() = if (darkTheme) Color(0xFF0D1010) else Color(0xFFF4F3EF)
    val White get() = if (darkTheme) Color(0xFF171B1A) else Color(0xFFFFFEFC)
    val Ink get() = if (darkTheme) Color(0xFFF3F3ED) else Color(0xFF1A2220)
    val Muted get() = if (darkTheme) Color(0xFFB8C0BC) else Color(0xFF53605B)
    val SurfaceAlt get() = if (darkTheme) Color(0xFF222827) else Color(0xFFE9ECE7)
    val Outline get() = if (darkTheme) Color(0xFF4B5651) else Color(0xFFADB8B1)
    val Coral get() = if (darkTheme) Color(0xFFFF8A73) else Color(0xFFA9372A)
    val OnPrimary get() = if (darkTheme) Color(0xFF24100C) else Color(0xFFFFFFFF)
    val Teal get() = if (darkTheme) Color(0xFF73D5C1) else Color(0xFF0F6F64)
    val Error get() = if (darkTheme) Color(0xFFFF928B) else Color(0xFFAA302B)
    val Warning get() = if (darkTheme) Color(0xFFFFD27A) else Color(0xFF795000)
    val SelectedSurface get() = if (darkTheme) Color(0xFF18352F) else Color(0xFFDCEFE7)
    val PositiveSurface get() = if (darkTheme) Color(0xFF17352F) else Color(0xFFDCEFE7)
    val WarningSurface get() = if (darkTheme) Color(0xFF342A18) else Color(0xFFFFF0D6)
    val ErrorSurface get() = if (darkTheme) Color(0xFF3B2321) else Color(0xFFFBE7E3)
}

class ComfyKeepAliveService : Service() {
    private var wakeLock: PowerManager.WakeLock? = null
    private var wifiLock: WifiManager.WifiLock? = null
    private var notificationText: String = "Starting generation..."
    private var notificationProgress: Float? = null
    private val videoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val videoRunning = AtomicBoolean(false)
    private val videoCancelled = AtomicBoolean(false)
    private val videoPauseRequested = AtomicBoolean(false)
    private val videoCancelRunning = AtomicBoolean(false)

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        notificationText = intent?.getStringExtra(EXTRA_TEXT) ?: notificationText
        notificationProgress = if (intent?.hasExtra(EXTRA_PROGRESS) == true) {
            intent.getFloatExtra(EXTRA_PROGRESS, -1f).takeIf { it >= 0f }
        } else {
            notificationProgress
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                buildNotification(),
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(NOTIFICATION_ID, buildNotification())
        }
        acquireWakeLock()
        updateNotification()
        when (intent?.action) {
            ACTION_QWEN_CANCEL -> {
                videoCancelled.set(true)
                val prefs = getSharedPreferences("comfyapp", Context.MODE_PRIVATE)
                var accepted = false
                runCatching {
                    VideoJobStore.read(filesDir)?.let { job ->
                        if (job.optString("videoState") !in setOf(VideoJobState.Completed.name, VideoJobState.Cancelled.name)) {
                            job.put("cancelRequested", true).put("resumeState", job.optString("videoState"))
                                .put("videoState", VideoJobState.Cancelling.name).put("status", "Cancelling current frame")
                            persistQwenVideoJob(prefs, job)
                            accepted = true
                        }
                    }
                }
                if (!accepted) {
                    videoCancelled.set(false)
                    return START_STICKY
                }
                prefs.edit().putString("qwen_video_stage", "cancelling")
                    .putString("qwen_video_status", "Cancelling current frame").commit()
                if (videoCancelRunning.compareAndSet(false, true)) videoScope.launch {
                    try { cancelQwenVideoChild(prefs) }
                    finally { videoCancelRunning.set(false) }
                }
            }
            ACTION_QWEN_PAUSE -> {
                videoPauseRequested.set(true)
                val prefs = getSharedPreferences("comfyapp", Context.MODE_PRIVATE)
                runCatching {
                    VideoJobStore.read(filesDir)?.let { job ->
                        if (job.optString("videoState") !in setOf(VideoJobState.Completed.name, VideoJobState.Cancelled.name)) {
                            job.put("resumeState", job.optString("videoState", VideoJobState.Rendering.name))
                                .put("videoState", VideoJobState.Pausing.name).put("status", "Pausing after the current frame")
                            persistQwenVideoJob(prefs, job)
                        }
                    }
                }
                prefs.edit().putString("qwen_video_stage", "pausing")
                    .putString("qwen_video_status", "Pausing after the current frame").commit()
            }
            ACTION_QWEN_VIDEO -> startQwenVideoJob()
            null -> {
                val prefs = getSharedPreferences("comfyapp", Context.MODE_PRIVATE)
                if (prefs.getString("qwen_video_stage", "") == "cancelling") {
                    if (videoCancelRunning.compareAndSet(false, true)) videoScope.launch {
                        try { cancelQwenVideoChild(prefs) }
                        finally { videoCancelRunning.set(false) }
                    }
                } else if (prefs.getString("qwen_video_stage", "") in listOf("preview", "render", "pausing", "encoding", "reconnecting")) startQwenVideoJob()
            }
        }
        return START_STICKY
    }

    private suspend fun cancelQwenVideoChild(prefs: android.content.SharedPreferences) {
        val job = runCatching { VideoJobStore.read(filesDir) }.getOrNull()
        val address = job?.optString("serverAddress")?.takeIf { it.isNotBlank() }
            ?: prefs.getString("comfy_address", "127.0.0.1:8188") ?: "127.0.0.1:8188"
        val client = ComfyApi.clientForAddress(this, OkHttpClient.Builder().callTimeout(15, TimeUnit.SECONDS).build(), address)
        while (prefs.getString("qwen_video_stage", "") == "cancelling") try {
            val currentJob = VideoJobStore.read(filesDir)
            if (currentJob != null && currentJob.optString("videoState") in
                setOf(VideoJobState.Completed.name, VideoJobState.Cancelled.name)) {
                val terminal = currentJob.optString("videoState")
                prefs.edit().putString("qwen_video_stage", VideoJobRecord.legacyStage(VideoJobState.valueOf(terminal)))
                    .putString("qwen_video_status", currentJob.optString("status")).commit()
                stopSelf()
                return
            }
            val child = currentJob?.optJSONObject("child")
            val promptId = child?.optString("promptId")?.takeIf { it.isNotBlank() }
                ?: prefs.getString("qwen_video_child_prompt", null)
            if (promptId != null) {
                ComfyApi.cancelSpecificPrompt(client, address, promptId)
                while (ComfyApi.promptIsQueued(client, address, promptId)) {
                    setQwenVideoStatus(prefs, "cancelling", "Waiting for the active frame to stop…", null)
                    delay(1500)
                    ComfyApi.cancelSpecificPrompt(client, address, promptId)
                }
            }
            val requestId = child?.optString("requestId")?.takeIf { it.isNotBlank() }
                ?: prefs.getString("qwen_video_child_request", null)
            val protectedKey = child?.optString("key")?.takeIf { it.isNotBlank() }
                ?: prefs.getString("qwen_video_child_key", null)
            if (requestId != null && protectedKey != null) {
                val key = TransportKeyProtection.unprotect(protectedKey)
                try { ComfyApi.discardSecureVideoChild(client, address, requestId, key) }
                finally { key.fill(0) }
            }
            clearQwenVideoChild(prefs)
            val finalJob = currentJob ?: job
            finalJob?.remove("child")
            finalJob?.remove("pendingAck")
            finalJob?.put("cancelRequested", true)?.put("videoState", VideoJobState.Cancelled.name)
                ?.put("status", "Video render cancelled")?.put("cancelledAt", System.currentTimeMillis())
            if (finalJob != null) persistQwenVideoJob(prefs, finalJob)
            val jobId = finalJob?.optString("jobId")
            if (!jobId.isNullOrBlank()) File(filesDir, "comfy_video_edits/$jobId").deleteRecursively()
            prefs.edit().putString("qwen_video_stage", "cancelled")
                .putString("qwen_video_status", "Video render cancelled")
                .remove("qwen_video_preview_path").commit()
            stopSelf()
            return
        } catch (error: Exception) {
            setQwenVideoStatus(prefs, "cancelling", "Waiting to reconnect and cancel: ${error.message}", null)
            delay(5000)
        }
    }

    override fun onDestroy() {
        videoScope.cancel()
        wakeLock?.takeIf { it.isHeld }?.release()
        wakeLock = null
        wifiLock?.takeIf { it.isHeld }?.release()
        wifiLock = null
        super.onDestroy()
    }

    override fun onTimeout(startId: Int, fgsType: Int) {
        val prefs = getSharedPreferences("comfyapp", Context.MODE_PRIVATE)
        if (prefs.getString("qwen_video_stage", "") in listOf("preview", "render", "pausing", "encoding", "reconnecting")) {
            runCatching {
                val job = VideoJobStore.read(filesDir)
                if (job != null) {
                    job.put("resumeState", job.optString("videoState", "Rendering"))
                        .put("videoState", VideoJobState.Paused.name)
                        .put("status", "Android paused background work. Open the app to resume.")
                    persistQwenVideoJob(prefs, job)
                }
            }
            prefs.edit().putString("qwen_video_stage", "paused")
                .putString("qwen_video_status", "Android paused background work. Open the app to resume.").commit()
        }
        stopSelf(startId)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun acquireWakeLock() {
        if (wakeLock?.isHeld == true) return
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "ComfyApp:GenerationWakeLock").apply {
            setReferenceCounted(false)
            acquire(6 * 60 * 60 * 1000L)
        }
        acquireWifiLock()
    }

    private fun acquireWifiLock() {
        if (wifiLock?.isHeld == true) return
        val wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        wifiLock = wifiManager.createWifiLock(
            WifiManager.WIFI_MODE_FULL_HIGH_PERF,
            "ComfyApp:GenerationWifiLock"
        ).apply {
            setReferenceCounted(false)
            acquire()
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "ComfyApp generation", NotificationManager.IMPORTANCE_LOW)
            channel.description = "Shows ComfyUI generation progress while the phone is locked."
            channel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val launchIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("ComfyApp is generating")
            .setContentText(notificationText)
            .setStyle(Notification.BigTextStyle().bigText(notificationText))
            .setSmallIcon(android.R.drawable.stat_sys_upload)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(Notification.CATEGORY_PROGRESS)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setProgress(100, ((notificationProgress ?: -1f) * 100).toInt().coerceIn(0, 100), notificationProgress == null)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun updateNotification() {
        runCatching {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.notify(NOTIFICATION_ID, buildNotification())
        }
    }

    private fun startQwenVideoJob() {
        if (!videoRunning.compareAndSet(false, true)) return
        videoCancelled.set(false)
        videoPauseRequested.set(getSharedPreferences("comfyapp", Context.MODE_PRIVATE)
            .getString("qwen_video_stage", "") == "pausing")
        videoScope.launch {
            val prefs = getSharedPreferences("comfyapp", Context.MODE_PRIVATE)
            try {
                runQwenVideoJob(prefs)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (!videoCancelled.get()) {
                    setQwenVideoStatus(prefs, "failed", error.message ?: "Video edit failed", null)
                }
            } finally {
                videoRunning.set(false)
                if (prefs.getString("active_prompt_id", null).isNullOrBlank() &&
                    prefs.getString("qwen_video_stage", "") != "cancelling") stopSelf()
            }
        }
    }

    private fun setQwenVideoStatus(
        prefs: android.content.SharedPreferences, stage: String, message: String, progress: Float?
    ) {
        val job = VideoJobStore.read(filesDir)
        if (job != null && job.optString("jobId") == runCatching {
                JSONObject(prefs.getString("qwen_video_job", "") ?: "").optString("jobId")
            }.getOrDefault("")) {
            val currentState = runCatching { VideoJobState.valueOf(job.optString("videoState")) }
                .getOrDefault(VideoJobState.Preparing)
            if (currentState in setOf(VideoJobState.Completed, VideoJobState.Cancelled)) return
            val cancelPending = job.optBoolean("cancelRequested", false) && stage !in setOf("cancelled")
            val effectiveStage = if (cancelPending) "cancelling" else stage
            val state = VideoJobRecord.stateForLegacy(effectiveStage)
            if (state == VideoJobState.Paused) job.put("resumeState", job.optString("videoState", "Rendering"))
            job.put("videoState", state.name).put("status", if (cancelPending) "Cancelling current frame" else message)
                .put("progress", progress ?: prefs.getFloat("qwen_video_progress", 0f))
            runCatching { persistQwenVideoJob(prefs, job) }
        }
        val cancelPending = job?.optBoolean("cancelRequested", false) == true && stage != "cancelled"
        val effectiveStage = if (cancelPending) "cancelling" else stage
        val effectiveMessage = if (cancelPending) "Cancelling current frame" else message
        prefs.edit().putString("qwen_video_stage", effectiveStage).putString("qwen_video_status", effectiveMessage)
            .putFloat("qwen_video_progress", progress ?: prefs.getFloat("qwen_video_progress", 0f)).commit()
        notificationText = effectiveMessage
        notificationProgress = progress
        updateNotification()
    }

    private fun persistQwenVideoJob(prefs: android.content.SharedPreferences, job: JSONObject) {
        VideoJobStore.write(filesDir, job)
        check(prefs.edit().putString("qwen_video_job", job.toString()).commit()) {
            "Could not persist the video job state."
        }
    }

    private suspend fun finishPendingVideoAck(
        prefs: android.content.SharedPreferences,
        address: String,
        jobDir: File,
        job: JSONObject
    ) {
        val client = ComfyApi.clientForAddress(this, OkHttpClient.Builder().callTimeout(15, TimeUnit.SECONDS).build(), address)
        while (!videoCancelled.get()) {
            val pending = job.optJSONObject("pendingAck") ?: runCatching {
                JSONObject(prefs.getString("qwen_video_pending_ack", "") ?: "")
            }.getOrNull() ?: return
            val frame = pending.optInt("frame", -1)
            val frameFile = File(jobDir, "frame_${frame.toString().padStart(2, '0')}.png")
            if (frame < 0 || !validQwenVideoFrame(frameFile)) return
            try {
                val key = TransportKeyProtection.unprotect(pending.getString("key"))
                try {
                    ComfyApi.acknowledgeSecureVideoFrame(client, address, pending.getString("requestId"),
                        pending.getString("token"), key)
                } finally { key.fill(0) }
                job.remove("pendingAck")
                if (job.optJSONObject("child")?.optInt("frame", -1) == frame) job.remove("child")
                persistQwenVideoJob(prefs, job)
                val editor = prefs.edit().remove("qwen_video_pending_ack")
                if (prefs.getInt("qwen_video_child_index", -1) == frame) {
                    editor.remove("qwen_video_child_index").remove("qwen_video_child_prompt")
                        .remove("qwen_video_child_request").remove("qwen_video_child_key")
                }
                check(editor.commit()) { "Could not finish the secure video receipt." }
                return
            } catch (error: Exception) {
                setQwenVideoStatus(prefs, "reconnecting", "Frame saved on phone; reconnecting to confirm secure receipt.", null)
                delay(5000)
            }
        }
    }

    private suspend fun runQwenVideoJob(prefs: android.content.SharedPreferences) {
        val fallbackAddress = prefs.getString("comfy_address", "127.0.0.1:8188") ?: "127.0.0.1:8188"
        val legacyJob = JSONObject(prefs.getString("qwen_video_job", "") ?: "")
            .put("legacyStage", prefs.getString("qwen_video_stage", "preview") ?: "preview")
        val job = VideoJobStore.migrateAndWrite(filesDir, legacyJob, fallbackAddress)
        val legacyCredentials = JSONObject()
            .put("childIndex", prefs.getInt("qwen_video_child_index", -1))
            .put("childPrompt", prefs.getString("qwen_video_child_prompt", ""))
            .put("childRequest", prefs.getString("qwen_video_child_request", ""))
            .put("childKey", prefs.getString("qwen_video_child_key", ""))
        runCatching { legacyCredentials.put("pendingAck", JSONObject(prefs.getString("qwen_video_pending_ack", "") ?: "")) }
        VideoJobRecord.migrateLegacyCredentials(job, legacyCredentials)
        val initialState = runCatching { VideoJobState.valueOf(job.optString("videoState")) }
            .getOrDefault(VideoJobState.Preparing)
        if (!VideoJobRecord.active(initialState)) return
        job.remove("legacyStage")
        persistQwenVideoJob(prefs, job)
        val id = job.getString("jobId")
        val jobDir = File(filesDir, "comfy_video_edits/$id").apply { mkdirs() }
        val video = File(job.getString("video"))
        require(video.isFile) { "Source video is no longer on this phone." }
        val reference = job.optString("reference").takeIf { it.isNotBlank() }?.let(::File)
        if (reference != null) require(reference.isFile) { "Reference image is no longer on this phone." }
        val mode = QwenVideoMode.valueOf(job.getString("mode"))
        require(mode != QwenVideoMode.ReplacePerson || reference != null) { "Choose a person photo." }
        val previewOnly = job.optString("intent", "render") == "preview"
        val address = job.optString("serverAddress", fallbackAddress)
        val client = ComfyApi.clientForAddress(this, OkHttpClient.Builder()
            .callTimeout(30, TimeUnit.SECONDS).build(), address)
        val seed = job.getLong("seed").toString()
        val fastSteps = job.optBoolean("fastSteps", true)
        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(video.absolutePath)
        try {
            if (!job.optBoolean("preflightDone", false)) {
                require((retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L) >= job.getLong("trim") + 2_000L) {
                    "Choose a full two-second section inside the video."
                }
                if (android.os.Build.VERSION.SDK_INT >= 30) {
                    val transfer = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_COLOR_TRANSFER)?.toIntOrNull()
                    require(!isQwenVideoHdrTransfer(transfer)) {
                        "HDR video is not supported by this editor yet. Export an SDR copy and try again."
                    }
                }
                var previous: Bitmap? = null
                try {
                    for (index in 0 until 24) {
                        val current = extractQwenVideoFrame(retriever, job.getLong("trim"), index)
                        if (previous != null && qwenVideoSceneCut(previous, current)) {
                            current.recycle()
                            throw IOException("This section contains a scene cut. Choose one continuous shot.")
                        }
                        previous?.recycle()
                        previous = current
                    }
                } finally { previous?.recycle() }
                job.put("preflightDone", true)
                val sourceWidth = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 640
                val sourceHeight = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 640
                val rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
                val displaySize = if (rotation % 180 != 0) qwenVideoContentSize(sourceHeight, sourceWidth)
                    else qwenVideoContentSize(sourceWidth, sourceHeight)
                job.put("geometry", JSONObject().put("contentWidth", displaySize.first)
                    .put("contentHeight", displaySize.second).put("rotation", rotation))
                require(android.os.StatFs(jobDir.absolutePath).availableBytes >= 256L * 1024 * 1024) {
                    "Free at least 256 MB on the phone before rendering this clip."
                }
                persistQwenVideoJob(prefs, job)
            }
            finishPendingVideoAck(prefs, address, jobDir, job)
            val geometry = job.optJSONObject("geometry") ?: throw IOException("Video dimensions were not saved.")
            val contentWidth = geometry.getInt("contentWidth")
            val contentHeight = geometry.getInt("contentHeight")
            if (previewOnly) {
                val savedPreview = File(jobDir, "preview_grid_${if (fastSteps) "pruna8" else "standard25"}.png")
                if (validQwenVideoGrid(savedPreview, contentWidth * 2, contentHeight * 2)) {
                    prefs.edit()
                        .putString("qwen_video_preview_${if (fastSteps) "fast" else "standard"}_path", savedPreview.absolutePath)
                        .putString("qwen_video_preview_${if (fastSteps) "fast" else "standard"}_job_id", id)
                        .putString("qwen_video_preview_path", savedPreview.absolutePath).commit()
                    setQwenVideoStatus(prefs, "ready", "Four-pose preview ready. Review it before rendering.", 0f)
                    return
                }
            }
            val groups = if (previewOnly) listOf(QwenVideoFrameGroup(listOf(0, 8, 16, 23)))
                else qwenVideoFrameGroups()
            for (group in groups) {
                if (videoCancelled.get()) return
                val groupStart = group.indices.first()
                val groupKey = if (previewOnly) -2 else groupStart
                val frameFiles = group.indices.map { index ->
                    File(jobDir, "frame_${index.toString().padStart(2, '0')}.png")
                }
                if (!previewOnly && frameFiles.all { validQwenVideoFrame(it) }) {
                    job.put("nextFrame", group.indices.last() + 1)
                    persistQwenVideoJob(prefs, job)
                    continue
                }
                val sourceFrames = group.indices.map { extractQwenVideoFrame(retriever, job.getLong("trim"), it) }
                val sourceGrid = try { buildQwenVideoPoseGrid(sourceFrames, contentWidth, contentHeight) }
                    finally { sourceFrames.forEach(Bitmap::recycle) }
                val sourceBytes = try { bitmapPng(sourceGrid) } finally { sourceGrid.recycle() }
                val refs = reference?.let { listOf(it.readBytes()) }.orEmpty()
                val roles = if (reference != null) listOf(
                    if (mode == QwenVideoMode.ReplacePerson)
                        "replacement person appearance and clothing; apply this person's complete visible appearance to the person in each matching source panel"
                    else "appearance reference for the requested edits"
                ) else emptyList()
                val requestPrompt = qwenVideoPoseGridPrompt(mode, job.optString("prompt"), reference != null)
                var result: GenerateResult? = null
                while (result == null && !videoCancelled.get()) {
                    try {
                        val childIndex = prefs.getInt("qwen_video_child_index", -1)
                        val promptId = prefs.getString("qwen_video_child_prompt", null)
                        val requestId = prefs.getString("qwen_video_child_request", null)
                        val protectedKey = prefs.getString("qwen_video_child_key", null)
                        result = if (childIndex == groupKey && promptId != null && requestId != null && protectedKey != null) {
                            val key = TransportKeyProtection.unprotect(protectedKey)
                            try {
                                ComfyApi.recoverResult(client, address, promptId, requestId, key, sourceBytes,
                                    repeatableResult = true, shouldAbort = { videoCancelled.get() },
                                    onProgress = { text, value ->
                                setQwenVideoStatus(prefs, if (previewOnly) "preview" else "render",
                                            "${if (previewOnly) "Pose preview" else "Frames ${group.indices.first() + 1}–${group.indices.last() + 1} of 24"} · ${text.replace("Preparing Qwen preview", "Encoding references")}",
                                            if (previewOnly) value else (group.indices.first() + (value ?: 0f) * 4f) / 24f)
                                    })
                        } finally { key.fill(0) }
                        } else ComfyApi.generateQwenVideoFrame(
                            this, client, address, sourceBytes, refs, roles, requestPrompt, seed,
                            promptId = UUID.randomUUID().toString(),
                            onPromptId = { childPrompt, childRequest, key ->
                                val oldChild = job.optJSONObject("child")
                                val submissionState = if (oldChild?.optString("promptId") == childPrompt) "submitted" else "prepared"
                                val protectedKey = TransportKeyProtection.protect(key)
                                job.put("child", JSONObject().put("frame", groupKey).put("groupIndices", org.json.JSONArray(group.indices))
                                    .put("outputWidth", contentWidth * 2).put("outputHeight", contentHeight * 2).put("promptId", childPrompt)
                                    .put("requestId", childRequest).put("key", protectedKey)
                                    .put("submissionState", submissionState).put("updatedAt", System.currentTimeMillis()))
                                    .put("submissionState", submissionState)
                                persistQwenVideoJob(prefs, job)
                                prefs.edit().putInt("qwen_video_child_index", groupKey)
                                    .putString("qwen_video_child_prompt", childPrompt)
                                    .putString("qwen_video_child_request", childRequest)
                                    .putString("qwen_video_child_key", protectedKey).commit()
                            },
                            shouldAbort = { videoCancelled.get() },
                            onProgress = { text, value ->
                                if (text.contains("step", ignoreCase = true) || !text.contains("Waiting", ignoreCase = true))
                                    setQwenVideoStatus(prefs, if (previewOnly) "preview" else "render",
                                        "${if (previewOnly) "Pose preview" else "Frames ${group.indices.first() + 1}–${group.indices.last() + 1} of 24"} · ${text.replace("Preparing Qwen preview", "Encoding references")}",
                                        if (previewOnly) value else (group.indices.first() + (value ?: 0f) * 4f) / 24f)
                            },
                        poseGuidedGrid = mode == QwenVideoMode.ReplacePerson,
                        fastSteps = fastSteps
                        )
                    } catch (pending: RemoteGenerationPendingException) {
                        setQwenVideoStatus(prefs, if (previewOnly) "preview" else "render",
                            "Connection lost. Reconnecting to frame group ${groupStart + 1} of 24", groupStart / 24f)
                        delay(5000)
                    } catch (lost: SecureTransportUnavailableException) {
                        setQwenVideoStatus(prefs, if (previewOnly) "preview" else "render",
                            "Secure transport unavailable. Reconnecting to frame group ${groupStart + 1}", groupStart / 24f)
                        delay(5000)
                    }
                }
                if (videoCancelled.get()) return
                val completed = requireNotNull(result)
                require(validQwenVideoGrid(completed.bytes, contentWidth * 2, contentHeight * 2)) {
                    "ComfyUI changed the 2×2 frame grid. No generated tiles were accepted."
                }
                val token = requireNotNull(completed.secureToken) { "ComfyUI did not return a retryable result token." }
                val child = requireNotNull(job.optJSONObject("child")) { "Video child credentials were not checkpointed." }
                val requestId = child.getString("requestId")
                val protectedKey = child.getString("key")
                val pendingAck = JSONObject()
                    .put("requestId", requestId).put("key", protectedKey).put("token", token)
                    .put("frame", groupKey).put("groupIndices", org.json.JSONArray(group.indices))
                job.put("pendingAck", pendingAck)
                persistQwenVideoJob(prefs, job)
                require(prefs.edit().putString("qwen_video_pending_ack", pendingAck.toString()).commit()) { "Could not save video result receipt state." }
                val generatedGrid = decodeQwenVideoGrid(completed.bytes, contentWidth * 2, contentHeight * 2)
                    ?: throw IOException("Could not decode the generated pose grid.")
                val tiles = try { splitQwenVideoPoseGrid(generatedGrid, contentWidth, contentHeight) }
                    finally { generatedGrid.recycle() }
                try {
                    tiles.forEachIndexed { tileIndex, tile ->
                        writeAtomicVideoFrame(frameFiles[tileIndex], bitmapPng(tile))
                    }
                } finally { tiles.forEach(Bitmap::recycle) }
                if (previewOnly) writeAtomicVideoFrame(File(jobDir, "preview_grid.png"), completed.bytes)
                val nextFrame = if (previewOnly) 0 else group.indices.last() + 1
                val acceptedGroups = job.optJSONArray("acceptedGroups") ?: org.json.JSONArray()
                val acceptedKey = if (previewOnly) "preview" else groupStart.toString()
                val alreadyRecorded = (0 until acceptedGroups.length()).any {
                    acceptedGroups.optJSONObject(it)?.optString("key") == acceptedKey
                }
                if (!alreadyRecorded) acceptedGroups.put(JSONObject().put("key", acceptedKey)
                    .put("frames", org.json.JSONArray(group.indices)).put("width", contentWidth * 2)
                    .put("height", contentHeight * 2).put("acceptedAt", System.currentTimeMillis()))
                job.put("pipelineVersion", 2).put("acceptedGroups", acceptedGroups).put("nextFrame", nextFrame)
                if (!previewOnly) job.put("renderElapsedMs",
                    job.optLong("renderElapsedMs", 0L) + (completed.totalElapsedMs ?: 0L))
                persistQwenVideoJob(prefs, job)
                finishPendingVideoAck(prefs, address, jobDir, job)
                if (previewOnly) {
                    val previewFile = File(jobDir, "preview_grid_${if (fastSteps) "pruna8" else "standard25"}.png")
                    if (!File(jobDir, "preview_grid.png").renameTo(previewFile)) {
                        atomicCopyFile(File(jobDir, "preview_grid.png"), previewFile)
                    }
                prefs.edit().putString("qwen_video_preview_${if (fastSteps) "fast" else "standard"}_path", previewFile.absolutePath)
                    .putString("qwen_video_preview_${if (fastSteps) "fast" else "standard"}_job_id", id)
                    .putString("qwen_video_preview_path", previewFile.absolutePath).commit()
                    setQwenVideoStatus(prefs, "ready", "Four-pose preview ready. Review pose and clothing before rendering.", 0f)
                    return
                }
                val estimatedRemaining = job.optLong("renderElapsedMs", 0L) / maxOf(1, (nextFrame / 4)) * ((24 - nextFrame) / 4)
                val estimate = if (nextFrame < 24 && estimatedRemaining > 0) " · about ${formatGenerationDuration(estimatedRemaining)} left" else ""
                setQwenVideoStatus(prefs, "render", "Frames $nextFrame of 24 complete$estimate", nextFrame / 24f)
                if (videoPauseRequested.get()) {
                    setQwenVideoStatus(prefs, "paused", "Paused after frame $nextFrame of 24", nextFrame / 24f)
                    return
                }
            }
            if (videoCancelled.get()) return
            setQwenVideoStatus(prefs, "encoding", "Encoding video on phone", 0.98f)
            val output = File(jobDir, "result.mp4")
            val silentOutput = File(jobDir, "result.silent.mp4")
            encodeQwenVideoFrames(jobDir, silentOutput, geometry.getInt("contentWidth"),
                geometry.getInt("contentHeight")) { videoCancelled.get() }
            if (videoCancelled.get()) return
            if (job.optBoolean("preserveAudio", true)) {
                try { remuxOriginalAudio(silentOutput, video, job.getLong("trim"), 2_000L) {
                    videoCancelled.get()
                } }
                catch (error: Exception) {
                    job.put("audioRestoreFailed", true).put("audioRestoreError", error.message ?: "Audio restore failed")
                        .put("silentResultPath", silentOutput.absolutePath)
                    persistQwenVideoJob(prefs, job)
                    setQwenVideoStatus(prefs, "failed", "Audio restoration failed. Silent video retained at $silentOutput. Retry audio or save the silent video.", null)
                    return
                }
            }
            if (silentOutput != output) atomicCopyFile(silentOutput, output)
            val first = File(jobDir, "frame_00.png").readBytes()
            val poster = decodePreview(first) ?: throw IOException("Could not decode the video poster.")
            val original = extractQwenVideoFrame(retriever, job.getLong("trim"), 0)
            val originalBytes = bitmapPng(original)
            original.recycle()
            val resultId = job.optLong("resultId", VideoJobRecord.stableResultId(id))
            val videoResult = GenerateResult(resultId,
                if (mode == QwenVideoMode.ReplacePerson) "Qwen Video · Replace Person" else "Qwen Video · Edit Anything",
                SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(System.currentTimeMillis())),
                output.readBytes(), poster, decodePreview(originalBytes) ?: poster,
                mediaType = GenerationMediaType.Video, originalVideoPath = video.absolutePath,
                videoTrimStartMs = job.getLong("trim"), durationMs = 2_000L,
                modelFamily = ModelFamily.QwenImage21,
                totalElapsedMs = job.optLong("renderElapsedMs", 0L))
            saveHistoryResult(videoResult, originalBytes)
            job.put("videoState", VideoJobState.Completed.name).put("status", "Video ready")
                .put("progress", 1f).put("completedAt", System.currentTimeMillis())
                .put("resultStored", true).put("audioRestoreFailed", false)
            persistQwenVideoJob(prefs, job)
            prefs.edit().putLong("qwen_video_result_id", resultId)
                .remove("qwen_video_preview_path").commit()
            setQwenVideoStatus(prefs, "complete", "Video ready", 1f)
            jobDir.deleteRecursively()
        } finally {
            retriever.release()
        }
    }

    companion object {
        private const val CHANNEL_ID = "comfyapp_generation"
        private const val NOTIFICATION_ID = 8188
        const val EXTRA_TEXT = "com.local.comfyapp.EXTRA_TEXT"
        const val EXTRA_PROGRESS = "com.local.comfyapp.EXTRA_PROGRESS"
        const val ACTION_QWEN_VIDEO = "com.local.comfyapp.QWEN_VIDEO"
        const val ACTION_QWEN_PAUSE = "com.local.comfyapp.QWEN_VIDEO_PAUSE"
        const val ACTION_QWEN_CANCEL = "com.local.comfyapp.QWEN_VIDEO_CANCEL"
    }
}

private enum class Screen { Home, Main, Queue, History, Settings, Result, PoseEditor }

/** Model selection is intentionally independent from the task selected in a workspace. */
internal enum class ModelFamily(val label: String, val detail: String) {
    Flux2Klein9B("Flux 2 Klein 9B", "Fast image editing and pose transfer"),
    QwenImage21("Qwen Image 2.1", "Create, edit, reference and character workflows"),
    WanVideo("Wan Video", "Person replacement video workflows"),
    LegacyQwen("Legacy Qwen", "Earlier Qwen Image Edit workflow")
}

internal enum class LoraCapability {
    None,
    StandardTwo
}

internal enum class CharacterSheetMode(val label: String) {
    Angles("Angles"),
    Poses("Poses")
}

internal enum class CharacterSheetRenderStrategy(val label: String) {
    Fast("Fast"),
    Quality("Quality")
}

internal enum class Qwen21Aspect(val label: String, val width: Int, val height: Int) {
    Square("Square", 992, 992),
    Portrait("Portrait", 768, 1024),
    Landscape("Landscape", 1024, 768)
}

internal enum class PhysiqueTransferScope(val label: String, val promptLabel: String) {
    UpperTorso("Upper torso", "upper-body"),
    WholeVisibleBody("Whole visible body", "whole visible body")
}

internal enum class CharacterSheetPanelSize(val label: String, val width: Int, val height: Int) {
    LowVram("768 x 576 - Low VRAM", 768, 576),
    Balanced("1024 x 720 - Balanced", 1024, 720),
    Detail("1024 x 1024 - Detail", 1024, 1024)
}

private enum class CharacterSheetPosePreset(val label: String, val panels: List<String>) {
    Casual("Casual", listOf("Standing naturally, facing camera", "Walking naturally", "Relaxed seated pose", "Leaning casually against a wall")),
    Seated("Seated", listOf("Seated upright, full body", "Seated with legs crossed", "Seated relaxed on a chair", "Seated on the floor, full body")),
    Standing("Standing", listOf("Standing front-facing, full body", "Standing three-quarter view", "Standing side profile", "Standing back view")),
    Yoga("Yoga and flexibility", listOf("Standing yoga pose", "Seated yoga pose", "Balanced flexibility pose", "Floor stretch pose")),
    Action("Action", listOf("Walking forward", "Turning naturally", "Dynamic athletic stance", "Relaxed finishing pose")),
    Adult("Adult or erotic", listOf("Adult seated pose", "Adult reclining pose", "Adult standing pose", "Adult yoga or flexibility pose")),
    Custom("Custom", List(4) { "Describe pose ${it + 1}" })
}

private val ANGLE_PANELS = listOf(
    "Front view, full body",
    "Three-quarter view, full body",
    "Side profile, full body",
    "Back view, full body"
)

private val HUMAN_CREATOR_VIEW_PANELS = listOf(
    "Front view, full body",
    "Front-left three-quarter view, full body",
    "Left side profile, full body",
    "Front-right three-quarter view, full body",
    "Right side profile, full body",
    "Back view, full body"
)

internal enum class WorkflowMode(
    val label: String,
    val description: String,
    val defaultPrompt: String,
    val defaultSteps: Int,
    val defaultCfg: Float,
    val defaultMegapixels: Float,
    val defaultDenoise: Float,
    val needsPoseImage: Boolean,
    val loraCapability: LoraCapability
) {
    FluxEdit(
        label = "Image Edit",
        description = "Flux 2 Klein",
        defaultPrompt = "Make a natural, realistic photo edit while preserving lighting and identity.",
        defaultSteps = 6,
        defaultCfg = 5f,
        defaultMegapixels = 1f,
        defaultDenoise = 1f,
        needsPoseImage = false,
        loraCapability = LoraCapability.StandardTwo
    ),
    PoseTransfer(
        label = "Pose",
        description = "F2K 9B transfer",
        defaultPrompt = "Change character on image 1 to match character from image 2 womwn wearing jeans",
        defaultSteps = 4,
        defaultCfg = 1f,
        defaultMegapixels = 1f,
        defaultDenoise = 1f,
        needsPoseImage = true,
        loraCapability = LoraCapability.StandardTwo
    ),
    QwenEdit(
        label = "Qwen",
        description = "Qwen Image Edit",
        defaultPrompt = "Describe the exact edit. Keep the subject, composition, lighting, and all details not named in the edit unchanged.",
        defaultSteps = 12,
        defaultCfg = 4f,
        defaultMegapixels = 1f,
        defaultDenoise = 1f,
        needsPoseImage = false,
        loraCapability = LoraCapability.None
    ),
    Qwen21StandardCreate(
        label = "Image Edit",
        description = "Qwen Image 2.1 · standard sampler",
        defaultPrompt = "Describe the exact edit. Preserve the subject's identity, composition, lighting, camera perspective, and every detail not explicitly changed.",
        defaultSteps = 8,
        defaultCfg = 1f,
        defaultMegapixels = 1f,
        defaultDenoise = 1f,
        needsPoseImage = false,
        loraCapability = LoraCapability.None
    ),
    Qwen21StandardCharacterSheet(
        label = "Character Sheet",
        description = "Qwen Image 2.1 standard character sheet",
        defaultPrompt = "",
        defaultSteps = 8,
        defaultCfg = 1f,
        defaultMegapixels = 1f,
        defaultDenoise = 1f,
        needsPoseImage = false,
        loraCapability = LoraCapability.None
    ),
    Qwen21SheetDesignerV13("Sheet Designer V1.3", "Qwen Image 2.1 · role-aware character sheet designer", "", 25, 1f, 1f, 1f, false, LoraCapability.None),
    Qwen21SheetDesignerV12("Sheet Designer V1.2", "Qwen Image 2.1 · legacy reference-plan designer", "", 25, 1f, 1f, 1f, false, LoraCapability.None),
    Qwen21PoseStudio("3D Pose Studio", "Qwen Image 2.1 · interactive VNCCS mannequin pose", "", 25, 1f, 1f, 1f, false, LoraCapability.None),
    Qwen21SheetDesignerV13Fast("Sheet Designer V1.3 — Pruna Experimental", "Pruna 8-step · custom multi-image conditioning not quality-benchmarked", "", 8, 1f, 1f, 1f, false, LoraCapability.None),
    Qwen21SheetDesignerV12Fast("Sheet Designer V1.2 — Pruna Experimental", "Pruna 8-step · custom multi-image conditioning not quality-benchmarked", "", 8, 1f, 1f, 1f, false, LoraCapability.None),
    Qwen21PoseStudioFast("3D Pose Studio — Pruna Experimental", "Pruna 8-step · pose-LoRA stack not quality-benchmarked", "", 8, 1f, 1f, 1f, false, LoraCapability.None),
    Qwen21StandardPoseTransfer(
        label = "Pose Transfer",
        description = "Qwen Image 2.1 standard pose transfer",
        defaultPrompt = "",
        defaultSteps = 8,
        defaultCfg = 1f,
        defaultMegapixels = 1f,
        defaultDenoise = 1f,
        needsPoseImage = true,
        loraCapability = LoraCapability.None
    ),
    Qwen21StandardExpressionTransfer(
        label = "Expression Transfer",
        description = "Qwen Image 2.1 standard expression transfer",
        defaultPrompt = "",
        defaultSteps = 8,
        defaultCfg = 1f,
        defaultMegapixels = 1f,
        defaultDenoise = 1f,
        needsPoseImage = true,
        loraCapability = LoraCapability.None
    ),
    Qwen21StandardPhysiqueTransfer(
        label = "Physique Transfer",
        description = "Qwen Image 2.1 standard physique transfer",
        defaultPrompt = "",
        defaultSteps = 8,
        defaultCfg = 1f,
        defaultMegapixels = 1f,
        defaultDenoise = 1f,
        needsPoseImage = true,
        loraCapability = LoraCapability.None
    ),
    Qwen21StandardHumanCreator(
        label = "Human Creator",
        description = "Qwen Image 2.1 front + back reference views",
        defaultPrompt = "",
        defaultSteps = 8,
        defaultCfg = 1f,
        defaultMegapixels = 1f,
        defaultDenoise = 1f,
        needsPoseImage = true,
        loraCapability = LoraCapability.None
    ),
    Qwen21MultiReference(
        label = "Multi-reference",
        description = "Canvas plus ordered references",
        defaultPrompt = "Use the ordered reference images only for the roles assigned below. Preserve the canvas composition unless explicitly requested otherwise.",
        defaultSteps = 25,
        defaultCfg = 1f,
        defaultMegapixels = 1f,
        defaultDenoise = 1f,
        needsPoseImage = false,
        loraCapability = LoraCapability.None
    ),
    Qwen21TurboCreate("Create — Turbo GGUF", "F16 Turbo GGUF · 8 steps · CFG 1", "", 8, 1f, 1f, 1f, false, LoraCapability.None),
    Qwen21TurboEdit("Edit — Turbo GGUF", "F16 Turbo GGUF · 8 steps · CFG 1", "Describe the exact edit. Keep the subject, composition, lighting, and all details not named in the edit unchanged.", 8, 1f, 1f, 1f, false, LoraCapability.None),
    Qwen21TurboMultiReference("Multi-reference — Turbo F16", "Turbo F16 GGUF · canvas + up to 9 ordered references · 8 steps", "Create a faithful edit using each reference only for its assigned role. Preserve the canvas composition except where the requested change requires otherwise.", 8, 1f, 1f, 1f, false, LoraCapability.None),
    Qwen21TurboQ8Create("Create — Turbo GGUF Q8", "Q8 Turbo GGUF · 8 steps · CFG 1", "", 8, 1f, 1f, 1f, false, LoraCapability.None),
    Qwen21TurboQ8Edit("Edit — Turbo GGUF Q8", "Q8 Turbo GGUF · 8 steps · CFG 1", "Describe the exact edit. Keep the subject, composition, lighting, and all details not named in the edit unchanged.", 8, 1f, 1f, 1f, false, LoraCapability.None),
    Qwen21TurboQ8MultiReference("Multi-reference — Turbo Q8", "Turbo Q8 GGUF · canvas + up to 9 ordered references · 8 steps", "Create a faithful edit using each reference only for its assigned role. Preserve the canvas composition except where the requested change requires otherwise.", 8, 1f, 1f, 1f, false, LoraCapability.None),
    Qwen21Pruna8Step(
        label = "Pruna 8-Step",
        description = "Experimental Qwen Image 2.1 edit",
        defaultPrompt = "Make the requested edit to the image. Preserve the subject's identity, pose, composition, lighting, and all details not explicitly changed.",
        defaultSteps = 8,
        defaultCfg = 1f,
        defaultMegapixels = 1f,
        defaultDenoise = 1f,
        needsPoseImage = false,
        loraCapability = LoraCapability.None
    ),
    Qwen21CreateFast("Create - Fast", "Pruna 8-step + Kitchen Attention", "", 8, 1f, 1f, 1f, false, LoraCapability.None),
    Qwen21EditFast("Edit - Fast", "Pruna 8-step + Kitchen Attention", "Describe the exact edit. Keep the subject, composition, lighting, and all details not named in the edit unchanged.", 8, 1f, 1f, 1f, false, LoraCapability.None),
    Qwen21PoseFast("Pose - Fast", "Pruna 8-step + Kitchen Attention", "", 8, 1f, 1f, 1f, true, LoraCapability.None),
    Qwen21CharacterReplacementFast("Character Replacement - Fast", "Whole-person swap · source pose/scene · BFS body-swap LoRA", "", 8, 1f, 1f, 1f, true, LoraCapability.None),
    Qwen21MultiReferenceFast("Multi-reference — Pruna 8-step Fast", "Int8 ConvRot · Pruna 8-step + Kitchen Attention", "Create a faithful edit using each reference only for its assigned role. Preserve the canvas composition except where the requested change requires otherwise.", 8, 1f, 1f, 1f, false, LoraCapability.None),
    Qwen21CharacterSheetFast("Character Sheet - Fast", "Pruna 8-step + Kitchen Attention", "", 8, 1f, 1f, 1f, false, LoraCapability.None),
    Qwen21ExpressionFast("Expression - Fast", "Pruna 8-step + Kitchen Attention", "", 8, 1f, 1f, 1f, true, LoraCapability.None),
    Qwen21PhysiqueFast("Physique - Fast", "Pruna 8-step + Kitchen Attention", "", 8, 1f, 1f, 1f, true, LoraCapability.None),
    Qwen21HumanCreatorFast("Human Creator - Fast", "Pruna 8-step + Kitchen Attention", "", 8, 1f, 1f, 1f, true, LoraCapability.None),
    Qwen21Pruna8StepFast("Pruna 8-Step - Fast", "Kitchen Attention · Qwen Image 2.1", "Make the requested edit to the image. Preserve the subject's identity, pose, composition, lighting, and all details not explicitly changed.", 8, 1f, 1f, 1f, false, LoraCapability.None),
    Qwen21VideoEdit("Video Edit (Experimental)", "Qwen 2.1 frame editor", "", 8, 1f, 0.41f, 1f, false, LoraCapability.None),
    VideoPersonReplace(
        label = "Video Person Replace",
        description = "Wan VACE / Animate",
        defaultPrompt = "Replace the visible person with the reference person. Preserve source movement, framing, scene, lighting, and timing.",
        defaultSteps = 6,
        defaultCfg = 1f,
        defaultMegapixels = 0.23f,
        defaultDenoise = 1f,
        needsPoseImage = false,
        loraCapability = LoraCapability.None
    )
}

internal fun WorkflowMode.isQwen21Fast(): Boolean = this in setOf(
    WorkflowMode.Qwen21CreateFast, WorkflowMode.Qwen21EditFast, WorkflowMode.Qwen21PoseFast,
    WorkflowMode.Qwen21MultiReferenceFast, WorkflowMode.Qwen21CharacterSheetFast,
    WorkflowMode.Qwen21CharacterReplacementFast, WorkflowMode.Qwen21ExpressionFast, WorkflowMode.Qwen21PhysiqueFast,
    WorkflowMode.Qwen21HumanCreatorFast, WorkflowMode.Qwen21Pruna8StepFast,
    WorkflowMode.Qwen21SheetDesignerV13Fast, WorkflowMode.Qwen21SheetDesignerV12Fast,
    WorkflowMode.Qwen21PoseStudioFast
)

internal fun WorkflowMode.isQwen21Turbo(): Boolean = this == WorkflowMode.Qwen21TurboCreate ||
    this == WorkflowMode.Qwen21TurboEdit || this == WorkflowMode.Qwen21TurboMultiReference ||
    this == WorkflowMode.Qwen21TurboQ8Create || this == WorkflowMode.Qwen21TurboQ8Edit ||
    this == WorkflowMode.Qwen21TurboQ8MultiReference

internal fun WorkflowMode.isQwen21TurboQ8(): Boolean = this == WorkflowMode.Qwen21TurboQ8Create ||
    this == WorkflowMode.Qwen21TurboQ8Edit || this == WorkflowMode.Qwen21TurboQ8MultiReference

internal fun WorkflowMode.isQwen21TurboMultiReference(): Boolean =
    this == WorkflowMode.Qwen21TurboMultiReference || this == WorkflowMode.Qwen21TurboQ8MultiReference

internal fun WorkflowMode.isQwen21TurboCreate(): Boolean = this == WorkflowMode.Qwen21TurboCreate ||
    this == WorkflowMode.Qwen21TurboQ8Create

internal fun WorkflowMode.qwen21TurboBaseMode(): WorkflowMode = when (this) {
    WorkflowMode.Qwen21TurboQ8Create -> WorkflowMode.Qwen21TurboCreate
    WorkflowMode.Qwen21TurboQ8Edit -> WorkflowMode.Qwen21TurboEdit
    WorkflowMode.Qwen21TurboQ8MultiReference -> WorkflowMode.Qwen21TurboMultiReference
    else -> this
}

internal fun WorkflowMode.isQwen21Create(): Boolean = this == WorkflowMode.Qwen21StandardCreate ||
    this == WorkflowMode.Qwen21CreateFast || this.isQwen21TurboCreate()

internal fun WorkflowMode.isQwenSheetDesigner(): Boolean =
    qwen21OriginalMode() == WorkflowMode.Qwen21SheetDesignerV13 ||
        qwen21OriginalMode() == WorkflowMode.Qwen21SheetDesignerV12

internal fun WorkflowMode.isQwen21PoseStudio(): Boolean = qwen21OriginalMode() == WorkflowMode.Qwen21PoseStudio

internal fun WorkflowMode.qwen21OriginalMode(): WorkflowMode = when (this) {
    WorkflowMode.Qwen21TurboQ8Create -> WorkflowMode.Qwen21TurboCreate
    WorkflowMode.Qwen21TurboQ8Edit -> WorkflowMode.Qwen21TurboEdit
    WorkflowMode.Qwen21TurboMultiReference, WorkflowMode.Qwen21TurboQ8MultiReference -> WorkflowMode.Qwen21MultiReference
    WorkflowMode.Qwen21CreateFast -> WorkflowMode.Qwen21StandardCreate
    WorkflowMode.Qwen21EditFast -> WorkflowMode.QwenEdit
    WorkflowMode.Qwen21PoseFast -> WorkflowMode.Qwen21StandardPoseTransfer
    WorkflowMode.Qwen21CharacterReplacementFast -> WorkflowMode.Qwen21CharacterReplacementFast
    WorkflowMode.Qwen21MultiReferenceFast -> WorkflowMode.Qwen21MultiReference
    WorkflowMode.Qwen21CharacterSheetFast -> WorkflowMode.Qwen21StandardCharacterSheet
    WorkflowMode.Qwen21ExpressionFast -> WorkflowMode.Qwen21StandardExpressionTransfer
    WorkflowMode.Qwen21PhysiqueFast -> WorkflowMode.Qwen21StandardPhysiqueTransfer
    WorkflowMode.Qwen21HumanCreatorFast -> WorkflowMode.Qwen21StandardHumanCreator
    WorkflowMode.Qwen21Pruna8StepFast -> WorkflowMode.Qwen21Pruna8Step
    WorkflowMode.Qwen21SheetDesignerV13Fast -> WorkflowMode.Qwen21SheetDesignerV13
    WorkflowMode.Qwen21SheetDesignerV12Fast -> WorkflowMode.Qwen21SheetDesignerV12
    WorkflowMode.Qwen21PoseStudioFast -> WorkflowMode.Qwen21PoseStudio
    else -> this
}

internal fun WorkflowMode.qwen21GraphMode(): WorkflowMode =
    if (isQwen21TurboMultiReference()) this else qwen21OriginalMode()

private fun WorkflowMode.isQwen21MultiReference(): Boolean =
    qwen21OriginalMode() == WorkflowMode.Qwen21MultiReference

internal fun ModelFamily.workflowTasks(): List<WorkflowMode> =
    workspaceModes()

internal fun WorkflowMode.qwen21FastMode(): WorkflowMode = when (this) {
    WorkflowMode.Qwen21StandardCreate -> WorkflowMode.Qwen21CreateFast
    WorkflowMode.QwenEdit -> WorkflowMode.Qwen21EditFast
    WorkflowMode.Qwen21StandardPoseTransfer -> WorkflowMode.Qwen21PoseFast
    WorkflowMode.Qwen21MultiReference -> WorkflowMode.Qwen21MultiReferenceFast
    WorkflowMode.Qwen21StandardCharacterSheet -> WorkflowMode.Qwen21CharacterSheetFast
    WorkflowMode.Qwen21StandardExpressionTransfer -> WorkflowMode.Qwen21ExpressionFast
    WorkflowMode.Qwen21StandardPhysiqueTransfer -> WorkflowMode.Qwen21PhysiqueFast
    WorkflowMode.Qwen21StandardHumanCreator -> WorkflowMode.Qwen21HumanCreatorFast
    WorkflowMode.Qwen21Pruna8Step -> WorkflowMode.Qwen21Pruna8StepFast
    WorkflowMode.Qwen21SheetDesignerV13 -> WorkflowMode.Qwen21SheetDesignerV13Fast
    WorkflowMode.Qwen21SheetDesignerV12 -> WorkflowMode.Qwen21SheetDesignerV12Fast
    WorkflowMode.Qwen21PoseStudio -> WorkflowMode.Qwen21PoseStudioFast
    else -> this
}

internal enum class VideoEngine(val label: String, val detail: String) {
    Fast("Fast", "Wan VACE 1.3B - practical, lower likeness fidelity"),
    Quality("Quality", "Wan Animate 14B - expected 15-40 min for 2.75 seconds")
}

internal enum class QwenVideoMode(val label: String) {
    EditAnything("Edit Anything"), ReplacePerson("Replace Person")
}

private enum class GenerationMediaType { Image, Video }

private fun WorkflowMode.isQwenStandardReferenceTransfer(): Boolean =
    qwen21OriginalMode() == WorkflowMode.Qwen21StandardPoseTransfer ||
        qwen21OriginalMode() == WorkflowMode.Qwen21StandardExpressionTransfer ||
        qwen21OriginalMode() == WorkflowMode.Qwen21StandardPhysiqueTransfer

private fun WorkflowMode.isQwenStandardHumanCreator(): Boolean = qwen21OriginalMode() == WorkflowMode.Qwen21StandardHumanCreator

internal fun ModelFamily.usesQwenOptionalLoras(mode: WorkflowMode): Boolean = when (this) {
    ModelFamily.QwenImage21 -> mode in workspaceModes() && mode.qwen21OriginalMode() != WorkflowMode.Qwen21Pruna8Step &&
        mode != WorkflowMode.Qwen21VideoEdit
    else -> false
}

internal fun ModelFamily.defaultWorkflow(): WorkflowMode = when (this) {
    ModelFamily.Flux2Klein9B -> WorkflowMode.FluxEdit
    ModelFamily.QwenImage21 -> WorkflowMode.Qwen21StandardCreate
    ModelFamily.WanVideo -> WorkflowMode.VideoPersonReplace
    ModelFamily.LegacyQwen -> WorkflowMode.QwenEdit
}

internal fun normalizeWorkflowSelection(family: ModelFamily, mode: WorkflowMode): Pair<ModelFamily, WorkflowMode> = when {
    mode.isQwen21Fast() || mode == WorkflowMode.Qwen21Pruna8Step ||
        mode == WorkflowMode.Qwen21MultiReference || mode == WorkflowMode.Qwen21VideoEdit || mode.isQwen21Turbo() ||
        mode.isQwenSheetDesigner() || mode.isQwen21PoseStudio() ->
        ModelFamily.QwenImage21 to mode
    else -> family to mode
}

internal fun validateQwen21GraphModel(graph: JSONObject) {
    val nodes = graph.keys().asSequence().mapNotNull { id -> graph.optJSONObject(id) }.toList()
    require(nodes.none { it.optString("class_type") == "UnetLoaderGGUFAdvanced" }) {
        "Wrong workflow graph: Qwen Image 2.1 cannot use a GGUF model loader. Re-select a Qwen Image 2.1 workflow."
    }
    val unets = nodes.filter { it.optString("class_type") == "UNETLoader" }
    require(unets.size == 1 && unets.single().optJSONObject("inputs")?.optString("unet_name") ==
        "qwen_image_2.1_int8_convrot.safetensors") {
        "Invalid Qwen Image 2.1 graph: expected the Int8 ConvRot model loader."
    }
}

internal fun WorkflowMode.legacyModelFamily(): ModelFamily = when (this) {
    WorkflowMode.FluxEdit, WorkflowMode.PoseTransfer -> ModelFamily.Flux2Klein9B
    WorkflowMode.QwenEdit -> ModelFamily.LegacyQwen
    WorkflowMode.VideoPersonReplace -> ModelFamily.WanVideo
    WorkflowMode.Qwen21VideoEdit -> ModelFamily.QwenImage21
    WorkflowMode.Qwen21MultiReference -> ModelFamily.QwenImage21
    WorkflowMode.Qwen21TurboCreate, WorkflowMode.Qwen21TurboEdit, WorkflowMode.Qwen21TurboMultiReference,
    WorkflowMode.Qwen21TurboQ8Create, WorkflowMode.Qwen21TurboQ8Edit, WorkflowMode.Qwen21TurboQ8MultiReference -> ModelFamily.QwenImage21
    WorkflowMode.Qwen21CreateFast, WorkflowMode.Qwen21EditFast, WorkflowMode.Qwen21PoseFast,
    WorkflowMode.Qwen21CharacterReplacementFast, WorkflowMode.Qwen21MultiReferenceFast, WorkflowMode.Qwen21CharacterSheetFast,
    WorkflowMode.Qwen21SheetDesignerV13, WorkflowMode.Qwen21SheetDesignerV12, WorkflowMode.Qwen21PoseStudio,
    WorkflowMode.Qwen21SheetDesignerV13Fast, WorkflowMode.Qwen21SheetDesignerV12Fast, WorkflowMode.Qwen21PoseStudioFast,
    WorkflowMode.Qwen21ExpressionFast, WorkflowMode.Qwen21PhysiqueFast,
    WorkflowMode.Qwen21HumanCreatorFast, WorkflowMode.Qwen21Pruna8StepFast -> ModelFamily.QwenImage21
    else -> ModelFamily.QwenImage21
}

internal fun ModelFamily.workspaceModes(): List<WorkflowMode> = when (this) {
    ModelFamily.Flux2Klein9B -> listOf(WorkflowMode.FluxEdit, WorkflowMode.PoseTransfer)
    ModelFamily.QwenImage21 -> listOf(
        WorkflowMode.Qwen21StandardCreate, WorkflowMode.Qwen21CreateFast,
        WorkflowMode.Qwen21TurboCreate,
        WorkflowMode.Qwen21TurboMultiReference,
        WorkflowMode.Qwen21TurboQ8Create,
        WorkflowMode.Qwen21TurboQ8MultiReference,
        WorkflowMode.QwenEdit, WorkflowMode.Qwen21EditFast,
        WorkflowMode.Qwen21TurboEdit,
        WorkflowMode.Qwen21TurboQ8Edit,
        WorkflowMode.Qwen21StandardPoseTransfer, WorkflowMode.Qwen21PoseFast,
        WorkflowMode.Qwen21CharacterReplacementFast,
        WorkflowMode.Qwen21MultiReference, WorkflowMode.Qwen21MultiReferenceFast,
        WorkflowMode.Qwen21StandardCharacterSheet, WorkflowMode.Qwen21CharacterSheetFast,
        WorkflowMode.Qwen21SheetDesignerV13, WorkflowMode.Qwen21SheetDesignerV12, WorkflowMode.Qwen21PoseStudio,
        WorkflowMode.Qwen21SheetDesignerV13Fast, WorkflowMode.Qwen21SheetDesignerV12Fast, WorkflowMode.Qwen21PoseStudioFast,
        WorkflowMode.Qwen21StandardExpressionTransfer, WorkflowMode.Qwen21ExpressionFast,
        WorkflowMode.Qwen21StandardPhysiqueTransfer, WorkflowMode.Qwen21PhysiqueFast,
        WorkflowMode.Qwen21StandardHumanCreator, WorkflowMode.Qwen21HumanCreatorFast,
        WorkflowMode.Qwen21Pruna8Step, WorkflowMode.Qwen21Pruna8StepFast,
        WorkflowMode.Qwen21VideoEdit
    )
    ModelFamily.WanVideo -> listOf(WorkflowMode.VideoPersonReplace)
    ModelFamily.LegacyQwen -> listOf(WorkflowMode.QwenEdit)
}

internal fun ModelFamily.workflowLabel(mode: WorkflowMode): String = if (this == ModelFamily.QwenImage21) when (mode) {
    WorkflowMode.Qwen21StandardCreate -> "Create — Standard"
    WorkflowMode.QwenEdit -> "Edit — Standard"
    WorkflowMode.Qwen21StandardPoseTransfer -> "Pose — Standard"
    WorkflowMode.Qwen21MultiReference -> "Multi-reference — Standard"
    WorkflowMode.Qwen21StandardCharacterSheet -> "Character Sheet — Standard"
    WorkflowMode.Qwen21SheetDesignerV13 -> "Sheet Designer — V1.3"
    WorkflowMode.Qwen21SheetDesignerV12 -> "Sheet Designer — V1.2"
    WorkflowMode.Qwen21PoseStudio -> "3D Pose Studio"
    WorkflowMode.Qwen21SheetDesignerV13Fast -> "Sheet Designer V1.3 — Pruna Experimental"
    WorkflowMode.Qwen21SheetDesignerV12Fast -> "Sheet Designer V1.2 — Pruna Experimental"
    WorkflowMode.Qwen21PoseStudioFast -> "3D Pose Studio — Pruna Experimental"
    WorkflowMode.Qwen21StandardExpressionTransfer -> "Expression — Standard"
    WorkflowMode.Qwen21StandardPhysiqueTransfer -> "Physique — Standard"
    WorkflowMode.Qwen21StandardHumanCreator -> "Human Creator — Standard"
    WorkflowMode.Qwen21Pruna8Step -> "Pruna 8-Step (Experimental)"
    WorkflowMode.Qwen21TurboCreate -> "Create — Turbo GGUF F16"
    WorkflowMode.Qwen21TurboEdit -> "Edit — Turbo GGUF F16"
    WorkflowMode.Qwen21TurboQ8Create -> "Create — Turbo GGUF Q8"
    WorkflowMode.Qwen21TurboQ8Edit -> "Edit — Turbo GGUF Q8"
    WorkflowMode.Qwen21TurboMultiReference -> "Multi-reference — Turbo F16"
    WorkflowMode.Qwen21TurboQ8MultiReference -> "Multi-reference — Turbo Q8"
    WorkflowMode.Qwen21CreateFast -> "Create — Pruna Fast"
    WorkflowMode.Qwen21EditFast -> "Edit — Pruna Fast"
    WorkflowMode.Qwen21PoseFast -> "Pose — Pruna Fast"
    WorkflowMode.Qwen21CharacterReplacementFast -> "Character Replacement — Pruna Fast"
    WorkflowMode.Qwen21MultiReferenceFast -> "Multi-reference — Pruna 8-step Fast"
    WorkflowMode.Qwen21CharacterSheetFast -> "Character Sheet — Pruna Fast"
    WorkflowMode.Qwen21ExpressionFast -> "Expression — Pruna Fast"
    WorkflowMode.Qwen21PhysiqueFast -> "Physique — Pruna Fast"
    WorkflowMode.Qwen21HumanCreatorFast -> "Human Creator — Pruna Fast"
    WorkflowMode.Qwen21Pruna8StepFast -> "Pruna 8-Step — Kitchen Fast"
    WorkflowMode.Qwen21VideoEdit -> "Video Edit (Experimental)"
    else -> mode.label
} else mode.label

internal fun ModelFamily.workflowDescription(mode: WorkflowMode): String = when (this) {
    ModelFamily.QwenImage21 -> when (mode) {
        WorkflowMode.Qwen21StandardCreate -> "Text to image · standard sampler, no Pruna · Qwen Image 2.1"
        WorkflowMode.QwenEdit -> "Image edit · standard sampler, no Pruna · Qwen Image 2.1"
        WorkflowMode.Qwen21StandardPoseTransfer -> "Pose transfer · standard sampler, no Pruna · Qwen Image 2.1"
        WorkflowMode.Qwen21MultiReference -> "Ordered references · standard sampler, no Pruna · Qwen Image 2.1"
        WorkflowMode.Qwen21StandardCharacterSheet -> "Character angles or poses · standard sampler, no Pruna · Qwen Image 2.1"
        WorkflowMode.Qwen21SheetDesignerV13 -> "Role-aware character sheet · up to three private reference photos · Qwen Image 2.1"
        WorkflowMode.Qwen21SheetDesignerV12 -> "Character sheet with legacy native reference encoding · up to three references"
        WorkflowMode.Qwen21PoseStudio -> "Move a 3D mannequin, then use its pose with a private character reference"
        WorkflowMode.Qwen21SheetDesignerV13Fast, WorkflowMode.Qwen21SheetDesignerV12Fast ->
            "Experimental · Pruna 8-step + Kitchen Attention · custom multi-image conditioning; output quality not validated"
        WorkflowMode.Qwen21PoseStudioFast ->
            "Experimental · Pruna 8-step + Kitchen Attention · stacked pose LoRA; output quality not validated"
        WorkflowMode.Qwen21StandardExpressionTransfer -> "Expression transfer · standard sampler, no Pruna · Qwen Image 2.1"
        WorkflowMode.Qwen21StandardPhysiqueTransfer -> "Physique transfer · standard sampler, no Pruna · Qwen Image 2.1"
        WorkflowMode.Qwen21StandardHumanCreator -> "Separate reference views · standard sampler, no Pruna · Qwen Image 2.1"
        WorkflowMode.Qwen21Pruna8Step -> "Experimental · Pruna adapter, 8 steps · Qwen Image 2.1"
        WorkflowMode.Qwen21TurboCreate, WorkflowMode.Qwen21TurboEdit ->
            "Turbo F16 GGUF + W4A8 encoder · 8 steps · 6 GB GPUs may offload to system RAM · Qwen Image 2.1"
        WorkflowMode.Qwen21TurboQ8Create, WorkflowMode.Qwen21TurboQ8Edit ->
            "Turbo Q8 GGUF + W4A8 encoder · 8 steps · lower transformer RAM use · Qwen Image 2.1"
        WorkflowMode.Qwen21TurboMultiReference ->
            "F16 Turbo GGUF · canvas plus up to 9 role-labeled references · fixed 8 steps · Qwen Image 2.1"
        WorkflowMode.Qwen21TurboQ8MultiReference ->
            "Q8 Turbo GGUF · canvas plus up to 9 role-labeled references · fixed 8 steps · Qwen Image 2.1"
        WorkflowMode.Qwen21MultiReferenceFast ->
            "Int8 ConvRot + Pruna 8-step + Kitchen Attention · canvas plus up to 9 role-labeled references"
        WorkflowMode.Qwen21VideoEdit -> "Experimental video frames · Pruna 8-step + Kitchen Attention · Qwen Image 2.1"
        WorkflowMode.Qwen21PoseFast -> "Actor replacement · Pruna 8-step + Kitchen Attention · Qwen Image 2.1"
        WorkflowMode.Qwen21CharacterReplacementFast -> "Replace the whole source person with the reference character · preserve source pose and scene · Qwen Image 2.1"
        WorkflowMode.Qwen21CreateFast, WorkflowMode.Qwen21EditFast,
        WorkflowMode.Qwen21MultiReferenceFast, WorkflowMode.Qwen21CharacterSheetFast,
        WorkflowMode.Qwen21ExpressionFast, WorkflowMode.Qwen21PhysiqueFast,
        WorkflowMode.Qwen21HumanCreatorFast, WorkflowMode.Qwen21Pruna8StepFast ->
            "Fast · Pruna 8-step + Kitchen Attention · fixed 8 steps · Qwen Image 2.1"
        else -> mode.description
    }
    ModelFamily.LegacyQwen -> "Earlier Qwen Image Edit 2509 workflow"
    ModelFamily.Flux2Klein9B -> mode.description
    ModelFamily.WanVideo -> mode.description
}

internal fun ModelFamily.matchesWorkflowQuery(mode: WorkflowMode, query: String): Boolean {
    val terms = query.trim().split(Regex("\\s+")).filter(String::isNotEmpty)
    if (terms.isEmpty()) return true
    val searchable = "${label} ${workflowLabel(mode)} ${workflowDescription(mode)}".lowercase()
    return terms.all { it.lowercase() in searchable }
}

internal fun recentWorkflowKeysAfterSelection(
    current: List<String>,
    family: ModelFamily,
    mode: WorkflowMode,
    limit: Int = 12
): List<String> {
    if (mode !in family.workspaceModes() || limit <= 0) return current.take(limit.coerceAtLeast(0))
    val key = "${family.name}:${mode.name}"
    return (listOf(key) + current.filterNot { it == key }).take(limit)
}

internal fun ModelFamily.workflowGraphAsset(mode: WorkflowMode): String? = when (this) {
    ModelFamily.Flux2Klein9B -> when (mode) {
        WorkflowMode.FluxEdit, WorkflowMode.PoseTransfer -> null
        else -> null
    }
    ModelFamily.LegacyQwen -> if (mode == WorkflowMode.QwenEdit) "qwen_edit_api.json" else null
    ModelFamily.QwenImage21 -> when (mode) {
        WorkflowMode.Qwen21CreateFast -> "qwen_21_create_fast_api.json"
        WorkflowMode.Qwen21EditFast, WorkflowMode.Qwen21MultiReferenceFast, WorkflowMode.Qwen21VideoEdit,
        WorkflowMode.Qwen21CharacterSheetFast, WorkflowMode.Qwen21HumanCreatorFast -> "qwen_21_edit_fast_api.json"
        WorkflowMode.Qwen21PoseFast, WorkflowMode.Qwen21CharacterReplacementFast,
        WorkflowMode.Qwen21ExpressionFast, WorkflowMode.Qwen21PhysiqueFast -> "qwen_21_pose_fast_api.json"
        WorkflowMode.Qwen21Pruna8StepFast -> "qwen_21_pruna_fast_api.json"
        WorkflowMode.Qwen21StandardCreate -> "qwen_21_create_api.json"
        WorkflowMode.QwenEdit, WorkflowMode.Qwen21MultiReference,
        WorkflowMode.Qwen21StandardCharacterSheet, WorkflowMode.Qwen21StandardHumanCreator -> "qwen_21_edit_api.json"
        WorkflowMode.Qwen21Pruna8Step -> "qwen_21_pruna_api.json"
        WorkflowMode.Qwen21TurboCreate, WorkflowMode.Qwen21TurboQ8Create -> "qwen_21_create_api.json"
        WorkflowMode.Qwen21TurboEdit, WorkflowMode.Qwen21TurboQ8Edit,
        WorkflowMode.Qwen21TurboMultiReference, WorkflowMode.Qwen21TurboQ8MultiReference -> "qwen_21_edit_api.json"
        else -> "qwen_21_pose_api.json"
    }
    ModelFamily.WanVideo -> null
}

internal fun migrateLegacyQwenEditPreferences(prefs: android.content.SharedPreferences) {
    if (prefs.getBoolean("legacy_qwen_edit_family_migrated_v1", false)) return
    val oldPrefix = "Qwen2511_QwenEdit"
    val newPrefix = workspaceStateKey(ModelFamily.LegacyQwen, WorkflowMode.QwenEdit)
    val suffixes = listOf(
        "prompt", "negative", "steps", "cfg", "megapixels", "denoise", "seed",
        "image_path", "secondary_image_path", "qwen_profile", "qwen21_cache"
    )
    val editor = prefs.edit()
    suffixes.forEach { suffix ->
        val oldKey = "${oldPrefix}_$suffix"
        val newKey = "${newPrefix}_$suffix"
        if (!prefs.contains(newKey) && prefs.contains(oldKey)) {
            when (val value = prefs.all[oldKey]) {
                is String -> editor.putString(newKey, value)
                is Int -> editor.putInt(newKey, value)
                is Float -> editor.putFloat(newKey, value)
                is Long -> editor.putLong(newKey, value)
                is Boolean -> editor.putBoolean(newKey, value)
            }
        }
    }
    if (prefs.getString("model_family", "") == "Qwen2511" &&
        prefs.getString("workflow_mode", "") == WorkflowMode.QwenEdit.name
    ) {
        editor.putString("model_family", ModelFamily.LegacyQwen.name)
    }
    editor.putBoolean("legacy_qwen_edit_family_migrated_v1", true)
    editor.apply()
}

internal fun migrateRemovedQwen2511Selection(prefs: android.content.SharedPreferences) {
    if (prefs.getBoolean("removed_qwen2511_migration_v1", false)) return
    val oldModeName = prefs.getString("workflow_mode", "").orEmpty()
    val replacement = when (oldModeName) {
        "Qwen2511" -> WorkflowMode.Qwen21StandardCreate
        "Qwen2511CharacterSheet" -> WorkflowMode.Qwen21StandardCharacterSheet
        "Qwen2511PoseTransfer" -> WorkflowMode.Qwen21StandardPoseTransfer
        "Qwen2511ExpressionTransfer" -> WorkflowMode.Qwen21StandardExpressionTransfer
        "Qwen2511PhysiqueTransfer" -> WorkflowMode.Qwen21StandardPhysiqueTransfer
        "Qwen2511HumanCreatorPack" -> WorkflowMode.Qwen21StandardHumanCreator
        else -> null
    }
    val oldFamily = prefs.getString("model_family", "").orEmpty()
    val editor = prefs.edit()
    if (replacement != null && (oldFamily == "Qwen2511" || oldFamily == ModelFamily.QwenImage21.name)) {
        val newPrefix = workspaceStateKey(ModelFamily.QwenImage21, replacement)
        val prefixes = listOf("${oldFamily}_$oldModeName", "${ModelFamily.QwenImage21.name}_$oldModeName").distinct()
        listOf("prompt", "negative", "image_path", "secondary_image_path", "seed").forEach { suffix ->
            val newKey = "${newPrefix}_$suffix"
            if (!prefs.contains(newKey)) {
                val oldKey = prefixes.map { "${it}_$suffix" }.firstOrNull(prefs::contains) ?: return@forEach
                when (val value = prefs.all[oldKey]) {
                    is String -> editor.putString(newKey, value)
                    is Int -> editor.putInt(newKey, value)
                    is Float -> editor.putFloat(newKey, value)
                    is Long -> editor.putLong(newKey, value)
                    is Boolean -> editor.putBoolean(newKey, value)
                }
            }
        }
        editor.putString("model_family", ModelFamily.QwenImage21.name)
            .putString("workflow_mode", replacement.name)
    } else if (oldFamily == "Qwen2511") {
        editor.putString("model_family", ModelFamily.QwenImage21.name)
            .putString("workflow_mode", WorkflowMode.Qwen21StandardCreate.name)
    }
    val validRecent = prefs.getString("recent_workflow_choices", "").orEmpty().split('|')
        .filter(String::isNotBlank)
        .filterNot { it.startsWith("Qwen2511:") }
        .take(12)
    editor.putString("recent_workflow_choices", validRecent.joinToString("|"))
        .putBoolean("removed_qwen2511_migration_v1", true)
        .apply()
}

internal fun migrateActiveWorkflowDraft(prefs: android.content.SharedPreferences) {
    if (prefs.getBoolean("active_workflow_draft_migrated_v1", false)) return
    val mode = runCatching { WorkflowMode.valueOf(prefs.getString("workflow_mode", WorkflowMode.FluxEdit.name).orEmpty()) }
        .getOrDefault(WorkflowMode.FluxEdit)
    val storedFamily = runCatching { ModelFamily.valueOf(prefs.getString("model_family", "").orEmpty()) }
        .getOrElse { mode.legacyModelFamily() }
    val (family, normalizedMode) = normalizeWorkflowSelection(storedFamily, mode)
    val scopedPrefix = workspaceStateKey(family, normalizedMode)
    val suffixes = listOf(
        "prompt", "negative", "steps", "cfg", "megapixels", "denoise", "seed", "image_path",
        "secondary_image_path", "qwen_profile", "qwen21_cache", "lora1_enabled", "lora1_name",
        "lora1_strength", "lora2_enabled", "lora2_name", "lora2_strength", "lightning_enabled",
        "lightning_strength", "extra1_enabled", "extra1_lora", "extra1_strength", "extra2_enabled",
        "extra2_lora", "extra2_strength"
    )
    val editor = prefs.edit()
    suffixes.forEach { suffix ->
        val oldKey = "${normalizedMode.name}_$suffix"
        val newKey = "${scopedPrefix}_$suffix"
        if (!prefs.contains(newKey) && prefs.contains(oldKey)) {
            when (val value = prefs.all[oldKey]) {
                is String -> editor.putString(newKey, value)
                is Int -> editor.putInt(newKey, value)
                is Float -> editor.putFloat(newKey, value)
                is Long -> editor.putLong(newKey, value)
                is Boolean -> editor.putBoolean(newKey, value)
            }
        }
    }
    if (!prefs.contains("${scopedPrefix}_image_path") && prefs.contains("selected_image_path")) {
        editor.putString("${scopedPrefix}_image_path", prefs.getString("selected_image_path", null))
    }
    if (!prefs.contains("${scopedPrefix}_secondary_image_path") && prefs.contains("pose_image_path")) {
        editor.putString("${scopedPrefix}_secondary_image_path", prefs.getString("pose_image_path", null))
    }
    editor.putString("model_family", family.name).putString("workflow_mode", normalizedMode.name)
        .putBoolean("active_workflow_draft_migrated_v1", true).apply()
}

private fun WorkflowMode.missingSecondaryImageMessage(): String = when (qwen21OriginalMode()) {
    WorkflowMode.Qwen21CharacterReplacementFast -> "Choose the replacement character image."
    WorkflowMode.Qwen21StandardPoseTransfer -> "Choose a pose reference image."
    WorkflowMode.Qwen21StandardExpressionTransfer -> "Choose an expression reference image."
    WorkflowMode.Qwen21StandardPhysiqueTransfer -> "Choose your shirtless physique reference image."
    WorkflowMode.Qwen21StandardHumanCreator -> "Choose the back-view reference image."
    else -> "Choose a target pose image."
}

private const val DEFAULT_COMFY_ADDRESS = BuildConfig.COMFY_ADDRESS
private const val DEFAULT_TAILSCALE_ADDRESS = BuildConfig.TAILSCALE_ADDRESS
private const val DEFAULT_COMFY_CONTROLLER_ADDRESS = BuildConfig.CONTROLLER_ADDRESS
private const val AUTO_DISCOVERY_INTERVAL_MS = 30_000L
private const val CONNECTION_POLL_INTERVAL_MS = 12_000L
private const val CONNECTION_GRACE_MS = 30_000L
internal fun shouldRetainConnectionDuringTransientFailure(previouslyConnected: Boolean, lastHealthyAt: Long, now: Long): Boolean =
    previouslyConnected && lastHealthyAt > 0L && now - lastHealthyAt in 0 until CONNECTION_GRACE_MS
private const val MAX_GENERATION_WAIT_MS = 2 * 60 * 60 * 1000L
private const val DEFAULT_LORA_NAME = "The_Body_Version_G_Flux.2.klein.9B.r16_AdamW8Bit_Weighted_woman_000005000.safetensors"
private const val DEFAULT_LORA_2_NAME = "The_Body_Version_A_Flux2.k.9B_r16_AdamW8Bit_Weighted_768_woman_000005000.safetensors"
internal const val QWEN21_PRUNA_8STEP_LORA = "p_qwen_image_2.1_8step_v0.1_comfyui.safetensors"
internal const val QWEN21_PRUNA_8STEP_SIGMAS = "1, 0.933333333, 0.857142857, 0.769230769, 0.666666667, 0.545454545, 0.4, 0.222222222, 0"
private const val QWEN21_BODY_SWAP_LORA = "bfs_body_swap_v1.0_qwen_2.1.safetensors"
internal const val QWEN21_TURBO_GGUF = "qwen-image-2.1-turbo-F16.gguf"
internal const val QWEN21_TURBO_Q8_GGUF = "qwen-image-2.1-turbo-Q8_0.gguf"
private const val QWEN21_TURBO_TEXT_ENCODER = "qwen3vl_8b_w4a8.safetensors"

internal fun applyQwen21FastAcceleration(graph: JSONObject, alreadyPruna: Boolean): JSONObject {
    val cacheEntry = graph.keys().asSequence().mapNotNull { id ->
        graph.optJSONObject(id)?.takeIf { it.optString("class_type") == "QwenImage21Cache" }?.let { id to it }
    }.singleOrNull() ?: error("Fast Qwen 2.1 graph needs exactly one QwenImage21Cache node.")
    val (cacheId, cacheNode) = cacheEntry
    val cacheInputs = cacheNode.getJSONObject("inputs")
    val oldModel = cacheInputs.getJSONArray("model")
    var modelNode = oldModel.getString(0)
    if (!alreadyPruna) {
        graph.put("42", JSONObject().put("class_type", "LoraLoaderModelOnly").put("inputs", JSONObject()
            .put("model", JSONArray().put(modelNode).put(0))
            .put("lora_name", QWEN21_PRUNA_8STEP_LORA)
            .put("strength_model", 1.0)))
        modelNode = "42"
        val samplerEntry = graph.keys().asSequence().mapNotNull { id ->
            graph.optJSONObject(id)?.takeIf { it.optString("class_type") == "KSampler" }?.let { id to it }
        }.singleOrNull() ?: error("Fast Qwen 2.1 graph needs exactly one KSampler node.")
        val (samplerId, samplerNode) = samplerEntry
        val samplerInputs = samplerNode.getJSONObject("inputs")
        graph.put("44", JSONObject().put("class_type", "KSamplerSelect").put("inputs", JSONObject().put("sampler_name", "euler")))
        graph.put("45", JSONObject().put("class_type", "ManualSigmas").put("inputs", JSONObject().put("sigmas", QWEN21_PRUNA_8STEP_SIGMAS)))
        graph.put(samplerId, JSONObject().put("class_type", "SamplerCustom").put("inputs", JSONObject()
            .put("model", JSONArray().put(cacheId).put(0))
            .put("add_noise", true)
            .put("noise_seed", samplerInputs.optLong("seed", 1L))
            .put("cfg", 1.0)
            .put("positive", samplerInputs.getJSONArray("positive"))
            .put("negative", samplerInputs.getJSONArray("negative"))
            .put("sampler", JSONArray().put("44").put(0))
            .put("sigmas", JSONArray().put("45").put(0))
            .put("latent_image", samplerInputs.getJSONArray("latent_image"))))
    }
    graph.put("43", JSONObject().put("class_type", "ModelAttentionBackend").put("inputs", JSONObject()
        .put("model", JSONArray().put(modelNode).put(0))
        .put("attention", "comfy kitchen attention")))
    cacheInputs.put("model", JSONArray().put("43").put(0))
    return graph
}

internal fun applyQwen21TurboGguf(
    graph: JSONObject,
    modelName: String = QWEN21_TURBO_GGUF,
    firstEnabled: Boolean = false,
    firstName: String = "",
    firstStrength: Float = 0f,
    secondEnabled: Boolean = false,
    secondName: String = "",
    secondStrength: Float = 0f
): JSONObject {
    require(modelName == QWEN21_TURBO_GGUF || modelName == QWEN21_TURBO_Q8_GGUF) {
        "Unsupported Qwen 2.1 Turbo GGUF model: $modelName"
    }
    val cacheEntry = graph.keys().asSequence().mapNotNull { id ->
        graph.optJSONObject(id)?.takeIf { it.optString("class_type") == "QwenImage21Cache" }?.let { id to it }
    }.singleOrNull() ?: error("Qwen 2.1 Turbo graph needs exactly one native cache node.")
    val (cacheId, cacheNode) = cacheEntry
    val cacheInputs = cacheNode.getJSONObject("inputs")
    val loaderEntry = graph.keys().asSequence().mapNotNull { id ->
        graph.optJSONObject(id)?.takeIf { it.optString("class_type") == "UNETLoader" }?.let { id to it }
    }.singleOrNull() ?: error("Qwen 2.1 Turbo graph needs exactly one base model loader.")
    val loaderId = loaderEntry.first
    val sampler = graph.keys().asSequence().mapNotNull { id ->
        graph.optJSONObject(id)?.takeIf { it.optString("class_type") == "KSampler" }?.getJSONObject("inputs")
    }.singleOrNull() ?: error("Qwen 2.1 Turbo graph needs exactly one KSampler node.")
    require(!graph.has("40") && !graph.has("41") && !graph.has("43")) {
        "Qwen 2.1 Turbo graph contains a reserved LoRA or attention node ID."
    }
    graph.put(loaderId, JSONObject().put("class_type", "UnetLoaderGGUFAdvanced").put("inputs", JSONObject()
        .put("unet_name", modelName)
        .put("dequant_dtype", "default")
        .put("patch_dtype", "default")
        .put("patch_on_device", false)))
    val clipNode = graph.keys().asSequence().mapNotNull { id ->
        graph.optJSONObject(id)?.takeIf { it.optString("class_type") == "CLIPLoader" }
    }.singleOrNull() ?: error("Qwen Turbo graph must contain exactly one text encoder loader.")
    clipNode.getJSONObject("inputs").put("clip_name", QWEN21_TURBO_TEXT_ENCODER)
    cacheInputs.put("device", "auto").put("dtype", "default")
    var modelNode = loaderId
    listOf(
        Triple(firstEnabled, firstName, firstStrength),
        Triple(secondEnabled, secondName, secondStrength)
    ).forEachIndexed { index, (enabled, name, strength) ->
        if (enabled) {
            require(name.isNotBlank()) { "Choose a Qwen Image 2.1 LoRA for slot ${index + 1}." }
            val id = (40 + index).toString()
            graph.put(id, JSONObject().put("class_type", "LoraLoaderModelOnly").put("inputs", JSONObject()
                .put("model", JSONArray().put(modelNode).put(0))
                .put("lora_name", name)
                .put("strength_model", strength.coerceIn(0f, 1f).toDouble())))
            modelNode = id
        }
    }
    graph.put("43", JSONObject().put("class_type", "ModelAttentionBackend").put("inputs", JSONObject()
        .put("model", JSONArray().put(modelNode).put(0))
        .put("attention", "comfy kitchen attention")))
    cacheInputs.put("model", JSONArray().put("43").put(0))
    sampler.put("steps", 8).put("cfg", 1.0).put("sampler_name", "euler").put("scheduler", "simple")
    return graph
}

internal fun validateQwen21TurboGraph(graph: JSONObject, expectedModelName: String = QWEN21_TURBO_GGUF) {
    val nodes = graph.keys().asSequence().mapNotNull { id -> graph.optJSONObject(id) }.toList()
    val loaders = nodes.filter { it.optString("class_type") == "UnetLoaderGGUFAdvanced" }
    require(expectedModelName == QWEN21_TURBO_GGUF || expectedModelName == QWEN21_TURBO_Q8_GGUF) {
        "Unsupported Qwen 2.1 Turbo GGUF model: $expectedModelName"
    }
    require(loaders.size == 1 && loaders.single().optJSONObject("inputs")?.optString("unet_name") == expectedModelName) {
        "Invalid Turbo graph: expected $expectedModelName."
    }
    require(nodes.single { it.optString("class_type") == "CLIPLoader" }.optJSONObject("inputs")
        ?.optString("clip_name") == QWEN21_TURBO_TEXT_ENCODER) {
        "Invalid Turbo graph: expected the installed Qwen3-VL W4A8 text encoder."
    }
    require(nodes.none { it.optString("class_type") == "ManualSigmas" || it.optString("class_type") == "SamplerCustom" }) {
        "Turbo GGUF already contains its distilled 8-step weights; do not add Pruna sigmas or a custom sampler."
    }
    val loaderId = graph.keys().asSequence().first { graph.optJSONObject(it)?.optString("class_type") == "UnetLoaderGGUFAdvanced" }
    val loraNodes = graph.keys().asSequence().mapNotNull { id ->
        graph.optJSONObject(id)?.takeIf { it.optString("class_type") == "LoraLoaderModelOnly" }?.let { id to it }
    }.toList()
    require(loraNodes.size <= 2 && loraNodes.all { (id, _) -> id == "40" || id == "41" }) {
        "Turbo supports up to two optional Qwen 2.1 LoRAs."
    }
    var previousNode = loaderId
    listOf("40", "41").forEach { id ->
        val lora = graph.optJSONObject(id) ?: return@forEach
        val inputs = lora.getJSONObject("inputs")
        val modelLink = inputs.getJSONArray("model")
        require(modelLink.getString(0) == previousNode && modelLink.getInt(1) == 0) {
            "Turbo LoRA chain is disconnected or out of order."
        }
        previousNode = id
    }
    val attention = graph.optJSONObject("43") ?: error("Turbo graph is missing its attention backend.")
    require(attention.getJSONObject("inputs").getJSONArray("model").getString(0) == previousNode) {
        "Turbo attention backend must follow the optional LoRA chain."
    }
    val cache = nodes.single { it.optString("class_type") == "QwenImage21Cache" }.getJSONObject("inputs")
    require(cache.getJSONArray("model").getString(0) == "43") {
        "Turbo cache must follow the attention backend."
    }
    val sampler = nodes.single { it.optString("class_type") == "KSampler" }.getJSONObject("inputs")
    require(sampler.optInt("steps") == 8 && sampler.optDouble("cfg") == 1.0 &&
        sampler.optString("sampler_name") == "euler" && sampler.optString("scheduler") == "simple") {
        "Turbo GGUF requires 8 steps, CFG 1, Euler, and simple scheduler."
    }
}

internal fun applyQwen21OptionalLoras(
    graph: JSONObject,
    firstEnabled: Boolean,
    firstName: String,
    firstStrength: Float,
    secondEnabled: Boolean,
    secondName: String,
    secondStrength: Float
): JSONObject {
    val cache = graph.keys().asSequence().mapNotNull { id ->
        graph.optJSONObject(id)?.takeIf { it.optString("class_type") == "QwenImage21Cache" }
    }.singleOrNull() ?: error("Qwen 2.1 graph needs exactly one native cache node.")
    val inputs = cache.getJSONObject("inputs")
    var previous = inputs.getJSONArray("model").getString(0)
    graph.remove("40")
    graph.remove("41")
    listOf(
        Triple(firstEnabled, firstName, firstStrength),
        Triple(secondEnabled, secondName, secondStrength)
    ).forEachIndexed { index, (enabled, name, strength) ->
        if (enabled) {
            require(name.isNotBlank()) { "Choose a Qwen Image 2.1 LoRA for slot ${index + 1}." }
            val id = (40 + index).toString()
            graph.put(id, JSONObject().put("class_type", "LoraLoaderModelOnly").put("inputs", JSONObject()
                .put("model", JSONArray().put(previous).put(0))
                .put("lora_name", name)
                .put("strength_model", strength.coerceIn(0f, 1f).toDouble())))
            previous = id
        }
    }
    inputs.put("model", JSONArray().put(previous).put(0))
    return graph
}

internal fun validateQwen21OptionalLoraSelection(graph: JSONObject, firstEnabled: Boolean, secondEnabled: Boolean) {
    listOf("40" to firstEnabled, "41" to secondEnabled).forEach { (id, enabled) ->
        val node = graph.optJSONObject(id)
        require(if (enabled) node?.optString("class_type") == "LoraLoaderModelOnly" else node == null) {
            "Optional LoRA slot ${if (id == "40") 1 else 2} does not match its submitted setting."
        }
    }
}

internal enum class QwenPerformanceProfile(val label: String) {
    Fast("Fast"),
    Balanced("Balanced"),
    Custom("Custom")
}

internal fun QwenPerformanceProfile.displayLabel(family: ModelFamily): String =
    if (family == ModelFamily.QwenImage21) when (this) {
        QwenPerformanceProfile.Fast -> "8 steps"
        QwenPerformanceProfile.Balanced -> "12 steps"
        QwenPerformanceProfile.Custom -> "Custom"
    } else label

internal fun QwenPerformanceProfile.displayLabel(family: ModelFamily, mode: WorkflowMode): String =
    if (family == ModelFamily.QwenImage21 && this == QwenPerformanceProfile.Fast &&
        (mode.isQwenSheetDesigner() || mode.isQwen21PoseStudio())) "Pruna 8-step" else displayLabel(family)

internal fun ModelFamily.executionSummary(
    mode: WorkflowMode,
    profile: QwenPerformanceProfile,
    selectedSteps: Int
): String = when {
    this == ModelFamily.QwenImage21 && (mode.isQwenSheetDesigner() || mode.isQwen21PoseStudio()) &&
        (profile == QwenPerformanceProfile.Fast || mode.isQwen21Fast()) ->
        if (mode.isQwen21PoseStudio())
            "Experimental · Int8 ConvRot + pose LoRA + Pruna 8-step + Kitchen Attention · fixed 8 steps · output quality not validated"
        else
            "Experimental · Int8 ConvRot + Pruna 8-step + Kitchen Attention · fixed 8 steps · custom multi-image quality not validated"
    this == ModelFamily.QwenImage21 && mode == WorkflowMode.Qwen21CharacterReplacementFast ->
        "BFS body-swap LoRA · Pruna 8-step + Kitchen Attention · fixed 8 steps"
    this == ModelFamily.QwenImage21 && mode.isQwen21Turbo() ->
            "Turbo ${if (mode.isQwen21TurboQ8()) "Q8_0" else "F16"} GGUF · fixed 8 steps · Euler · CFG 1 · Kitchen Attention · optional Qwen 2.1 LoRAs"
    this == ModelFamily.QwenImage21 && mode.isQwen21Fast() -> "Pruna 8-step + Kitchen Attention · fixed 8 steps"
    this == ModelFamily.QwenImage21 && mode == WorkflowMode.Qwen21VideoEdit -> "Pruna 8-step + Kitchen Attention · 8 steps per frame"
    this == ModelFamily.QwenImage21 && mode == WorkflowMode.Qwen21Pruna8Step -> "Pruna adapter · fixed 8 steps"
    this == ModelFamily.QwenImage21 -> {
        val stepLabel = if (profile == QwenPerformanceProfile.Custom) {
            "Custom · ${profile.effectiveSteps(this, selectedSteps)} steps"
        } else profile.displayLabel(this)
        "$stepLabel · standard sampler, no Pruna"
    }
    else -> "${selectedSteps.coerceIn(1, 40)} steps"
}

internal enum class Qwen21CacheMode(val label: String, val device: String, val dtype: String) {
    AutoInt8("Auto / Int8", "auto", "int8"),
    AutoInt4("Auto / Int4", "auto", "int4"),
    CpuInt8("CPU / Int8", "cpu", "int8"),
    Off("Off", "off", "default")
}

internal fun ModelFamily.defaultQwenProfile(): QwenPerformanceProfile =
    QwenPerformanceProfile.Custom

internal fun ModelFamily.defaultStepsFor(mode: WorkflowMode): Int =
    if (this == ModelFamily.QwenImage21 && mode != WorkflowMode.Qwen21Pruna8Step &&
        mode != WorkflowMode.Qwen21VideoEdit && !mode.isQwen21Fast() && !mode.isQwen21Turbo()) 25 else mode.defaultSteps

private fun ModelFamily.defaultCfgFor(mode: WorkflowMode): Float =
    if (this == ModelFamily.QwenImage21) 1f else mode.defaultCfg

internal fun QwenPerformanceProfile.effectiveSteps(family: ModelFamily, selected: Int): Int = when (this) {
    QwenPerformanceProfile.Fast -> 8
    QwenPerformanceProfile.Balanced -> 12
    QwenPerformanceProfile.Custom -> selected.coerceIn(1, 40)
}

private fun QwenPerformanceProfile.effectiveCfg(selected: Float): Float =
    if (this == QwenPerformanceProfile.Custom) selected.coerceIn(1f, 12f) else 1f

private data class GenerateResult(
    val id: Long,
    val title: String,
    val createdLabel: String,
    val bytes: ByteArray,
    val bitmap: Bitmap,
    val originalBitmap: Bitmap,
    val packId: String? = null,
    val packName: String? = null,
    val panelName: String? = null,
    val mediaType: GenerationMediaType = GenerationMediaType.Image,
    val videoPath: String? = null,
    val originalVideoPath: String? = null,
    val videoTrimStartMs: Long = 0L,
    val durationMs: Long = 0L,
    val engine: VideoEngine? = null,
    val modelFamily: ModelFamily? = null,
    val comfyExecutionMs: Long? = null,
    val totalElapsedMs: Long? = null,
    val historyResultPath: String? = null,
    val historyOriginalPath: String? = null,
    val secureToken: String? = null,
    val promptText: String? = null,
    val workflowLabel: String? = null,
    val modelDetails: String? = null,
    val comfyPromptId: String? = null,
    val generationSnapshot: String? = null
)

internal data class ComfyStatusTimestamp(val event: String, val timestampMs: Long)

internal fun comfyExecutionDurationMs(messages: List<ComfyStatusTimestamp>): Long? {
    val started = messages.firstOrNull { it.event == "execution_start" }?.timestampMs ?: return null
    val completed = messages.firstOrNull {
        it.event == "execution_success" && it.timestampMs >= started
    }?.timestampMs ?: return null
    return (completed - started).takeIf { it >= 0L }
}

internal fun formatGenerationDuration(durationMs: Long): String {
    val totalSeconds = (durationMs.coerceAtLeast(0L) + 500L) / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return when {
        hours > 0L -> "%d:%02d:%02d".format(hours, minutes, seconds)
        minutes > 0L -> "%d:%02d".format(minutes, seconds)
        else -> "%d sec".format(seconds)
    }
}

private data class ComfyOutput(val info: JSONObject, val executionMs: Long?)

private fun historyExecutionDuration(status: JSONObject?): Long? {
    val messages = status?.optJSONArray("messages") ?: return null
    val events = buildList {
        for (index in 0 until messages.length()) {
            val entry = messages.optJSONArray(index) ?: continue
            val event = entry.optString(0)
            val data = entry.optJSONObject(1) ?: continue
            val timestamp = data.optLong("timestamp", -1L)
            if (event.isNotBlank() && timestamp >= 0L) add(ComfyStatusTimestamp(event, timestamp))
        }
    }
    return comfyExecutionDurationMs(events)
}

private fun generationTimingLabel(result: GenerateResult): String? {
    val comfy = result.comfyExecutionMs?.let { "ComfyUI ${formatGenerationDuration(it)}" }
    val total = result.totalElapsedMs?.let { "Total ${formatGenerationDuration(it)}" }
    return listOfNotNull(comfy, total).joinToString(" · ").ifBlank { null }
}

internal fun loraMetadataForResult(
    family: ModelFamily,
    mode: WorkflowMode,
    standardLoras: List<String>,
    qwenLoras: List<String>
): List<String> = buildList {
    if (family != ModelFamily.QwenImage21 && mode.loraCapability == LoraCapability.StandardTwo) {
        addAll(standardLoras.filter(String::isNotBlank))
    }
    if (family.usesQwenOptionalLoras(mode)) addAll(qwenLoras.filter(String::isNotBlank))
}

internal fun sanitizeSavedModelDetails(family: ModelFamily?, details: String?): String? {
    if (details.isNullOrBlank() || family != ModelFamily.Flux2Klein9B) return details
    val lines = details.lines().toMutableList()
    val loraLineIndex = lines.indexOfFirst { it.startsWith("LoRAs:") }
    if (loraLineIndex < 0) return details
    val entries = lines[loraLineIndex].removePrefix("LoRAs:").split(',').map(String::trim)
    val remaining = entries.filterNot { entry ->
        entry.contains("qwen", ignoreCase = true) &&
            (entry.contains("2.1", ignoreCase = true) || entry.contains("image", ignoreCase = true))
    }
    if (remaining.isEmpty()) lines.removeAt(loraLineIndex)
    else lines[loraLineIndex] = "LoRAs: ${remaining.joinToString(", ")}"
    return lines.joinToString("\n").trimEnd().takeIf(String::isNotBlank)
}

internal fun shouldRetainAcceptedGeneration(promptSubmitted: Boolean, explicitlyAborted: Boolean, failure: Throwable): Boolean =
    promptSubmitted && !explicitlyAborted && failure !is ComfyExecutionFailedException

internal fun shouldRetryGenerationRecovery(hasActivePrompt: Boolean, abortRequested: Boolean, failure: Throwable): Boolean =
    hasActivePrompt && !abortRequested && failure is IOException && failure !is ComfyExecutionFailedException

internal data class GenerationRequest(
    val modelFamily: ModelFamily,
    val workflowMode: WorkflowMode,
    val imagePath: String,
    val poseImagePath: String?,
    val prompt: String,
    val negative: String,
    val steps: Int,
    val cfg: Float,
    val megapixels: Float,
    val denoise: Float,
    val seed: String,
    val lora1Enabled: Boolean,
    val selectedLora1: String,
    val lora1Strength: Float,
    val lora2Enabled: Boolean,
    val selectedLora2: String,
    val lora2Strength: Float,
    val qwenPerformanceProfile: QwenPerformanceProfile = QwenPerformanceProfile.Custom,
    val qwen21CacheMode: Qwen21CacheMode = Qwen21CacheMode.AutoInt8,
    val qwenOptionalExtra1Enabled: Boolean = false,
    val qwenOptionalSelectedExtra1: String = DEFAULT_LORA_NAME,
    val qwenOptionalExtra1Strength: Float = 0f,
    val qwenOptionalExtra2Enabled: Boolean = false,
    val qwenOptionalSelectedExtra2: String = DEFAULT_LORA_2_NAME,
    val qwenOptionalExtra2Strength: Float = 0f,
    val characterSheetMode: CharacterSheetMode = CharacterSheetMode.Angles,
    val characterSheetPanels: List<String> = ANGLE_PANELS,
    val characterSheetRenderStrategy: CharacterSheetRenderStrategy = CharacterSheetRenderStrategy.Fast,
    val characterSheetPanelSize: CharacterSheetPanelSize = CharacterSheetPanelSize.Balanced,
    val poseUseFullReferencePhoto: Boolean = false,
    val qwen21PoseSkeletonEnabled: Boolean = true,
    val expressionCopyHeadDirection: Boolean = false,
    val physiqueTransferScope: PhysiqueTransferScope = PhysiqueTransferScope.UpperTorso,
    val physiquePromptOverride: String = "",
    val humanCreatorName: String = "",
    val qwen21ReferencePaths: List<String> = emptyList(),
    val qwen21ReferenceRoles: List<String> = emptyList(),
    val sheetDesignerReferencePaths: List<String> = emptyList(),
    val sheetDesignerReferenceRoles: List<String> = emptyList(),
    val sheetDesignerState: String = "",
    val poseStudioState: String = "",
    val qwen21Transparent: Boolean = false,
    val qwen21Aspect: Qwen21Aspect = Qwen21Aspect.Square,
    val videoPath: String? = null,
    val videoEngine: VideoEngine = VideoEngine.Fast,
    val videoTrimStartMs: Long = 0L,
    val videoPreserveAudio: Boolean = true,
    val videoPortrait: Boolean = false,
    val qwen21VideoPoseGuide: Boolean = false,
    val maskStrokes: String = ""
)

internal fun encodeQueuedRequest(request: GenerationRequest): JSONObject = JSONObject().apply {
    request.javaClass.declaredFields
        .filterNot { java.lang.reflect.Modifier.isStatic(it.modifiers) || it.isSynthetic }
        .forEach { field ->
            field.isAccessible = true
            val value = field.get(request)
            when (value) {
                is Enum<*> -> put(field.name, value.name)
                is List<*> -> put(field.name, JSONArray(value))
                null -> put(field.name, JSONObject.NULL)
                else -> put(field.name, value)
            }
        }
}

private inline fun <reified T : Enum<T>> JSONObject.enumValue(key: String, default: T): T =
    runCatching { enumValueOf<T>(optString(key, default.name)) }.getOrDefault(default)

private fun JSONObject.nullableString(key: String): String? =
    if (!has(key) || isNull(key)) null else optString(key).takeIf(String::isNotBlank)

private fun JSONObject.stringList(key: String): List<String> {
    val array = optJSONArray(key) ?: return emptyList()
    return List(array.length()) { array.optString(it) }
}

internal fun decodeQueuedRequest(json: JSONObject): GenerationRequest = GenerationRequest(
    modelFamily = json.enumValue("modelFamily", ModelFamily.Flux2Klein9B),
    workflowMode = json.enumValue("workflowMode", WorkflowMode.FluxEdit),
    imagePath = json.optString("imagePath", ""),
    poseImagePath = json.nullableString("poseImagePath"),
    prompt = json.optString("prompt", ""),
    negative = json.optString("negative", ""),
    steps = json.optInt("steps", 8),
    cfg = json.optDouble("cfg", 1.0).toFloat(),
    megapixels = json.optDouble("megapixels", 1.0).toFloat(),
    denoise = json.optDouble("denoise", 1.0).toFloat(),
    seed = json.optString("seed", ""),
    lora1Enabled = json.optBoolean("lora1Enabled", false),
    selectedLora1 = json.optString("selectedLora1", DEFAULT_LORA_NAME),
    lora1Strength = json.optDouble("lora1Strength", 0.0).toFloat(),
    lora2Enabled = json.optBoolean("lora2Enabled", false),
    selectedLora2 = json.optString("selectedLora2", DEFAULT_LORA_2_NAME),
    lora2Strength = json.optDouble("lora2Strength", 0.0).toFloat(),
    qwenPerformanceProfile = json.enumValue("qwenPerformanceProfile", QwenPerformanceProfile.Custom),
    qwen21CacheMode = json.enumValue("qwen21CacheMode", Qwen21CacheMode.AutoInt8),
    qwenOptionalExtra1Enabled = json.optBoolean("qwenOptionalExtra1Enabled", false),
    qwenOptionalSelectedExtra1 = json.optString("qwenOptionalSelectedExtra1", DEFAULT_LORA_NAME),
    qwenOptionalExtra1Strength = json.optDouble("qwenOptionalExtra1Strength", 0.0).toFloat(),
    qwenOptionalExtra2Enabled = json.optBoolean("qwenOptionalExtra2Enabled", false),
    qwenOptionalSelectedExtra2 = json.optString("qwenOptionalSelectedExtra2", DEFAULT_LORA_2_NAME),
    qwenOptionalExtra2Strength = json.optDouble("qwenOptionalExtra2Strength", 0.0).toFloat(),
    characterSheetMode = json.enumValue("characterSheetMode", CharacterSheetMode.Angles),
    characterSheetPanels = json.stringList("characterSheetPanels").ifEmpty { ANGLE_PANELS },
    characterSheetRenderStrategy = json.enumValue("characterSheetRenderStrategy", CharacterSheetRenderStrategy.Fast),
    characterSheetPanelSize = json.enumValue("characterSheetPanelSize", CharacterSheetPanelSize.Balanced),
    poseUseFullReferencePhoto = json.optBoolean("poseUseFullReferencePhoto", false),
    qwen21PoseSkeletonEnabled = json.optBoolean("qwen21PoseSkeletonEnabled", true),
    expressionCopyHeadDirection = json.optBoolean("expressionCopyHeadDirection", false),
    physiqueTransferScope = json.enumValue("physiqueTransferScope", PhysiqueTransferScope.UpperTorso),
    physiquePromptOverride = json.optString("physiquePromptOverride", ""),
    humanCreatorName = json.optString("humanCreatorName", ""),
    qwen21ReferencePaths = json.stringList("qwen21ReferencePaths"),
    qwen21ReferenceRoles = json.stringList("qwen21ReferenceRoles"),
    sheetDesignerReferencePaths = json.stringList("sheetDesignerReferencePaths"),
    sheetDesignerReferenceRoles = json.stringList("sheetDesignerReferenceRoles"),
    sheetDesignerState = json.optString("sheetDesignerState", ""),
    poseStudioState = json.optString("poseStudioState", ""),
    qwen21Transparent = json.optBoolean("qwen21Transparent", false),
    qwen21Aspect = json.enumValue("qwen21Aspect", Qwen21Aspect.Square),
    videoPath = json.nullableString("videoPath"),
    videoEngine = json.enumValue("videoEngine", VideoEngine.Fast),
    videoTrimStartMs = json.optLong("videoTrimStartMs", 0L),
    videoPreserveAudio = json.optBoolean("videoPreserveAudio", true),
    videoPortrait = json.optBoolean("videoPortrait", false),
    qwen21VideoPoseGuide = json.optBoolean("qwen21VideoPoseGuide", false),
    maskStrokes = json.optString("maskStrokes", "")
)

private fun queueDetail(request: GenerationRequest): String =
    "${request.modelFamily.label} - ${request.modelFamily.workflowLabel(request.workflowMode)}  " +
        "${request.modelFamily.executionSummary(request.workflowMode, request.qwenPerformanceProfile, request.steps)}  " +
        "CFG ${"%.1f".format(request.qwenPerformanceProfile.effectiveCfg(request.cfg))}"

private fun persistQueueSnapshot(context: Context, items: List<QueuedGeneration>) {
    val root = JSONObject().put("version", 1).put("items", JSONArray().apply {
        items.forEach { item -> put(JSONObject().put("id", item.id).put("request", encodeQueuedRequest(item.request))) }
    })
    val target = File(context.filesDir, "queued-generations.json")
    val temporary = File(context.filesDir, "queued-generations.json.tmp")
    try {
        temporary.writeText(root.toString())
        java.nio.file.Files.move(
            temporary.toPath(),
            target.toPath(),
            java.nio.file.StandardCopyOption.REPLACE_EXISTING,
            java.nio.file.StandardCopyOption.ATOMIC_MOVE
        )
    } catch (failure: Exception) {
        temporary.delete()
        throw IOException("Could not safely save the waiting queue.", failure)
    }
}

private fun restoreQueueSnapshot(context: Context): List<QueuedGeneration> = runCatching {
    val root = JSONObject(File(context.filesDir, "queued-generations.json").readText())
    require(root.optInt("version") == 1)
    val items = root.getJSONArray("items")
    List(items.length()) { index ->
        val entry = items.getJSONObject(index)
        val request = decodeQueuedRequest(entry.getJSONObject("request"))
        QueuedGeneration(
            id = entry.getLong("id"),
            request = request,
            thumbnail = request.imagePath.takeIf(String::isNotBlank)?.let { decodePreview(File(it)) },
            secondaryThumbnail = request.poseImagePath?.let { decodePreview(File(it)) },
            promptPreview = request.prompt.ifBlank { "(No prompt)" },
            detail = queueDetail(request)
        )
    }
}.getOrDefault(emptyList())

private fun GenerationRequest.resultModelDetails(): String {
    val standardLoras = buildList {
        if (lora1Enabled) add("$selectedLora1 (${"%.2f".format(lora1Strength)})")
        if (lora2Enabled) add("$selectedLora2 (${"%.2f".format(lora2Strength)})")
    }
    val qwenLoras = buildList {
        if (qwenOptionalExtra1Enabled) add("$qwenOptionalSelectedExtra1 (${"%.2f".format(qwenOptionalExtra1Strength)})")
        if (qwenOptionalExtra2Enabled) add("$qwenOptionalSelectedExtra2 (${"%.2f".format(qwenOptionalExtra2Strength)})")
    }
    val enabledLoras = loraMetadataForResult(
        modelFamily,
        workflowMode,
        standardLoras,
        qwenLoras
    )
    val effectiveSteps = qwenPerformanceProfile.effectiveSteps(modelFamily, steps)
    return buildString {
        if (workflowMode.isQwen21Turbo()) {
            append("Qwen Image 2.1 Turbo GGUF · ")
            append(if (workflowMode.isQwen21TurboQ8()) "Q8_0" else "F16")
            append(" · 8 steps")
            append(" · Euler · CFG 1.0 · Kitchen Attention")
        } else {
            append(modelFamily.label)
            append("\n")
            append(modelFamily.executionSummary(workflowMode, qwenPerformanceProfile, steps))
            append(" · ").append(effectiveSteps).append(" steps · CFG ")
                .append("%.1f".format(qwenPerformanceProfile.effectiveCfg(cfg)))
            append(" · ").append(if (modelFamily == ModelFamily.QwenImage21) "Euler" else "workflow sampler")
            if (modelFamily == ModelFamily.QwenImage21 && workflowMode.isQwen21Fast()) append(" · Kitchen Attention")
        }
        if (enabledLoras.isNotEmpty()) append("\nLoRAs: ").append(enabledLoras.joinToString())
    }
}

private data class QueuedGeneration(
    val id: Long,
    val request: GenerationRequest,
    val thumbnail: Bitmap?,
    val secondaryThumbnail: Bitmap?,
    val promptPreview: String,
    val detail: String
)

internal fun encodeGenerationSnapshot(request: GenerationRequest): String = encodeQueuedRequest(request).toString()

private fun clearActiveGeneration(prefs: android.content.SharedPreferences) {
    prefs.edit()
        .remove("active_prompt_id")
        .remove("active_image_path")
        .remove("active_pose_image_path")
        .remove("active_video_path")
        .remove("active_media_type")
        .remove("active_video_trim_start_ms")
        .remove("active_workflow_mode")
        .remove("active_model_family")
        .remove("active_prompt_text")
        .remove("active_workflow_label")
        .remove("active_model_details")
        .remove("active_result_title")
        .remove("active_generation_snapshot")
        .remove("active_status")
        .remove("active_progress")
        .remove("active_secure_request_id")
        .remove("active_secure_key")
        .remove("active_generation_started_at_ms")
        .commit()
}

private fun GenerationRequest.historyTitle(position: Int): String {
    if (workflowMode.isQwen21Turbo()) {
        val quant = if (workflowMode.isQwen21TurboQ8()) "Q8_0" else "F16"
        return "${modelFamily.workflowLabel(workflowMode)} $position · $quant Turbo GGUF · 8 steps"
    }
    val title = if (workflowMode.isQwen21Fast()) {
        "${modelFamily.workflowLabel(workflowMode)} $position · Pruna 8-step"
    } else when (workflowMode.qwen21OriginalMode()) {
        WorkflowMode.Qwen21StandardCharacterSheet -> "Character Sheet - ${characterSheetMode.label} $position"
        WorkflowMode.Qwen21StandardPoseTransfer -> "Qwen Pose Transfer $position"
        WorkflowMode.Qwen21StandardExpressionTransfer -> "Qwen Expression Transfer $position"
        WorkflowMode.Qwen21StandardPhysiqueTransfer -> "Qwen Physique Transfer $position"
        WorkflowMode.Qwen21StandardHumanCreator -> "Human Creator Pack $position"
        WorkflowMode.Qwen21MultiReference -> "Qwen 2.1 Multi-reference $position"
        WorkflowMode.Qwen21Pruna8Step -> "Qwen 2.1 Pruna 8-Step (Experimental) $position"
        WorkflowMode.VideoPersonReplace -> "Video Person Replace $position"
        else -> "${modelFamily.workflowLabel(workflowMode)} $position"
    }
    return if (workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21Pruna8Step || workflowMode.isQwen21Fast()) title
    else if (modelFamily == ModelFamily.QwenImage21) {
        "$title - ${qwenPerformanceProfile.label} ${qwenPerformanceProfile.effectiveSteps(modelFamily, steps)} steps"
    } else title
}

private fun loadCharacterSheetPanels(
    prefs: android.content.SharedPreferences,
    preset: CharacterSheetPosePreset
): List<String> = List(4) { index ->
    prefs.getString("CharacterSheet_panel_$index", preset.panels[index]) ?: preset.panels[index]
}

private fun loadStringList(prefs: android.content.SharedPreferences, key: String): List<String> =
    runCatching {
        val array = JSONArray(prefs.getString(key, "[]") ?: "[]")
        List(array.length()) { index -> array.getString(index) }
    }.getOrDefault(emptyList())

private fun android.content.SharedPreferences.Editor.putStringList(key: String, values: List<String>) =
    putString(key, JSONArray(values).toString())

internal fun workspaceStateKey(family: ModelFamily, mode: WorkflowMode): String = "${family.name}_${mode.name}"

private fun defaultPromptFor(family: ModelFamily, mode: WorkflowMode): String =
    if (family == ModelFamily.QwenImage21 && mode.isQwen21Create()) "" else mode.defaultPrompt

private fun migrateQwenDefaults(prefs: android.content.SharedPreferences) {
    if (!prefs.getBoolean("qwen21_25step_default_migration", false)) {
        val editor = prefs.edit()
        ModelFamily.QwenImage21.workspaceModes().forEach { mode ->
            if (mode == WorkflowMode.Qwen21Pruna8Step) return@forEach
            val key = workspaceStateKey(ModelFamily.QwenImage21, mode)
            editor.putString("${key}_qwen_profile", QwenPerformanceProfile.Custom.name)
                .putInt("${key}_steps", 25).putFloat("${key}_cfg", 1f)
        }
        editor.putBoolean("qwen21_25step_default_migration", true).apply()
    }
    if (!prefs.getBoolean("qwen21_custom_25step_repair_v2", false)) {
        val editor = prefs.edit()
        ModelFamily.QwenImage21.workspaceModes().forEach { mode ->
            val key = workspaceStateKey(ModelFamily.QwenImage21, mode)
            val profile = prefs.getString("${key}_qwen_profile", QwenPerformanceProfile.Custom.name)
            if (profile == QwenPerformanceProfile.Custom.name && !prefs.getBoolean("${key}_qwen21_steps_user_set", false)) {
                editor.putInt("${key}_steps", 25).putFloat("${key}_cfg", 1f)
            }
        }
        editor.putBoolean("qwen21_custom_25step_repair_v2", true).apply()
    }
}

@Composable
private fun ComfyApp(darkTheme: Boolean, onDarkThemeChange: (Boolean) -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("comfyapp", Context.MODE_PRIVATE) }
    migrateLegacyQwenEditPreferences(prefs)
    migrateRemovedQwen2511Selection(prefs)
    migrateActiveWorkflowDraft(prefs)
    val restoredWorkflowSelection = remember {
        val storedMode = runCatching {
            WorkflowMode.valueOf(prefs.getString("workflow_mode", WorkflowMode.FluxEdit.name).orEmpty())
        }.getOrDefault(WorkflowMode.FluxEdit)
        val storedFamily = runCatching { ModelFamily.valueOf(prefs.getString("model_family", "").orEmpty()) }
            .getOrElse { storedMode.legacyModelFamily() }
        normalizeWorkflowSelection(storedFamily, storedMode)
    }
    LaunchedEffect(Unit) {
        if (prefs.getString("model_family", "") != restoredWorkflowSelection.first.name ||
            prefs.getString("workflow_mode", "") != restoredWorkflowSelection.second.name
        ) {
            prefs.edit().putString("model_family", restoredWorkflowSelection.first.name)
                .putString("workflow_mode", restoredWorkflowSelection.second.name).apply()
        }
    }
    migrateQwenDefaults(prefs)
    migratePromptAndLoraDefaults(prefs)
    var client by remember {
        mutableStateOf(
            OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(2, TimeUnit.MINUTES)
                .readTimeout(2, TimeUnit.MINUTES)
                .callTimeout(3, TimeUnit.MINUTES)
                .build()
        )
    }
    val scope = rememberCoroutineScope()
    val controllerClient = remember {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .callTimeout(15, TimeUnit.SECONDS)
            .build()
    }
    val abortFlag = remember { AtomicBoolean(false) }
    val queueItems = remember { mutableStateListOf<QueuedGeneration>().apply { addAll(restoreQueueSnapshot(context)) } }
    var queueDraining by remember { mutableStateOf(false) }
    var cancellationInFlight by remember { mutableStateOf(false) }
    val savedAddress = prefs.getString("comfy_address", prefs.getString("laptop_ip", DEFAULT_COMFY_ADDRESS))
    val legacyTailscaleAddress = savedAddress == BuildConfig.LEGACY_TAILSCALE_ADDRESS ||
        savedAddress == "http://${BuildConfig.LEGACY_TAILSCALE_ADDRESS}"
    val initialAddress = if (savedAddress.isNullOrBlank() || savedAddress == "192.168.1.100:8188") {
        DEFAULT_COMFY_ADDRESS
    } else if (legacyTailscaleAddress) {
        DEFAULT_TAILSCALE_ADDRESS
    } else {
        savedAddress
    }
    LaunchedEffect(legacyTailscaleAddress) {
        if (legacyTailscaleAddress) prefs.edit().putString("comfy_address", DEFAULT_TAILSCALE_ADDRESS).apply()
    }

    var screen by remember { mutableStateOf(Screen.Main) }
    var settingsReturnScreen by remember { mutableStateOf(Screen.Main) }
    var resultReturnScreen by remember { mutableStateOf(Screen.Main) }
    var workflowChooserOpen by remember { mutableStateOf(false) }
    var workflowSearch by remember { mutableStateOf("") }
    var recentWorkflowKeys by remember {
        mutableStateOf(prefs.getString("recent_workflow_choices", "").orEmpty().split('|').filter(String::isNotBlank))
    }
    var comfyAddress by remember { mutableStateOf(initialAddress) }
    var controllerAddress by remember {
        mutableStateOf(prefs.getString("comfy_controller_address", DEFAULT_COMFY_CONTROLLER_ADDRESS) ?: DEFAULT_COMFY_CONTROLLER_ADDRESS)
    }
    var controllerToken by remember { mutableStateOf(loadComfyControllerToken(prefs)) }
    var controllerStatus by remember { mutableStateOf("Not checked") }
    var controllerComfyState by remember { mutableStateOf("unknown") }
    var controllerBusy by remember { mutableStateOf(false) }
    var connected by remember { mutableStateOf(false) }
    val modelReadiness = remember { mutableStateMapOf<ModelFamily, String>() }
    var connectionMessage by remember { mutableStateOf("Checking secure ComfyUI transport...") }
    var checking by remember { mutableStateOf(false) }
    var discovering by remember { mutableStateOf(false) }
    var lastAutoDiscoveryAt by remember { mutableStateOf(0L) }
    var lastHealthyAt by remember { mutableStateOf(0L) }
    var lastLoraRefreshAt by remember { mutableStateOf(0L) }
    var workflowMode by remember {
        mutableStateOf(restoredWorkflowSelection.second)
    }
    BackHandler(enabled = screen != Screen.Main) {
        screen = when (screen) {
            Screen.Settings -> settingsReturnScreen
            Screen.Result -> resultReturnScreen
            Screen.Queue, Screen.History, Screen.Home, Screen.PoseEditor -> Screen.Main
            Screen.Main -> Screen.Main
        }
    }
    var modelFamily by remember {
        mutableStateOf(restoredWorkflowSelection.first)
    }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var selectedImagePath by remember { mutableStateOf(prefs.getString("${workspaceStateKey(modelFamily, workflowMode)}_image_path", null)) }
    var imageLoading by remember { mutableStateOf(false) }
    var preview by remember { mutableStateOf(selectedImagePath?.let { decodePreview(File(it)) }) }
    var poseImagePath by remember { mutableStateOf(prefs.getString("${workspaceStateKey(modelFamily, workflowMode)}_secondary_image_path", null)) }
    var poseImageLoading by remember { mutableStateOf(false) }
    var posePreview by remember { mutableStateOf(poseImagePath?.let { decodePreview(File(it)) }) }
    val initialWorkspaceKey = workspaceStateKey(modelFamily, workflowMode)
    var prompt by remember { mutableStateOf(prefs.getString("${workspaceStateKey(modelFamily, workflowMode)}_prompt", defaultPromptFor(modelFamily, workflowMode)) ?: defaultPromptFor(modelFamily, workflowMode)) }
    var physiquePromptOverride by remember {
        mutableStateOf(prefs.getString("${initialWorkspaceKey}_full_prompt", "") ?: "")
    }
    var negative by remember { mutableStateOf(prefs.getString("${workspaceStateKey(modelFamily, workflowMode)}_negative", "") ?: "") }
    var steps by remember { mutableIntStateOf(prefs.getInt("${initialWorkspaceKey}_steps", modelFamily.defaultStepsFor(workflowMode))) }
    var cfg by remember { mutableFloatStateOf(prefs.getFloat("${initialWorkspaceKey}_cfg", modelFamily.defaultCfgFor(workflowMode))) }
    var megapixels by remember { mutableFloatStateOf(prefs.getFloat("${workflowMode.name}_megapixels", workflowMode.defaultMegapixels)) }
    var denoise by remember { mutableFloatStateOf(prefs.getFloat("${workflowMode.name}_denoise", workflowMode.defaultDenoise)) }
    var seed by remember { mutableStateOf(prefs.getString("${workflowMode.name}_seed", "") ?: "") }
    var lora1Enabled by remember { mutableStateOf(prefs.getBoolean("${initialWorkspaceKey}_lora1_enabled", true)) }
    var selectedLora1 by remember { mutableStateOf(prefs.getString("${initialWorkspaceKey}_lora1_name", DEFAULT_LORA_NAME) ?: DEFAULT_LORA_NAME) }
    var lora2Enabled by remember { mutableStateOf(prefs.getBoolean("${initialWorkspaceKey}_lora2_enabled", true)) }
    var selectedLora2 by remember { mutableStateOf(prefs.getString("${initialWorkspaceKey}_lora2_name", DEFAULT_LORA_2_NAME) ?: DEFAULT_LORA_2_NAME) }
    var loraChoices by remember { mutableStateOf(listOf(DEFAULT_LORA_NAME)) }
    var lora1Strength by remember { mutableFloatStateOf(prefs.getFloat("${initialWorkspaceKey}_lora1_strength", 0.85f)) }
    var lora2Strength by remember { mutableFloatStateOf(prefs.getFloat("${initialWorkspaceKey}_lora2_strength", 0.85f)) }
    var qwenPerformanceProfile by remember {
        mutableStateOf(
            runCatching { QwenPerformanceProfile.valueOf(prefs.getString("${initialWorkspaceKey}_qwen_profile", modelFamily.defaultQwenProfile().name).orEmpty()) }
                .getOrDefault(modelFamily.defaultQwenProfile())
        )
    }
    var qwen21CacheMode by remember {
        mutableStateOf(
            runCatching { Qwen21CacheMode.valueOf(prefs.getString("${initialWorkspaceKey}_qwen21_cache", Qwen21CacheMode.AutoInt8.name).orEmpty()) }
                .getOrDefault(Qwen21CacheMode.AutoInt8)
        )
    }
    var qwenOptionalExtra1Enabled by remember { mutableStateOf(prefs.getBoolean("${initialWorkspaceKey}_extra1_enabled", false)) }
    var qwenOptionalSelectedExtra1 by remember { mutableStateOf(prefs.getString("${initialWorkspaceKey}_extra1_lora", DEFAULT_LORA_NAME) ?: DEFAULT_LORA_NAME) }
    var qwenOptionalExtra1Strength by remember { mutableFloatStateOf(prefs.getFloat("${initialWorkspaceKey}_extra1_strength", 0f)) }
    var qwenOptionalExtra2Enabled by remember { mutableStateOf(prefs.getBoolean("${initialWorkspaceKey}_extra2_enabled", false)) }
    var qwenOptionalSelectedExtra2 by remember { mutableStateOf(prefs.getString("${initialWorkspaceKey}_extra2_lora", DEFAULT_LORA_2_NAME) ?: DEFAULT_LORA_2_NAME) }
    var qwenOptionalExtra2Strength by remember { mutableFloatStateOf(prefs.getFloat("${initialWorkspaceKey}_extra2_strength", 0f)) }
    var characterSheetMode by remember {
        mutableStateOf(
            runCatching { CharacterSheetMode.valueOf(prefs.getString("CharacterSheet_mode", CharacterSheetMode.Angles.name).orEmpty()) }
                .getOrDefault(CharacterSheetMode.Angles)
        )
    }
    var characterSheetPreset by remember {
        mutableStateOf(
            runCatching { CharacterSheetPosePreset.valueOf(prefs.getString("CharacterSheet_preset", CharacterSheetPosePreset.Casual.name).orEmpty()) }
                .getOrDefault(CharacterSheetPosePreset.Casual)
        )
    }
    var characterSheetPanels by remember {
        mutableStateOf(loadCharacterSheetPanels(prefs, characterSheetPreset))
    }
    var characterSheetRenderStrategy by remember {
        mutableStateOf(
            runCatching {
                CharacterSheetRenderStrategy.valueOf(
                    prefs.getString("CharacterSheet_render_strategy", CharacterSheetRenderStrategy.Fast.name).orEmpty()
                )
            }.getOrDefault(CharacterSheetRenderStrategy.Fast)
        )
    }
    var characterSheetPanelSize by remember {
        mutableStateOf(
            runCatching {
                CharacterSheetPanelSize.valueOf(
                    prefs.getString("CharacterSheet_panel_size", CharacterSheetPanelSize.Balanced.name).orEmpty()
                )
            }.getOrDefault(CharacterSheetPanelSize.Balanced)
        )
    }
    var characterSheetExtraEnabled by remember { mutableStateOf(prefs.getBoolean("CharacterSheet_extra_enabled", false)) }
    var characterSheetSelectedExtra by remember { mutableStateOf(prefs.getString("CharacterSheet_extra_lora", DEFAULT_LORA_NAME) ?: DEFAULT_LORA_NAME) }
    var characterSheetExtraStrength by remember { mutableFloatStateOf(prefs.getFloat("CharacterSheet_extra_strength", 0f)) }
    var poseUseFullReferencePhoto by remember {
        mutableStateOf(prefs.getBoolean("${initialWorkspaceKey}_use_full_reference_photo", false))
    }
    var qwen21PoseSkeletonEnabled by remember {
        mutableStateOf(prefs.getBoolean("${initialWorkspaceKey}_pose_skeleton_enabled", true))
    }
    var poseFastRolesConfirmed by remember {
        mutableStateOf(
            prefs.getBoolean("qwen21_pose_fast_roles_v1_confirmed", false) ||
                (selectedImagePath == null && poseImagePath == null)
        )
    }
    var showPoseFastRoleConfirmation by remember { mutableStateOf(false) }
    var expressionCopyHeadDirection by remember {
        mutableStateOf(prefs.getBoolean("${initialWorkspaceKey}_copy_head_direction", false))
    }
    var physiqueTransferScope by remember {
        mutableStateOf(
            runCatching {
                PhysiqueTransferScope.valueOf(
                    prefs.getString("${initialWorkspaceKey}_physique_scope", PhysiqueTransferScope.UpperTorso.name).orEmpty()
                )
            }.getOrDefault(PhysiqueTransferScope.UpperTorso)
        )
    }
    var humanCreatorName by remember {
        mutableStateOf(prefs.getString("${initialWorkspaceKey}_person_name", "") ?: "")
    }
    val qwen21ReferencePaths = remember {
        mutableStateListOf<String>().apply { addAll(loadStringList(prefs, "QwenImage21_reference_paths")) }
    }
    val qwen21ReferenceRoles = remember {
        mutableStateListOf<String>().apply {
            val saved = loadStringList(prefs, "QwenImage21_reference_roles")
            qwen21ReferencePaths.indices.forEach { index -> add(saved.getOrNull(index) ?: "Reference ${index + 1}") }
        }
    }
    val qwen21ReferencePreviews = remember {
        mutableStateListOf<Bitmap?>().apply {
            qwen21ReferencePaths.forEach { path -> add(decodePreview(File(path))) }
        }
    }
    val sheetDesignerReferencePaths = remember {
        mutableStateListOf<String>().apply { addAll(loadStringList(prefs, "Qwen21SheetDesigner_reference_paths")) }
    }
    val sheetDesignerReferenceRoles = remember {
        mutableStateListOf<String>().apply {
            val saved = loadStringList(prefs, "Qwen21SheetDesigner_reference_roles")
            sheetDesignerReferencePaths.indices.forEach { index ->
                add(saved.getOrNull(index)?.takeIf { role -> SheetDesignerReferenceRole.entries.any { it.id == role } }
                    ?: SheetDesignerReferenceRole.SameCharacter.id)
            }
        }
    }
    val sheetDesignerReferencePreviews = remember {
        mutableStateListOf<Bitmap?>().apply { sheetDesignerReferencePaths.forEach { add(decodePreview(File(it))) } }
    }
    val sheetDesignerViews = remember {
        mutableStateListOf<SheetDesignerView>().apply {
            val saved = loadStringList(prefs, "Qwen21SheetDesigner_views")
            val restored = saved.mapNotNull { id -> SheetDesignerView.entries.firstOrNull { it.id == id } }
            addAll(restored.ifEmpty { listOf(SheetDesignerView.FaceFront, SheetDesignerView.FaceLeft,
                SheetDesignerView.BodyFront, SheetDesignerView.BodyLeft, SheetDesignerView.BodyBack) })
        }
    }
    var sheetDesignerBodyHeight by remember { mutableIntStateOf(prefs.getInt("Qwen21SheetDesigner_body_height", 1120)) }
    val poseStudioStateFile = remember { File(context.filesDir, "qwen21_pose_studio_state.json") }
    var poseStudioState by remember {
        mutableStateOf(runCatching { poseStudioStateFile.takeIf { it.isFile }?.readText().orEmpty() }.getOrDefault(""))
    }
    var qwen21ReferenceLoading by remember { mutableStateOf(false) }
    var qwen21Transparent by remember { mutableStateOf(prefs.getBoolean("QwenImage21_transparent", false)) }
    var qwen21Aspect by remember {
        mutableStateOf(
            runCatching { Qwen21Aspect.valueOf(prefs.getString("QwenImage21_aspect", Qwen21Aspect.Square.name).orEmpty()) }
                .getOrDefault(Qwen21Aspect.Square)
        )
    }
    var selectedVideoPath by remember { mutableStateOf(prefs.getString("VideoPersonReplace_video_path", null)) }
    var videoPoster by remember { mutableStateOf(selectedVideoPath?.let { decodeVideoPoster(File(it)) }) }
    var videoDurationMs by remember { mutableStateOf(selectedVideoPath?.let { readVideoDurationMs(File(it)) } ?: 0L) }
    var videoTrimStartMs by remember { mutableStateOf(prefs.getLong("VideoPersonReplace_trim_start_ms", 0L)) }
    var videoEngine by remember {
        mutableStateOf(
            runCatching { VideoEngine.valueOf(prefs.getString("VideoPersonReplace_engine", VideoEngine.Fast.name).orEmpty()) }
                .getOrDefault(VideoEngine.Fast)
        )
    }
    var videoLoading by remember { mutableStateOf(false) }
    var qwenVideoPath by remember { mutableStateOf(prefs.getString("qwen_video_path", null)) }
    var qwenVideoPoster by remember { mutableStateOf(qwenVideoPath?.let { decodeVideoPoster(File(it)) }) }
    var qwenVideoDurationMs by remember { mutableStateOf(qwenVideoPath?.let { readVideoDurationMs(File(it)) } ?: 0L) }
    var qwenVideoReferencePath by remember { mutableStateOf(prefs.getString("qwen_video_reference_path", null)) }
    var qwenVideoReference by remember { mutableStateOf(qwenVideoReferencePath?.let { decodePreview(File(it)) }) }
    var qwenVideoMode by remember {
        mutableStateOf(runCatching {
            QwenVideoMode.valueOf(prefs.getString("qwen_video_mode", QwenVideoMode.EditAnything.name).orEmpty())
        }.getOrDefault(QwenVideoMode.EditAnything))
    }
    var qwenVideoTrimMs by remember { mutableStateOf(prefs.getLong("qwen_video_trim_ms", 0L)) }
    var qwenVideoPrompt by remember { mutableStateOf(prefs.getString("qwen_video_prompt", "") ?: "") }
    var qwenVideoFastSteps by remember { mutableStateOf(prefs.getBoolean("qwen_video_fast_steps", true)) }
    var qwenVideoPreview by remember {
        val savedJobId = runCatching { VideoJobStore.read(context.filesDir)?.optString("jobId") }.getOrNull()
        val profile = if (qwenVideoFastSteps) "fast" else "standard"
        val previewPath = prefs.getString("qwen_video_preview_${profile}_path", null)
            ?.takeIf { prefs.getString("qwen_video_preview_${profile}_job_id", null) == savedJobId }
        mutableStateOf(previewPath?.let { decodePreview(File(it)) })
    }
    var qwenVideoStage by remember { mutableStateOf(prefs.getString("qwen_video_stage", "idle") ?: "idle") }
    var qwenVideoStatus by remember { mutableStateOf(prefs.getString("qwen_video_status", "") ?: "") }
    var qwenVideoProgress by remember { mutableStateOf(prefs.getFloat("qwen_video_progress", 0f)) }
    var qwenVideoResultId by remember { mutableStateOf(prefs.getLong("qwen_video_result_id", 0L)) }
    var qwenVideoSilentPath by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(qwenVideoPath, qwenVideoTrimMs) {
        val path = qwenVideoPath ?: return@LaunchedEffect
        delay(120)
        val poster = withContext(Dispatchers.IO) {
            runCatching {
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(path)
                    retriever.getFrameAtTime(qwenVideoTrimMs * 1000L, MediaMetadataRetriever.OPTION_CLOSEST)
                } finally { retriever.release() }
            }.getOrNull()
        }
        if (poster != null) qwenVideoPoster = poster
    }
    var customFilterEnabled by remember { mutableStateOf(prefs.getBoolean("custom_filter_enabled", false)) }
    var customFilterPhrases by remember { mutableStateOf(prefs.getString("custom_filter_phrases", "") ?: "") }
    var advancedOpen by remember { mutableStateOf(false) }
    val savedHistory = remember { context.loadHistoryResults() }
    var generating by remember { mutableStateOf(false) }
    var pendingRemoteRecovery by remember {
        mutableStateOf(!prefs.getString("active_prompt_id", null).isNullOrBlank())
    }
    var recoveryRetryAttempt by remember { mutableStateOf(0) }
    var resumeQueuedWork by remember { mutableStateOf(false) }
    var progressText by remember { mutableStateOf(prefs.getString("active_status", "") ?: "") }
    var progressValue by remember {
        mutableStateOf<Float?>(prefs.getFloat("active_progress", -1f).takeIf { it >= 0f })
    }
    var error by remember { mutableStateOf<String?>(null) }
    val sheetDesignerActions = remember {
        SheetDesignerUiActions(
            context, prefs, scope, { workflowMode.isQwenSheetDesigner() },
            sheetDesignerReferencePaths, sheetDesignerReferencePreviews, sheetDesignerReferenceRoles,
            qwen21ReferencePaths, qwen21ReferencePreviews, qwen21ReferenceRoles, sheetDesignerViews,
            { qwen21ReferenceLoading = it }, { error = it }, { value ->
                sheetDesignerBodyHeight = (value.coerceIn(32, 4096) / 32) * 32
                prefs.edit().putInt("Qwen21SheetDesigner_body_height", sheetDesignerBodyHeight).apply()
            }
        )
    }
    val poseStudioActions = remember {
        PoseStudioUiActions(poseStudioStateFile, { poseStudioState = it; error = null; screen = Screen.Main }, { error = it })
    }
    var result by remember { mutableStateOf<GenerateResult?>(savedHistory.firstOrNull()) }
    val historyItems = remember { mutableStateListOf<GenerateResult>().apply { addAll(savedHistory) } }

    LaunchedEffect(Unit) {
        var recoveryTriggered = false
        while (true) {
            val persistedJob = runCatching { VideoJobStore.read(context.filesDir) }.getOrNull()
            val persistedState = persistedJob?.optString("videoState")?.let {
                runCatching { VideoJobState.valueOf(it) }.getOrNull()
            }
            qwenVideoStage = persistedState?.let(VideoJobRecord::legacyStage)
                ?: (prefs.getString("qwen_video_stage", "idle") ?: "idle")
            qwenVideoStatus = persistedJob?.optString("status")?.takeIf { it.isNotBlank() }
                ?: (prefs.getString("qwen_video_status", "") ?: "")
            qwenVideoProgress = prefs.getFloat("qwen_video_progress", 0f)
            qwenVideoSilentPath = persistedJob?.optString("silentResultPath")
                ?.takeIf { it.isNotBlank() && File(it).isFile }
            if (!recoveryTriggered && persistedState in setOf(VideoJobState.Previewing, VideoJobState.Rendering,
                    VideoJobState.Pausing, VideoJobState.Reconnecting, VideoJobState.Encoding, VideoJobState.Cancelling)) {
                recoveryTriggered = true
                runCatching {
                    context.startForegroundService(Intent(context, ComfyKeepAliveService::class.java).apply {
                        action = if (persistedState == VideoJobState.Cancelling) ComfyKeepAliveService.ACTION_QWEN_CANCEL
                            else ComfyKeepAliveService.ACTION_QWEN_VIDEO
                    })
                }
            }
            if (persistedState == VideoJobState.Completed && persistedJob?.optBoolean("resultStored", false) == true) {
                val recoveredId = persistedJob.optLong("resultId", 0L)
                if (recoveredId > 0L && prefs.getLong("qwen_video_result_id", 0L) != recoveredId) {
                    prefs.edit().putLong("qwen_video_result_id", recoveredId)
                        .putString("qwen_video_stage", "complete").putString("qwen_video_status", "Video ready").commit()
                }
            }
            val profile = if (qwenVideoFastSteps) "fast" else "standard"
            val activeJobId = persistedJob?.optString("jobId")
            val previewPath = prefs.getString("qwen_video_preview_${profile}_path", null)
                ?.takeIf { prefs.getString("qwen_video_preview_${profile}_job_id", null) == activeJobId }
            if (previewPath != null && qwenVideoPreview == null) qwenVideoPreview = decodePreview(File(previewPath))
            val completedId = prefs.getLong("qwen_video_result_id", 0L)
            if (completedId != 0L && completedId != qwenVideoResultId) {
                qwenVideoResultId = completedId
                val refreshed = withContext(Dispatchers.IO) { context.loadHistoryResults() }
                historyItems.clear()
                historyItems.addAll(refreshed)
                result = refreshed.firstOrNull { it.id == completedId }
                if (result != null) {
                    resultReturnScreen = Screen.Main
                    screen = Screen.Result
                }
            }
            delay(1000)
        }
    }

    fun saveLoraControls(family: ModelFamily, mode: WorkflowMode) {
        val editor = prefs.edit()
        if (family.usesQwenOptionalLoras(mode)) {
            val prefix = workspaceStateKey(family, mode)
            editor
                .putBoolean("${prefix}_extra1_enabled", qwenOptionalExtra1Enabled)
                .putString("${prefix}_extra1_lora", qwenOptionalSelectedExtra1)
                .putFloat("${prefix}_extra1_strength", qwenOptionalExtra1Strength)
                .putBoolean("${prefix}_extra2_enabled", qwenOptionalExtra2Enabled)
                .putString("${prefix}_extra2_lora", qwenOptionalSelectedExtra2)
                .putFloat("${prefix}_extra2_strength", qwenOptionalExtra2Strength)
        } else if (mode.loraCapability == LoraCapability.StandardTwo) {
            val prefix = workspaceStateKey(family, mode)
            editor
                .putBoolean("${prefix}_lora1_enabled", lora1Enabled)
                .putString("${prefix}_lora1_name", selectedLora1)
                .putFloat("${prefix}_lora1_strength", lora1Strength)
                .putBoolean("${prefix}_lora2_enabled", lora2Enabled)
                .putString("${prefix}_lora2_name", selectedLora2)
                .putFloat("${prefix}_lora2_strength", lora2Strength)
        }
        editor.apply()
    }

    fun loadLoraControls(family: ModelFamily, mode: WorkflowMode) {
        if (family.usesQwenOptionalLoras(mode)) {
            val prefix = workspaceStateKey(family, mode)
            qwenOptionalExtra1Enabled = prefs.getBoolean("${prefix}_extra1_enabled", false)
            qwenOptionalSelectedExtra1 = prefs.getString("${prefix}_extra1_lora", DEFAULT_LORA_NAME) ?: DEFAULT_LORA_NAME
            qwenOptionalExtra1Strength = prefs.getFloat("${prefix}_extra1_strength", 0f).coerceIn(0f, 1f)
            qwenOptionalExtra2Enabled = prefs.getBoolean("${prefix}_extra2_enabled", false)
            qwenOptionalSelectedExtra2 = prefs.getString("${prefix}_extra2_lora", DEFAULT_LORA_2_NAME) ?: DEFAULT_LORA_2_NAME
            qwenOptionalExtra2Strength = prefs.getFloat("${prefix}_extra2_strength", 0f).coerceIn(0f, 1f)
        } else if (mode.loraCapability == LoraCapability.StandardTwo) {
            val prefix = workspaceStateKey(family, mode)
            lora1Enabled = prefs.getBoolean("${prefix}_lora1_enabled", prefs.getBoolean("lora1_enabled", true))
            selectedLora1 = prefs.getString("${prefix}_lora1_name", prefs.getString("selected_lora", DEFAULT_LORA_NAME)) ?: DEFAULT_LORA_NAME
            lora1Strength = prefs.getFloat("${prefix}_lora1_strength", prefs.getFloat("lora1_strength", 0.85f)).coerceIn(0f, 1f)
            lora2Enabled = prefs.getBoolean("${prefix}_lora2_enabled", prefs.getBoolean("lora2_enabled", true))
            selectedLora2 = prefs.getString("${prefix}_lora2_name", prefs.getString("selected_lora_2", DEFAULT_LORA_2_NAME)) ?: DEFAULT_LORA_2_NAME
            lora2Strength = prefs.getFloat("${prefix}_lora2_strength", prefs.getFloat("lora2_strength", 0.85f)).coerceIn(0f, 1f)
        }
    }

    suspend fun refreshConnection() {
        checking = true
        val wasConnected = connected
        var addressToCheck = comfyAddress
        client = ComfyApi.clientForAddress(context, client, addressToCheck)
        var health = ComfyApi.health(client, addressToCheck)
        val discoveryDue = !wasConnected && !ComfyApi.isTailscaleAddress(addressToCheck) &&
            System.currentTimeMillis() - lastAutoDiscoveryAt >= AUTO_DISCOVERY_INTERVAL_MS
        if (!health.connected && discoveryDue) {
            lastAutoDiscoveryAt = System.currentTimeMillis()
            discovering = true
            connectionMessage = "Searching this Wi-Fi network for secure ComfyUI..."
            val discoveredAddress = ComfyApi.discover(context)
            if (discoveredAddress != null) {
                addressToCheck = discoveredAddress
                comfyAddress = discoveredAddress
                prefs.edit().putString("comfy_address", discoveredAddress).apply()
                client = ComfyApi.clientForAddress(context, client, addressToCheck)
                health = ComfyApi.health(client, addressToCheck)
            }
            discovering = false
        }
        val now = System.currentTimeMillis()
        val transientFailure = !health.connected && shouldRetainConnectionDuringTransientFailure(wasConnected, lastHealthyAt, now)
        connected = health.connected || transientFailure
        connectionMessage = if (transientFailure) "ComfyUI is busy or loading a model; reconnect check is pending." else health.message
        if (health.connected) lastHealthyAt = now
        if (health.connected && (!wasConnected || lastLoraRefreshAt == 0L)) {
            val fetched = ComfyApi.fetchLoras(client, addressToCheck)
            lastLoraRefreshAt = now
            if (fetched.isNotEmpty()) {
                loraChoices = fetched
                if (selectedLora1 !in fetched) selectedLora1 = fetched.first()
                if (selectedLora2 !in fetched) selectedLora2 = fetched.getOrElse(1) { fetched.first() }
                if (fetched.isNotEmpty()) {
                    if (qwenOptionalSelectedExtra1 !in fetched) qwenOptionalSelectedExtra1 = fetched.first()
                    if (qwenOptionalSelectedExtra2 !in fetched) qwenOptionalSelectedExtra2 = fetched.getOrElse(1) { fetched.first() }
                }
            }
        }
        checking = false
    }

    lateinit var runVideoRequest: suspend (GenerationRequest) -> Unit

    fun currentRequest(): GenerationRequest? {
        if (workflowMode == WorkflowMode.Qwen21PoseFast && !poseFastRolesConfirmed) {
            error = "Review the saved action-photo and replacement-person roles before generating."
            return null
        }
        val isQwen21Create = modelFamily == ModelFamily.QwenImage21 && workflowMode.isQwen21Create()
        val path = selectedImagePath ?: if (isQwen21Create) "" else return null
        if (workflowMode == WorkflowMode.VideoPersonReplace) {
            val videoPath = selectedVideoPath ?: return null
            return GenerationRequest(
                modelFamily = ModelFamily.WanVideo,
                workflowMode = workflowMode,
                imagePath = path,
                poseImagePath = null,
                prompt = prompt,
                negative = "",
                steps = 6,
                cfg = 1f,
                megapixels = 0.23f,
                denoise = 1f,
                seed = seed,
                lora1Enabled = false,
                selectedLora1 = "",
                lora1Strength = 0f,
                lora2Enabled = false,
                selectedLora2 = "",
                lora2Strength = 0f,
                videoPath = videoPath,
                videoEngine = videoEngine,
                videoTrimStartMs = videoTrimStartMs.coerceAtLeast(0L),
                videoPortrait = (videoPoster?.height ?: 0) > (videoPoster?.width ?: Int.MAX_VALUE)
            )
        }
        val currentPosePath = poseImagePath.takeIf {
            workflowMode.needsPoseImage || workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21StandardCharacterSheet
        }
        if (workflowMode.needsPoseImage && currentPosePath == null) return null
        if (workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21MultiReference && qwen21ReferencePaths.isEmpty()) return null
        if (workflowMode.isQwen21PoseStudio() && poseStudioState.isBlank()) {
            error = "Open the 3D Pose Studio and apply a mannequin pose first."
            return null
        }
        if (workflowMode.isQwenSheetDesigner() && sheetDesignerViews.isEmpty()) {
            error = "Select at least one character-sheet view."
            return null
        }
        val sheetRoles = sheetDesignerReferenceRoles.mapNotNull { role ->
            SheetDesignerReferenceRole.entries.firstOrNull { it.id == role }
        }
        return GenerationRequest(
            modelFamily = modelFamily,
            workflowMode = workflowMode,
            imagePath = path,
            poseImagePath = currentPosePath,
            prompt = prompt,
            negative = negative,
            steps = if (modelFamily == ModelFamily.QwenImage21 && (workflowMode.isQwen21Fast() || workflowMode.isQwen21Turbo())) 8 else steps,
            cfg = if (modelFamily == ModelFamily.QwenImage21 && workflowMode.isQwen21Turbo()) 1f else cfg,
            megapixels = megapixels,
            denoise = denoise,
            seed = seed,
            lora1Enabled = lora1Enabled,
            selectedLora1 = selectedLora1,
            lora1Strength = lora1Strength,
            lora2Enabled = lora2Enabled,
            selectedLora2 = selectedLora2,
            lora2Strength = lora2Strength,
            qwenPerformanceProfile = qwenPerformanceProfile,
            qwen21CacheMode = qwen21CacheMode,
            qwenOptionalExtra1Enabled = qwenOptionalExtra1Enabled,
            qwenOptionalSelectedExtra1 = qwenOptionalSelectedExtra1,
            qwenOptionalExtra1Strength = qwenOptionalExtra1Strength,
            qwenOptionalExtra2Enabled = qwenOptionalExtra2Enabled,
            qwenOptionalSelectedExtra2 = qwenOptionalSelectedExtra2,
            qwenOptionalExtra2Strength = qwenOptionalExtra2Strength,
            characterSheetMode = characterSheetMode,
            characterSheetPanels = if (characterSheetMode == CharacterSheetMode.Angles) ANGLE_PANELS else characterSheetPanels,
            characterSheetRenderStrategy = characterSheetRenderStrategy,
            characterSheetPanelSize = characterSheetPanelSize,
            poseUseFullReferencePhoto = poseUseFullReferencePhoto,
            qwen21PoseSkeletonEnabled = qwen21PoseSkeletonEnabled,
            expressionCopyHeadDirection = expressionCopyHeadDirection,
            physiqueTransferScope = physiqueTransferScope,
            physiquePromptOverride = physiquePromptOverride,
            humanCreatorName = humanCreatorName.trim(),
            qwen21ReferencePaths = qwen21ReferencePaths.toList(),
            qwen21ReferenceRoles = qwen21ReferenceRoles.toList(),
            sheetDesignerReferencePaths = if (workflowMode.isQwenSheetDesigner()) sheetDesignerReferencePaths.toList() else emptyList(),
            sheetDesignerReferenceRoles = if (workflowMode.isQwenSheetDesigner()) sheetRoles.map { it.id } else emptyList(),
            sheetDesignerState = if (workflowMode.isQwenSheetDesigner()) buildSheetDesignerState(
                sheetDesignerViews.toList(), sheetRoles, sheetDesignerBodyHeight, prompt
            ) else "",
            poseStudioState = poseStudioState.takeIf { workflowMode.isQwen21PoseStudio() }.orEmpty(),
            qwen21Transparent = qwen21Transparent,
            qwen21Aspect = qwen21Aspect,
            maskStrokes = if (supportsTargetMask(modelFamily, workflowMode)) loadTargetMask(prefs, "${workspaceStateKey(modelFamily, workflowMode)}_target_mask", selectedImagePath) else ""
        )
    }

    fun addCurrentToQueue(): Boolean {
        val request = currentRequest()
        if (request == null) {
            error = if (workflowMode.needsPoseImage && selectedImagePath != null) {
                workflowMode.missingSecondaryImageMessage()
            } else {
                "Choose an image first."
            }
            return false
        }
        val item = QueuedGeneration(
            id = System.nanoTime(),
            request = request,
            thumbnail = preview,
            secondaryThumbnail = posePreview,
            promptPreview = request.prompt.ifBlank { "(No prompt)" },
            detail = "${request.modelFamily.label} - ${request.modelFamily.workflowLabel(request.workflowMode)}  ${request.modelFamily.executionSummary(request.workflowMode, request.qwenPerformanceProfile, request.steps)}  CFG ${"%.1f".format(request.qwenPerformanceProfile.effectiveCfg(request.cfg))}"
        )
        queueItems.add(item)
        try {
            persistQueueSnapshot(context, queueItems)
        } catch (failure: IOException) {
            queueItems.removeAll { it.id == item.id }
            error = failure.message
            return false
        }
        error = null
        if (!generating) {
            progressText = "Added to queue (${queueItems.size})"
            progressValue = null
        }
        return true
    }

    suspend fun runRequest(request: GenerationRequest) {
        // Do not leave the previous result selected while a different request is
        // running (or after it is aborted). It remains available in History.
        if (screen != Screen.Result) result = null
        error = null
        recoveryRetryAttempt = 0
        if (request.workflowMode == WorkflowMode.VideoPersonReplace) {
            runVideoRequest(request)
            return
        }
        val sourceFile = request.imagePath.takeIf { it.isNotBlank() }?.let(::File)
        val generationStartedAtMs = System.currentTimeMillis()
        if (sourceFile != null && (!sourceFile.exists() || sourceFile.length() <= 0L)) {
            error = "Image file is no longer available. Please select the image again."
            progressText = error ?: ""
            progressValue = null
            return
        }
        context.startComfyKeepAlive("Preparing encrypted image...", 0f)
        prefs.edit()
            .remove("active_prompt_id")
            .remove("active_secure_request_id")
            .remove("active_secure_key")
            .putString("active_image_path", request.imagePath)
            .putString("active_pose_image_path", request.poseImagePath)
            .putString("active_workflow_mode", request.workflowMode.name)
            .putString("active_model_family", request.modelFamily.name)
            .putString("active_prompt_text", request.prompt)
            .putString("active_workflow_label", request.modelFamily.workflowLabel(request.workflowMode))
            .putString("active_model_details", request.resultModelDetails())
            .putString("active_generation_snapshot", encodeGenerationSnapshot(request))
            .putString("active_result_title", request.historyTitle(historyItems.size + 1))
            .putString("active_status", "Submitting to ComfyUI")
            .putLong("active_generation_started_at_ms", generationStartedAtMs)
            .remove("active_cancel_requested")
            .commit()
        generating = true
        abortFlag.set(false)
        error = null
        progressText = "Preparing image..."
        progressValue = 0f
        try {
            val imageBytes = withContext(Dispatchers.IO) { sourceFile?.readBytes() ?: ByteArray(0) }
            val poseImageBytes = request.poseImagePath?.let { path ->
                withContext(Dispatchers.IO) {
                    val poseFile = File(path)
                    if (!poseFile.exists() || poseFile.length() <= 0L) {
                        throw IOException("Pose image is no longer available. Please select it again.")
                    }
                    poseFile.readBytes()
                }
            }
            val referenceImageBytes = withContext(Dispatchers.IO) {
                (if (request.workflowMode.isQwenSheetDesigner()) request.sheetDesignerReferencePaths else request.qwen21ReferencePaths).map { path ->
                    val file = File(path)
                    if (!file.isFile || file.length() <= 0L) throw IOException("A Qwen 2.1 reference image is no longer available.")
                    file.readBytes()
                }
            }
            val onPromptId: (String, String, ByteArray) -> Unit = { promptId, requestId, transportKey ->
                prefs.edit()
                    .putString("active_prompt_id", promptId)
                    .putString("last_prompt_id", promptId)
                    .putString("active_secure_request_id", requestId)
                    .putString("active_secure_key", TransportKeyProtection.protect(transportKey))
                    .putString("active_image_path", request.imagePath)
                    .putString("active_pose_image_path", request.poseImagePath)
                    .putString("active_workflow_mode", request.workflowMode.name)
                    .putString("active_model_family", request.modelFamily.name)
                    .putString("active_prompt_text", request.prompt)
                    .putString("active_workflow_label", request.modelFamily.workflowLabel(request.workflowMode))
                    .putString("active_model_details", request.resultModelDetails())
                    .putString("active_generation_snapshot", encodeGenerationSnapshot(request))
                    .putString("active_result_title", request.historyTitle(historyItems.size + 1))
                    .putString("active_status", "Queued in ComfyUI")
                    .putLong("active_generation_started_at_ms", generationStartedAtMs)
                    .commit()
                progressText = "Queued in ComfyUI: $promptId"
                context.updateComfyProgress(progressText, progressValue)
            }
            val onGenerationProgress: (String, Float?) -> Unit = { text, value ->
                progressText = text
                progressValue = value
                context.updateComfyProgress(text, value)
            }
            val generatedResults = if (
                request.workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21StandardCharacterSheet &&
                    request.characterSheetRenderStrategy == CharacterSheetRenderStrategy.Quality
            ) {
                ComfyApi.generateQualityCharacterSheet(
                    client = client,
                    address = comfyAddress,
                    imageBytes = imageBytes,
                    poseImageBytes = poseImageBytes,
                    qwen21EditTemplate = context.loadWorkflowAsset("qwen_21_edit_api.json"),
                    qwen21PoseTemplate = context.loadWorkflowAsset("qwen_21_pose_api.json"),
                    request = request,
                    customFilterEnabled = customFilterEnabled,
                    customFilterPhrases = customFilterPhrases,
                    onPromptId = onPromptId,
                    shouldAbort = { abortFlag.get() },
                    onProgress = onGenerationProgress
                )
            } else if (request.workflowMode.isQwenStandardHumanCreator()) {
                ComfyApi.generateHumanCreatorPack(
                    client = client,
                    address = comfyAddress,
                    imageBytes = imageBytes,
                    backImageBytes = requireNotNull(poseImageBytes),
                    qwen21EditTemplate = context.loadWorkflowAsset("qwen_21_edit_api.json"),
                    qwen21PoseTemplate = context.loadWorkflowAsset("qwen_21_pose_api.json"),
                    request = request,
                    customFilterEnabled = customFilterEnabled,
                    customFilterPhrases = customFilterPhrases,
                    onPromptId = onPromptId,
                    shouldAbort = { abortFlag.get() },
                    onProgress = onGenerationProgress
                )
            } else {
                listOf(ComfyApi.generate(
                client = client,
                address = comfyAddress,
                imageBytes = imageBytes,
                poseImageBytes = poseImageBytes,
                maskImageBytes = request.maskStrokes.takeIf { it.isNotBlank() }?.let { mask ->
                    withContext(Dispatchers.IO) { renderMaskForSecureUpload(requireNotNull(sourceFile), mask) }
                },
                referenceImageBytes = referenceImageBytes,
                qwen21ReferenceRoles = if (request.workflowMode.isQwenSheetDesigner()) request.sheetDesignerReferenceRoles else request.qwen21ReferenceRoles,
                qwen21Transparent = request.qwen21Transparent,
                qwen21Aspect = request.qwen21Aspect,
                workflowMode = request.workflowMode,
                modelFamily = request.modelFamily,
                poseWorkflowTemplate = context.loadWorkflowAsset("pose_transfer_api.json"),
                qwenWorkflowTemplate = context.loadWorkflowAsset("qwen_edit_api.json"),
                referenceTransferWorkflowTemplate = context.loadWorkflowAsset("qwen_21_pose_api.json"),
                qwen21CreateTemplate = context.loadWorkflowAsset("qwen_21_create_api.json"),
                qwen21EditTemplate = context.loadWorkflowAsset(
                    if (request.workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21Pruna8Step) "qwen_21_pruna_api.json" else "qwen_21_edit_api.json"
                ),
                prompt = request.prompt,
                negative = request.negative,
                steps = request.steps,
                cfg = request.cfg,
                megapixels = request.megapixels,
                denoise = request.denoise,
                seed = request.seed,
                lora1Enabled = request.lora1Enabled,
                selectedLora1 = request.selectedLora1,
                lora1Strength = request.lora1Strength,
                lora2Enabled = request.lora2Enabled,
                selectedLora2 = request.selectedLora2,
                lora2Strength = request.lora2Strength,
                qwenPerformanceProfile = request.qwenPerformanceProfile,
                qwen21CacheMode = request.qwen21CacheMode,
                qwenOptionalExtra1Enabled = request.qwenOptionalExtra1Enabled,
                qwenOptionalSelectedExtra1 = request.qwenOptionalSelectedExtra1,
                qwenOptionalExtra1Strength = request.qwenOptionalExtra1Strength,
                qwenOptionalExtra2Enabled = request.qwenOptionalExtra2Enabled,
                qwenOptionalSelectedExtra2 = request.qwenOptionalSelectedExtra2,
                qwenOptionalExtra2Strength = request.qwenOptionalExtra2Strength,
                characterSheetMode = request.characterSheetMode,
                characterSheetPanels = request.characterSheetPanels,
                poseUseFullReferencePhoto = request.poseUseFullReferencePhoto,
                qwen21PoseSkeletonEnabled = request.qwen21PoseSkeletonEnabled,
                expressionCopyHeadDirection = request.expressionCopyHeadDirection,
                physiqueTransferScope = request.physiqueTransferScope,
                physiquePromptOverride = request.physiquePromptOverride,
                customFilterEnabled = customFilterEnabled,
                customFilterPhrases = customFilterPhrases,
                onPromptId = onPromptId,
                shouldAbort = { abortFlag.get() },
                onProgress = onGenerationProgress,
                repeatableResult = true,
                sheetDesignerState = request.sheetDesignerState,
                poseStudioState = request.poseStudioState
                ))
            }
            val storedResults = withContext(Dispatchers.IO) {
                // The first image is always the editable canvas. Secondary images are references only.
                val comparisonImage = imageBytes.takeIf { it.isNotEmpty() } ?: generatedResults.first().bytes
                generatedResults.mapIndexed { index, generated ->
                    val title = if (request.workflowMode.isQwenStandardHumanCreator()) {
                        generated.title
                    } else if (generatedResults.size > 1) {
                        "${request.historyTitle(historyItems.size + index + 1)} - ${index + 1} of ${generatedResults.size}"
                    } else {
                        request.historyTitle(historyItems.size + 1)
                    }
                    context.saveHistoryResult(
                        generated.copy(
                            title = title,
                            modelFamily = request.modelFamily,
                            totalElapsedMs = (System.currentTimeMillis() - generationStartedAtMs).coerceAtLeast(0L),
                            promptText = request.prompt,
                            workflowLabel = request.modelFamily.workflowLabel(request.workflowMode),
                            modelDetails = request.resultModelDetails(),
                            generationSnapshot = encodeGenerationSnapshot(request),
                            comfyPromptId = prefs.getString("active_prompt_id", null)
                                .takeIf { generatedResults.size == 1 }
                        ),
                        comparisonImage
                    )
                }
            }
            if (screen != Screen.Result) result = storedResults.lastOrNull()
            historyItems.addAll(0, storedResults)
            if (prefs.contains("active_queue_item_id")) {
                prefs.edit().putBoolean("active_queue_completed", true).commit()
            }
            val resultToken = storedResults.lastOrNull()?.secureToken
            val wrappedKey = prefs.getString("active_secure_key", null)
            val requestId = prefs.getString("active_secure_request_id", null)
            if (!resultToken.isNullOrBlank() && !wrappedKey.isNullOrBlank() && !requestId.isNullOrBlank()) {
                runCatching {
                    val ackKey = TransportKeyProtection.unprotect(wrappedKey)
                    try {
                        ComfyApi.acknowledgeSecureVideoFrame(client, comfyAddress, requestId, resultToken, ackKey)
                    } finally {
                        ackKey.fill(0)
                    }
                }
            }
            pendingRemoteRecovery = false
            progressText = "Complete"
            progressValue = 1f
            context.updateComfyProgress("Complete", 1f)
            prefs.edit()
                .remove("active_prompt_id")
                .remove("active_image_path")
                .remove("active_pose_image_path")
                .remove("active_workflow_mode")
                .remove("active_model_family")
                .remove("active_prompt_text")
                .remove("active_workflow_label")
                .remove("active_model_details")
                .remove("active_result_title")
                .remove("active_status")
                .remove("active_progress")
                .remove("active_secure_request_id")
                .remove("active_secure_key")
                .remove("active_generation_started_at_ms")
                .remove("active_cancel_requested")
                .commit()
        } catch (cancelled: CancellationException) {
            if (abortFlag.get()) {
                pendingRemoteRecovery = false
                error = null
                progressText = "Generation cancelled"
                progressValue = null
                prefs.edit()
                    .remove("active_prompt_id").remove("active_image_path").remove("active_pose_image_path")
                    .remove("active_workflow_mode").remove("active_model_family").remove("active_prompt_text")
                    .remove("active_workflow_label").remove("active_model_details").remove("active_result_title")
                    .remove("active_status").remove("active_progress").remove("active_secure_request_id")
                    .remove("active_secure_key").remove("active_generation_started_at_ms")
                    .remove("active_cancel_requested").commit()
            } else {
                pendingRemoteRecovery = !prefs.getString("active_prompt_id", null).isNullOrBlank()
                throw cancelled
            }
        } catch (e: RemoteGenerationPendingException) {
            pendingRemoteRecovery = true
            generating = true
            error = null
            progressText = "Connection lost. ComfyUI is still running this job; reconnecting will recover it."
            progressValue = null
            prefs.edit()
                .putString("active_status", progressText)
                .putFloat("active_progress", -1f)
                .commit()
            context.updateComfyProgress(progressText, null)
        } catch (e: Exception) {
            if (abortFlag.get() && !prefs.getString("active_prompt_id", null).isNullOrBlank()) {
                pendingRemoteRecovery = true
                progressText = "Waiting for ComfyUI to confirm cancellation..."
                return
            }
            if (shouldRetryGenerationRecovery(
                    hasActivePrompt = !prefs.getString("active_prompt_id", null).isNullOrBlank(),
                    abortRequested = abortFlag.get(),
                    failure = e
                )) {
                pendingRemoteRecovery = true
                generating = true
                error = null
                progressText = "Connection interrupted. Keeping this ComfyUI job and retrying recovery."
                progressValue = null
                prefs.edit().putString("active_status", progressText).putFloat("active_progress", -1f).commit()
                context.updateComfyProgress(progressText, null)
                return
            }
            pendingRemoteRecovery = false
            val userCancelled = abortFlag.get()
            error = if (userCancelled) null else e.message ?: "Generation failed."
            if (userCancelled) progressText = "Generation cancelled"
            prefs.edit()
                .remove("active_prompt_id")
                .remove("active_image_path")
                .remove("active_pose_image_path")
                .remove("active_workflow_mode")
                .remove("active_model_family")
                .remove("active_prompt_text")
                .remove("active_workflow_label")
                .remove("active_model_details")
                .remove("active_result_title")
                .remove("active_generation_snapshot")
                .remove("active_secure_request_id")
                .remove("active_secure_key")
                .remove("active_generation_started_at_ms")
                .remove("active_cancel_requested")
                .remove("active_status")
                .remove("active_progress")
                .commit()
            context.updateComfyProgress(if (userCancelled) "Generation cancelled" else "Generation failed: ${error}", null)
        } finally {
            if (!pendingRemoteRecovery) {
                generating = false
                if (queueItems.isEmpty()) context.stopComfyKeepAlive()
            }
        }
    }

    runVideoRequest = { request ->
        val referenceFile = File(request.imagePath)
        val sourceVideo = request.videoPath?.let(::File)
        if (!referenceFile.isFile || sourceVideo == null || !sourceVideo.isFile) {
            throw IOException("Choose both a replacement-person image and a source video.")
        }
        context.startComfyKeepAlive("Preparing encrypted video...", 0f)
        prefs.edit()
            .putString("active_generation_snapshot", encodeGenerationSnapshot(request))
            .putString("active_model_family", request.modelFamily.name)
            .putString("active_workflow_mode", request.workflowMode.name)
            .putString("active_prompt_text", request.prompt)
            .putString("active_workflow_label", request.modelFamily.workflowLabel(request.workflowMode))
            .putString("active_model_details", request.resultModelDetails())
            .commit()
        generating = true
        abortFlag.set(false)
        error = null
        progressText = "Preparing silent video clip..."
        progressValue = 0f
        try {
            val referenceBytes = withContext(Dispatchers.IO) { referenceFile.readBytes() }
            val silentClip = withContext(Dispatchers.IO) {
                context.createSilentVideoClip(sourceVideo, request.videoTrimStartMs, 2_750L)
            }
            val videoBytes = withContext(Dispatchers.IO) { silentClip.readBytes() }
            silentClip.delete()
            val onPromptId: (String, String, ByteArray) -> Unit = { promptId, requestId, key ->
                prefs.edit()
                    .putString("active_prompt_id", promptId)
                    .putString("last_prompt_id", promptId)
                    .putString("active_secure_request_id", requestId)
                    .putString("active_secure_key", TransportKeyProtection.protect(key))
                    .putString("active_image_path", request.imagePath)
                    .putString("active_video_path", request.videoPath)
                    .putString("active_generation_snapshot", encodeGenerationSnapshot(request))
                    .putString("active_model_family", request.modelFamily.name)
                    .putString("active_prompt_text", request.prompt)
                    .putString("active_workflow_label", request.modelFamily.workflowLabel(request.workflowMode))
                    .putString("active_model_details", request.resultModelDetails())
                    .putString("active_media_type", "video")
                    .putLong("active_video_trim_start_ms", request.videoTrimStartMs)
                    .putString("active_workflow_mode", request.workflowMode.name)
                    .putString("active_status", "Queued video in ComfyUI")
                    .commit()
                context.updateComfyProgress("Queued video in ComfyUI", progressValue)
            }
            val generated = ComfyApi.generateVideo(
                client = client,
                address = comfyAddress,
                referenceImageBytes = referenceBytes,
                silentVideoBytes = videoBytes,
                request = request,
                onPromptId = onPromptId,
                shouldAbort = { abortFlag.get() },
                onProgress = { text, value ->
                    progressText = text
                    progressValue = value
                    context.updateComfyProgress(text, value)
                }
            )
            val stored = withContext(Dispatchers.IO) {
                val saved = context.saveHistoryResult(
                    generated.copy(
                        title = request.historyTitle(historyItems.size + 1),
                        modelFamily = request.modelFamily,
                        promptText = request.prompt,
                        workflowLabel = request.modelFamily.workflowLabel(request.workflowMode),
                        modelDetails = "${request.modelFamily.label} · ${request.videoEngine.label} · ${request.videoTrimStartMs} ms trim",
                        generationSnapshot = encodeGenerationSnapshot(request),
                        comfyPromptId = prefs.getString("active_prompt_id", null)
                    ),
                    referenceBytes
                )
                if (request.videoPreserveAudio) {
                    saved.videoPath?.let { context.remuxOriginalAudio(File(it), sourceVideo, request.videoTrimStartMs, 2_750L) }
                }
                saved
            }
            result = stored
            historyItems.add(0, stored)
            resultReturnScreen = Screen.Main
            screen = Screen.Result
            pendingRemoteRecovery = false
            progressText = "Complete"
            progressValue = 1f
            context.updateComfyProgress("Complete", 1f)
            clearActiveGeneration(prefs)
        } catch (errorValue: RemoteGenerationPendingException) {
            pendingRemoteRecovery = true
            progressText = "Connection lost. ComfyUI is still running this video job; reconnecting will recover it."
            progressValue = null
            prefs.edit().putString("active_status", progressText).putFloat("active_progress", -1f).commit()
            context.updateComfyProgress(progressText, null)
        } catch (errorValue: Exception) {
            pendingRemoteRecovery = false
            error = errorValue.message ?: "Video generation failed."
            clearActiveGeneration(prefs)
            context.updateComfyProgress("Video generation failed: $error", null)
        } finally {
            if (!pendingRemoteRecovery) {
                generating = false
                context.stopComfyKeepAlive()
            }
        }
    }

    suspend fun recoverActiveGeneration(
        promptId: String,
        requestId: String,
        transportKey: ByteArray,
        imagePath: String,
        comparisonImagePath: String?,
        startedAtMs: Long?
    ) {
        val sourceFile = imagePath.takeIf(String::isNotBlank)?.let(::File)
        context.startComfyKeepAlive("Recovering ComfyUI job...", null)
        generating = true
        error = null
        progressText = "Recovering ComfyUI job..."
        progressValue = null
        try {
            val imageBytes = withContext(Dispatchers.IO) {
                comparisonImagePath
                    ?.let(::File)
                    ?.takeIf { it.exists() && it.length() > 0L }
                    ?.readBytes()
                    ?: sourceFile?.takeIf { it.isFile && it.length() > 0L }?.readBytes()
                    ?: ByteArray(0)
            }
            val recovered = ComfyApi.recoverResult(
                client = client,
                address = comfyAddress,
                promptId = promptId,
                requestId = requestId,
                transportKey = transportKey,
                imageBytes = imageBytes,
                startedAtMs = startedAtMs,
                repeatableResult = true,
                onProgress = { text, value ->
                    progressText = text
                    progressValue = value
                    context.updateComfyProgress(text, value)
                }
            )
            val storedResult = withContext(Dispatchers.IO) {
                context.saveHistoryResult(
                    recovered.copy(
                        title = prefs.getString("active_result_title", "Generation ${historyItems.size + 1}")
                            ?: "Generation ${historyItems.size + 1}",
                        modelFamily = prefs.getString("active_model_family", null)?.let {
                            runCatching { ModelFamily.valueOf(it) }.getOrNull()
                        },
                        promptText = prefs.getString("active_prompt_text", null),
                        workflowLabel = prefs.getString("active_workflow_label", null),
                        modelDetails = prefs.getString("active_model_details", null),
                        generationSnapshot = prefs.getString("active_generation_snapshot", null),
                        comfyPromptId = promptId
                    ),
                    imageBytes.takeIf { it.isNotEmpty() } ?: recovered.bytes
                )
            }
            val wrappedKey = prefs.getString("active_secure_key", null)
            val token = storedResult.secureToken
            if (!wrappedKey.isNullOrBlank() && !token.isNullOrBlank()) {
                runCatching {
                    val ackKey = TransportKeyProtection.unprotect(wrappedKey)
                    try {
                        ComfyApi.acknowledgeSecureVideoFrame(client, comfyAddress, requestId, token, ackKey)
                    } finally {
                        ackKey.fill(0)
                    }
                }
            }
            if (screen != Screen.Result) result = storedResult
            historyItems.add(0, storedResult)
            val recoveredQueueId = prefs.getLong("active_queue_item_id", -1L)
            if (recoveredQueueId >= 0L) {
                val remaining = queueItems.filterNot { it.id == recoveredQueueId }
                persistQueueSnapshot(context, remaining)
                queueItems.removeAll { it.id == recoveredQueueId }
            }
            pendingRemoteRecovery = false
            resumeQueuedWork = true
            prefs.edit()
                .remove("active_prompt_id")
                .remove("active_image_path")
                .remove("active_pose_image_path")
                .remove("active_workflow_mode")
                .remove("active_model_family")
                .remove("active_prompt_text")
                .remove("active_workflow_label")
                .remove("active_model_details")
                .remove("active_result_title")
                .remove("active_status")
                .remove("active_progress")
                .remove("active_secure_request_id")
                .remove("active_secure_key")
                .remove("active_generation_started_at_ms")
                .remove("active_cancel_requested")
                .remove("active_queue_item_id")
                .remove("active_queue_completed")
                .commit()
            progressText = "Complete"
            progressValue = 1f
        } catch (cancelled: CancellationException) {
            if (abortFlag.get()) {
                pendingRemoteRecovery = false
                generating = false
                error = null
                progressText = "Generation cancelled"
                progressValue = null
                prefs.edit()
                    .remove("active_prompt_id").remove("active_image_path").remove("active_pose_image_path")
                    .remove("active_workflow_mode").remove("active_model_family").remove("active_prompt_text")
                    .remove("active_workflow_label").remove("active_model_details").remove("active_result_title")
                    .remove("active_status").remove("active_progress").remove("active_secure_request_id")
                    .remove("active_secure_key").remove("active_generation_started_at_ms")
                    .remove("active_cancel_requested").commit()
                context.stopComfyKeepAlive()
            } else {
                // Connectivity changes cancel this effect; retain the same prompt for retry.
                pendingRemoteRecovery = true
                throw cancelled
            }
        } catch (e: RemoteGenerationPendingException) {
            pendingRemoteRecovery = true
            generating = true
            error = null
            progressText = "Connection lost. ComfyUI is still running this job; reconnecting will recover it."
            progressValue = null
            prefs.edit()
                .putString("active_status", progressText)
                .putFloat("active_progress", -1f)
                .commit()
            context.updateComfyProgress(progressText, null)
        } catch (e: Exception) {
            if (shouldRetryGenerationRecovery(
                    hasActivePrompt = !prefs.getString("active_prompt_id", null).isNullOrBlank(),
                    abortRequested = abortFlag.get(),
                    failure = e
                )) {
                pendingRemoteRecovery = true
                generating = true
                error = null
                progressText = "Connection interrupted. Keeping this ComfyUI job and retrying recovery."
                progressValue = null
                prefs.edit().putString("active_status", progressText).putFloat("active_progress", -1f).commit()
                context.updateComfyProgress(progressText, null)
                return
            }
            pendingRemoteRecovery = false
            error = e.message ?: "Could not recover generation."
            prefs.edit()
                .remove("active_prompt_id")
                .remove("active_image_path")
                .remove("active_pose_image_path")
                .remove("active_secure_request_id")
                .remove("active_secure_key")
                .remove("active_generation_started_at_ms")
                .remove("active_cancel_requested")
                .remove("active_status")
                .remove("active_progress")
                .commit()
        } finally {
            if (!pendingRemoteRecovery) {
                generating = false
                context.stopComfyKeepAlive()
            }
        }
    }

    suspend fun drainQueue(showResultWhenDone: Boolean) {
        if (queueDraining) return
        queueDraining = true
        try {
            while (queueItems.isNotEmpty() && !abortFlag.get() && !pendingRemoteRecovery) {
                val health = ComfyApi.health(client, comfyAddress)
                if (!health.connected) {
                    generating = true
                    progressText = "Waiting for ComfyUI connection; queued jobs are retained."
                    context.updateComfyProgress(progressText, null)
                    delay(5_000)
                    continue
                }
                if (abortFlag.get() || pendingRemoteRecovery) break
                val nextItem = queueItems.firstOrNull() ?: break
                prefs.edit().putLong("active_queue_item_id", nextItem.id).remove("active_queue_completed").commit()
                runRequest(nextItem.request)
                if (pendingRemoteRecovery) break
                if (abortFlag.get()) {
                    val remaining = queueItems.filterNot { it.id == nextItem.id }
                    try {
                        persistQueueSnapshot(context, remaining)
                        queueItems.removeAll { it.id == nextItem.id }
                    } catch (failure: IOException) {
                        error = failure.message
                    }
                    prefs.edit().remove("active_queue_item_id").remove("active_queue_completed").commit()
                    break
                }
                if (error != null) {
                    prefs.edit().remove("active_queue_item_id").remove("active_queue_completed").commit()
                    break
                }
                val remaining = queueItems.filterNot { it.id == nextItem.id }
                try {
                    persistQueueSnapshot(context, remaining)
                    queueItems.removeAll { it.id == nextItem.id }
                } catch (failure: IOException) {
                    error = failure.message
                    prefs.edit().remove("active_queue_item_id").remove("active_queue_completed").commit()
                    break
                }
                prefs.edit().remove("active_queue_item_id").remove("active_queue_completed").commit()
            }
            if (showResultWhenDone && queueItems.isEmpty() && !abortFlag.get() && !pendingRemoteRecovery && screen == Screen.Main && result != null && error == null) {
                resultReturnScreen = Screen.Main
                screen = Screen.Result
            }
        } finally {
            queueDraining = false
            if (!pendingRemoteRecovery) {
                generating = false
                context.stopComfyKeepAlive()
            }
        }
    }

    fun runQueue() {
        if (generating || pendingRemoteRecovery || queueDraining || queueItems.isEmpty()) return
        abortFlag.set(false)
        scope.launch {
            drainQueue(showResultWhenDone = true)
        }
    }

    LaunchedEffect(resumeQueuedWork, pendingRemoteRecovery, generating) {
        if (resumeQueuedWork && !pendingRemoteRecovery && !generating) {
            resumeQueuedWork = false
            if (queueItems.isNotEmpty()) scope.launch { drainQueue(showResultWhenDone = true) }
        }
    }

    suspend fun abortActiveGeneration() {
        if (cancellationInFlight || (!generating && !pendingRemoteRecovery)) return
        cancellationInFlight = true
        try {
        abortFlag.set(true)
        recoveryRetryAttempt = 0
        error = null
        progressText = "Cancelling generation..."
        progressValue = null
        prefs.edit().putBoolean("active_cancel_requested", true).putString("active_status", progressText).commit()
        while (prefs.getBoolean("active_cancel_requested", false)) {
            val activePrompt = prefs.getString("active_prompt_id", null)
            if (activePrompt.isNullOrBlank()) {
                if (generating) { delay(500); continue }
                clearActiveGeneration(prefs)
                val queueId = prefs.getLong("active_queue_item_id", -1L)
                if (queueId >= 0L) {
                    val remaining = queueItems.filterNot { it.id == queueId }
                    runCatching { persistQueueSnapshot(context, remaining) }
                        .onSuccess { queueItems.removeAll { it.id == queueId } }
                        .onFailure { error = "Cancelled on ComfyUI, but could not update the saved queue: ${it.message}" }
                }
                prefs.edit().remove("active_queue_item_id").remove("active_queue_completed").commit()
                prefs.edit().remove("active_cancel_requested").commit()
                break
            }
            pendingRemoteRecovery = true
            try {
                ComfyApi.cancelSpecificPrompt(client, comfyAddress, activePrompt)
                if (ComfyApi.promptIsQueued(client, comfyAddress, activePrompt)) {
                    delay(1500)
                    continue
                }
                val requestId = prefs.getString("active_secure_request_id", null)
                val wrappedKey = prefs.getString("active_secure_key", null)
                if (!requestId.isNullOrBlank() && !wrappedKey.isNullOrBlank()) {
                    val key = TransportKeyProtection.unprotect(wrappedKey)
                    try { ComfyApi.discardSecureVideoChild(client, comfyAddress, requestId, key) }
                    finally { key.fill(0) }
                }
                clearActiveGeneration(prefs)
                val queueId = prefs.getLong("active_queue_item_id", -1L)
                if (queueId >= 0L) {
                    val remaining = queueItems.filterNot { it.id == queueId }
                    runCatching { persistQueueSnapshot(context, remaining) }
                        .onSuccess { queueItems.removeAll { it.id == queueId } }
                        .onFailure { error = "Cancelled on ComfyUI, but could not update the saved queue: ${it.message}" }
                }
                prefs.edit().remove("active_queue_item_id").remove("active_queue_completed").commit()
                prefs.edit().remove("active_cancel_requested").commit()
                pendingRemoteRecovery = false
                generating = false
                context.stopComfyKeepAlive()
                break
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                progressText = "Waiting to reconnect and cancel the active job."
                context.updateComfyProgress(progressText, null)
                delay(5_000)
            }
        }
        progressText = "Generation cancelled"
        resumeQueuedWork = queueItems.isNotEmpty()
        } finally {
            cancellationInFlight = false
        }
    }

    LaunchedEffect(comfyAddress) {
        while (true) {
            refreshConnection()
            delay(CONNECTION_POLL_INTERVAL_MS)
        }
    }

    LaunchedEffect(modelFamily, workflowMode) {
        val updated = recentWorkflowKeysAfterSelection(recentWorkflowKeys, modelFamily, workflowMode)
        if (updated != recentWorkflowKeys) {
            recentWorkflowKeys = updated
            prefs.edit().putString("recent_workflow_choices", updated.joinToString("|")).apply()
        }
    }

    LaunchedEffect(connected, comfyAddress) {
        if (!connected) {
            ModelFamily.entries.forEach { modelReadiness[it] = "Not connected" }
        } else {
            ModelFamily.entries.forEach { family ->
                modelReadiness[family] = "Checking..."
                modelReadiness[family] = ComfyApi.modelReadiness(client, comfyAddress, family)
            }
        }
    }

    LaunchedEffect(Unit) {
        if (prefs.getBoolean("active_queue_completed", false)) {
            val completedQueueId = prefs.getLong("active_queue_item_id", -1L)
            if (completedQueueId >= 0L) {
                val remaining = queueItems.filterNot { it.id == completedQueueId }
                runCatching { persistQueueSnapshot(context, remaining) }
                    .onSuccess { queueItems.removeAll { it.id == completedQueueId } }
                    .onFailure { error = "Finished result is saved, but the queue could not be updated: ${it.message}" }
            }
            if (error == null) prefs.edit().remove("active_queue_item_id").remove("active_queue_completed").commit()
        }
        if (prefs.getBoolean("active_cancel_requested", false)) {
            abortFlag.set(true)
            generating = true
            pendingRemoteRecovery = true
            scope.launch {
                runCatching { abortActiveGeneration() }.onFailure { failure ->
                    if (failure !is CancellationException) error = "Cancel failed: ${failure.message ?: "unknown error"}"
                }
            }
            return@LaunchedEffect
        }
        val activePromptId = prefs.getString("active_prompt_id", null)
        val activeRequestId = prefs.getString("active_secure_request_id", null)
        val wrappedTransportKey = prefs.getString("active_secure_key", null)
        val activeImagePath = prefs.getString("active_image_path", null)
        val activePoseImagePath = prefs.getString("active_pose_image_path", null)
        if (!activePromptId.isNullOrBlank() && !activeRequestId.isNullOrBlank() && !wrappedTransportKey.isNullOrBlank() && activeImagePath != null) {
            val transportKey = runCatching { TransportKeyProtection.unprotect(wrappedTransportKey) }.getOrNull()
            if (transportKey?.size == 32) {
                pendingRemoteRecovery = true
                transportKey.fill(0)
            } else {
                error = "Secure recovery key is unavailable. The existing job cannot be recovered without plaintext fallback."
            }
        } else if (!activeImagePath.isNullOrBlank()) {
            progressText = prefs.getString("active_status", "ComfyUI may still be running. Tap Generate only if you want a new run.") ?: ""
            error = "Secure recovery state is incomplete. The existing job cannot be recovered without plaintext fallback."
        }
        if (!pendingRemoteRecovery && queueItems.isNotEmpty()) resumeQueuedWork = true
    }

    LaunchedEffect(connected, pendingRemoteRecovery, comfyAddress, recoveryRetryAttempt) {
        if (!connected || !pendingRemoteRecovery || prefs.getBoolean("active_cancel_requested", false)) return@LaunchedEffect
        val promptId = prefs.getString("active_prompt_id", null)
        val requestId = prefs.getString("active_secure_request_id", null)
        val wrappedKey = prefs.getString("active_secure_key", null)
        val imagePath = prefs.getString("active_image_path", null)
        val posePath = prefs.getString("active_pose_image_path", null)
        val transportKey = wrappedKey?.let { runCatching { TransportKeyProtection.unprotect(it) }.getOrNull() }
        if (promptId.isNullOrBlank() || requestId.isNullOrBlank() || imagePath == null || transportKey?.size != 32) {
            pendingRemoteRecovery = false
            return@LaunchedEffect
        }
        recoverActiveGeneration(
            promptId,
            requestId,
            transportKey,
            imagePath,
            posePath,
            prefs.getLong("active_generation_started_at_ms", 0L).takeIf { it > 0L }
        )
        if (!pendingRemoteRecovery || error != null) {
            pendingRemoteRecovery = false
            recoveryRetryAttempt = 0
        } else if (pendingRemoteRecovery) {
            // The previous effect made only one recovery request. If it timed
            // out while ComfyUI remained reachable, the keys stayed unchanged
            // and recovery never ran again. Retry the same prompt securely;
            // never submit a second generation.
            val backoffMs = (2_000L shl recoveryRetryAttempt.coerceIn(0, 4)).coerceAtMost(30_000L)
            progressText = "ComfyUI job is still pending. Retrying recovery in ${backoffMs / 1000}s…"
            prefs.edit().putString("active_status", progressText).commit()
            delay(backoffMs)
            if (pendingRemoteRecovery) recoveryRetryAttempt = (recoveryRetryAttempt + 1).coerceAtMost(4)
        }
    }

    suspend fun adoptControllerAddress(status: ComfyControllerStatus) {
        val candidate = status.comfyUiAddress ?: return
        val candidateClient = ComfyApi.clientForAddress(context, client, candidate)
        val health = ComfyApi.health(candidateClient, candidate)
        if (!health.connected) {
            if (status.comfyUi == "running") {
                controllerStatus = "ComfyUI is running, but its secure connection failed: ${health.message}"
            }
            return
        }
        comfyAddress = candidate
        client = candidateClient
        prefs.edit().putString("comfy_address", candidate).apply()
        connected = true
        lastHealthyAt = System.currentTimeMillis()
        connectionMessage = "Secure ComfyUI connection available."
        controllerStatus = "Laptop linked: ${ComfyApi.displayAddress(candidate)}"
    }

    val onControllerAction: (String) -> Unit = { action ->
        if (!controllerBusy) {
            controllerBusy = true
            scope.launch {
                try {
                    var status = withContext(Dispatchers.IO) {
                        ComfyRemoteController.request(controllerClient, controllerAddress, controllerToken, action)
                    }
                    persistComfyControllerSettings(prefs, controllerAddress, controllerToken)
                    controllerComfyState = status.comfyUi
                    controllerStatus = status.message
                    if (action != "stop") adoptControllerAddress(status)
                    if (action == "start" || action == "stop") {
                        controllerStatus = if (action == "start") "Starting ComfyUI..." else "Stopping ComfyUI..."
                        val target = if (action == "start") "running" else "stopped"
                        var reachedTarget = status.comfyUi == target
                        var attempts = if (action == "start") 90 else 30
                        while (!reachedTarget && attempts-- > 0) {
                            delay(2_000L)
                            status = withContext(Dispatchers.IO) {
                                ComfyRemoteController.request(controllerClient, controllerAddress, controllerToken, "status")
                            }
                            controllerComfyState = status.comfyUi
                            controllerStatus = status.message
                            adoptControllerAddress(status)
                            reachedTarget = status.comfyUi == target
                        }
                        if (!reachedTarget) {
                            controllerStatus = if (action == "start") {
                                "Still starting or failed. Check the laptop controller log."
                            } else "ComfyUI has not stopped yet. Check its process on the laptop."
                        } else if (action == "start") {
                            lastHealthyAt = 0L
                            connected = false
                            refreshConnection()
                        }
                    }
                } catch (e: Exception) {
                    controllerStatus = e.message ?: "Remote ComfyUI control failed."
                } finally {
                    controllerBusy = false
                }
            }
        }
    }
    LaunchedEffect(screen) {
        if (screen == Screen.Settings && controllerToken.isNotBlank()) onControllerAction("status")
    }

    when (screen) {
        Screen.Home -> ModelHomeScreen(
            selected = modelFamily,
            readiness = modelReadiness,
            onSelect = { family ->
                modelFamily = family
                val mode = family.defaultWorkflow()
                val key = workspaceStateKey(family, mode)
                workflowMode = mode
                val familyDefaultPrompt = defaultPromptFor(family, mode)
                prompt = prefs.getString("${key}_prompt", familyDefaultPrompt) ?: familyDefaultPrompt
                negative = prefs.getString("${key}_negative", "") ?: ""
                qwenPerformanceProfile = runCatching {
                    QwenPerformanceProfile.valueOf(prefs.getString("${key}_qwen_profile", family.defaultQwenProfile().name).orEmpty())
                }.getOrDefault(family.defaultQwenProfile())
                qwen21CacheMode = runCatching {
                    Qwen21CacheMode.valueOf(prefs.getString("${key}_qwen21_cache", Qwen21CacheMode.AutoInt8.name).orEmpty())
                }.getOrDefault(Qwen21CacheMode.AutoInt8)
                steps = prefs.getInt("${key}_steps", family.defaultStepsFor(mode))
                cfg = prefs.getFloat("${key}_cfg", family.defaultCfgFor(mode))
                denoise = prefs.getFloat("${key}_denoise", mode.defaultDenoise)
                selectedImagePath = prefs.getString("${key}_image_path", null)
                poseImagePath = prefs.getString("${key}_secondary_image_path", null)
                preview = selectedImagePath?.let { decodePreview(File(it)) }
                posePreview = poseImagePath?.let { decodePreview(File(it)) }
                prefs.edit().putString("model_family", family.name).putString("workflow_mode", mode.name).apply()
                screen = Screen.Main
            },
            onQueue = { screen = Screen.Queue },
            onHistory = { screen = Screen.History }
        )
        Screen.PoseEditor -> PoseStudioEditorScreen(
            comfyAddress = comfyAddress,
            poseJson = poseStudioState,
            onApply = poseStudioActions::apply,
            onBack = { screen = Screen.Main }
        )
        Screen.Main -> if (workflowMode == WorkflowMode.Qwen21VideoEdit) {
            QwenVideoEditScreen(
                connected = connected, connectionMessage = connectionMessage,
                videoPoster = qwenVideoPoster, durationMs = qwenVideoDurationMs,
                referencePreview = qwenVideoReference, mode = qwenVideoMode,
                trimStartMs = qwenVideoTrimMs, prompt = qwenVideoPrompt,
                preview = qwenVideoPreview, stage = qwenVideoStage,
                fastSteps = qwenVideoFastSteps,
                status = qwenVideoStatus, progress = qwenVideoProgress, error = error,
                silentResultAvailable = qwenVideoSilentPath != null,
                onRetryAudio = {
                    runCatching {
                        val job = VideoJobStore.read(context.filesDir) ?: error("No saved video job is available.")
                        job.put("intent", "render").put("videoState", VideoJobState.Encoding.name)
                            .put("audioRestoreFailed", false).put("status", "Retrying audio restoration")
                        VideoJobStore.write(context.filesDir, job)
                        prefs.edit().putString("qwen_video_job", job.toString())
                            .putString("qwen_video_stage", "encoding").commit()
                        context.startForegroundService(Intent(context, ComfyKeepAliveService::class.java).apply {
                            action = ComfyKeepAliveService.ACTION_QWEN_VIDEO
                        })
                    }.onFailure { error = "Could not retry audio restoration: ${it.message}" }
                },
                onSaveSilent = {
                    val path = qwenVideoSilentPath
                    if (path == null || !context.saveVideoToGallery(File(path))) error = "Could not save the silent video."
                },
                onMode = {
                    val currentPrefix = "qwen_video_${qwenVideoMode.name}"
                    prefs.edit().putString("${currentPrefix}_path", qwenVideoPath)
                        .putString("${currentPrefix}_reference", qwenVideoReferencePath)
                        .putLong("${currentPrefix}_trim", qwenVideoTrimMs)
                        .putString("${currentPrefix}_prompt", qwenVideoPrompt).commit()
                    val nextPrefix = "qwen_video_${it.name}"
                    qwenVideoPath = prefs.getString("${nextPrefix}_path", null)
                    qwenVideoDurationMs = qwenVideoPath?.let { path -> readVideoDurationMs(File(path)) } ?: 0L
                    qwenVideoPoster = qwenVideoPath?.let { path -> decodeVideoPoster(File(path)) }
                    qwenVideoReferencePath = prefs.getString("${nextPrefix}_reference", null)
                    qwenVideoReference = qwenVideoReferencePath?.let { path -> decodePreview(File(path)) }
                    qwenVideoTrimMs = prefs.getLong("${nextPrefix}_trim", 0L)
                    qwenVideoPrompt = prefs.getString("${nextPrefix}_prompt", "") ?: ""
                    qwenVideoMode = it
                    qwenVideoPreview = null
                    qwenVideoStage = "idle"
                    prefs.edit().putString("qwen_video_mode", it.name)
                        .putString("qwen_video_path", qwenVideoPath)
                        .putString("qwen_video_reference_path", qwenVideoReferencePath)
                        .putLong("qwen_video_trim_ms", qwenVideoTrimMs)
                        .putString("qwen_video_prompt", qwenVideoPrompt)
                        .remove("qwen_video_preview_path")
                        .putString("qwen_video_stage", "idle").apply()
                },
                onFastSteps = {
                    if (!isQwenVideoBusyStage(qwenVideoStage)) {
                        qwenVideoFastSteps = it
                        qwenVideoPreview = null
                        qwenVideoStage = "idle"
                        prefs.edit().putBoolean("qwen_video_fast_steps", it).putString("qwen_video_stage", "idle").apply()
                    }
                },
                onReference = { uri ->
                    if (uri != null) scope.launch {
                        runCatching { withContext(Dispatchers.IO) { context.importGalleryImage(uri) } }
                            .onSuccess {
                                qwenVideoReferencePath = it.file.absolutePath
                                qwenVideoReference = it.preview
                                qwenVideoPreview = null
                                qwenVideoStage = "idle"
                                prefs.edit().putString("qwen_video_reference_path", it.file.absolutePath)
                                    .remove("qwen_video_preview_path").putString("qwen_video_stage", "idle").apply()
                            }.onFailure { error = "Could not import reference: ${it.message}" }
                    }
                },
                onClearReference = {
                    qwenVideoReferencePath = null
                    qwenVideoReference = null
                    qwenVideoPreview = null
                    qwenVideoStage = "idle"
                    prefs.edit().remove("qwen_video_reference_path").remove("qwen_video_preview_path")
                        .putString("qwen_video_stage", "idle").apply()
                },
                onVideo = { uri ->
                    if (uri != null) scope.launch {
                        runCatching { withContext(Dispatchers.IO) { context.importGalleryVideo(uri) } }
                            .onSuccess {
                                qwenVideoPath = it.file.absolutePath
                                qwenVideoPoster = it.poster
                                qwenVideoDurationMs = it.durationMs
                                qwenVideoTrimMs = 0L
                                qwenVideoPreview = null
                                qwenVideoStage = "idle"
                                prefs.edit().putString("qwen_video_path", it.file.absolutePath)
                                    .putLong("qwen_video_trim_ms", 0L).remove("qwen_video_preview_path")
                                    .putString("qwen_video_stage", "idle").apply()
                            }.onFailure { error = "Could not import video: ${it.message}" }
                    }
                },
                onTrim = {
                    qwenVideoTrimMs = it
                    qwenVideoPreview = null
                    qwenVideoStage = "idle"
                    prefs.edit().putLong("qwen_video_trim_ms", it).remove("qwen_video_preview_path")
                        .putString("qwen_video_stage", "idle").apply()
                },
                onPrompt = {
                    qwenVideoPrompt = it
                    qwenVideoPreview = null
                    qwenVideoStage = "idle"
                    prefs.edit().putString("qwen_video_prompt", it).remove("qwen_video_preview_path")
                        .putString("qwen_video_stage", "idle").apply()
                },
                onPreview = {
                    val source = qwenVideoPath
                    val savedStage = prefs.getString("qwen_video_stage", "")
                    if (savedStage in listOf("preview", "render", "pausing", "paused", "reconnecting", "encoding", "failed", "cancelling") ||
                        (savedStage == "ready" && qwenVideoPreview != null)) {
                        error = "Finish or cancel the current video job first."
                    } else if (source == null || (qwenVideoMode == QwenVideoMode.ReplacePerson && qwenVideoReferencePath == null)) {
                        error = "Choose a video and a person reference."
                    } else if (qwenVideoDurationMs < 2_000L) {
                        error = "Choose a video at least two seconds long."
                    } else if (qwenVideoMode == QwenVideoMode.EditAnything && qwenVideoPrompt.isBlank()) {
                        error = "Describe the video edit first."
                    } else {
                        qwenVideoPreview = null
                        result = null
                        val jobId = UUID.randomUUID().toString()
                        val job = JSONObject().put("video", source)
                            .put("reference", qwenVideoReferencePath ?: "")
                            .put("mode", qwenVideoMode.name).put("prompt", qwenVideoPrompt)
                            .put("trim", qwenVideoTrimMs)
                            .put("jobId", jobId).put("nextFrame", 0)
                            .put("pipelineVersion", 2)
                            .put("started", System.currentTimeMillis()).put("schemaVersion", VideoJobRecord.VERSION)
                            .put("fastSteps", qwenVideoFastSteps)
                            .put("seed", prefs.getLong("qwen_video_compare_seed", System.currentTimeMillis()))
                            .put("intent", "preview").put("videoState", VideoJobState.Previewing.name)
                            .put("serverAddress", prefs.getString("comfy_address", "127.0.0.1:8188") ?: "127.0.0.1:8188")
                            .put("preserveAudio", true)
                            .put("resultId", VideoJobRecord.stableResultId(jobId))
                            .put("temporalStrategy", QwenTemporalStrategy.Previous.name)
                        clearQwenVideoChild(prefs)
                        VideoJobStore.write(context.filesDir, job)
                        prefs.edit().putLong("qwen_video_compare_seed", job.getLong("seed"))
                            .putString("qwen_video_job", job.toString())
                            .remove("qwen_video_pending_ack").remove("qwen_video_preview_path")
                            .putString("qwen_video_stage", "preview").commit()
                        error = null
                        context.startForegroundService(Intent(context, ComfyKeepAliveService::class.java).apply {
                            action = ComfyKeepAliveService.ACTION_QWEN_VIDEO
                        })
                    }
                },
                onRender = {
                    if (prefs.getString("qwen_video_stage", "") in listOf("ready", "paused", "failed")) {
                        // The prior successful result remains in History, but
                        // must not be shown as the preview for this resumed job.
                        result = null
                        val resumeAllowed = runCatching {
                            val job = VideoJobStore.read(context.filesDir)
                                ?: JSONObject(prefs.getString("qwen_video_job", "") ?: "")
                            val jobMatchesSelection = job.optString("video") == qwenVideoPath.orEmpty() &&
                                job.optString("reference") == qwenVideoReferencePath.orEmpty() &&
                                job.optString("mode") == qwenVideoMode.name &&
                                job.optString("prompt") == qwenVideoPrompt &&
                                job.optLong("trim", -1L) == qwenVideoTrimMs &&
                                job.optBoolean("fastSteps", true) == qwenVideoFastSteps
                            if (!jobMatchesSelection) {
                                qwenVideoPreview = null
                                qwenVideoStage = "idle"
                                prefs.edit().remove("qwen_video_preview_path")
                                    .putString("qwen_video_stage", "idle").commit()
                                error = "This saved render belongs to different video settings. Preview the selected clip again before continuing."
                                return@runCatching false
                            }
                            result = null
                            job.put("intent", "render").put("videoState", VideoJobState.Rendering.name)
                            VideoJobStore.write(context.filesDir, job)
                            prefs.edit().putString("qwen_video_job", job.toString())
                                .putString("qwen_video_stage", "render").commit()
                            true
                        }.onFailure { error = "Could not resume video job: ${it.message}" }
                            .getOrDefault(false)
                        if (resumeAllowed) {
                            context.startForegroundService(Intent(context, ComfyKeepAliveService::class.java).apply {
                                action = ComfyKeepAliveService.ACTION_QWEN_VIDEO
                            })
                        }
                    }
                },
                onPause = { context.startService(Intent(context, ComfyKeepAliveService::class.java).apply { action = ComfyKeepAliveService.ACTION_QWEN_PAUSE }) },
                onCancel = { context.startService(Intent(context, ComfyKeepAliveService::class.java).apply { action = ComfyKeepAliveService.ACTION_QWEN_CANCEL }) },
                onSettings = { screen = Screen.Settings },
                onBack = { screen = Screen.Home }, onQueue = { screen = Screen.Queue },
                onHistory = { screen = Screen.History }
            )
        } else if (workflowMode == WorkflowMode.VideoPersonReplace) {
            VideoPersonReplaceScreen(
                connected = connected,
                connectionMessage = connectionMessage,
                referencePreview = preview,
                videoPoster = videoPoster,
                videoDurationMs = videoDurationMs,
                videoEngine = videoEngine,
                trimStartMs = videoTrimStartMs,
                prompt = prompt,
                generating = generating,
                progressText = progressText,
                progressValue = progressValue,
                error = error,
                imageLoading = imageLoading,
                videoLoading = videoLoading,
                onSettings = { screen = Screen.Settings },
                onReference = { uri ->
                    if (uri == null) return@VideoPersonReplaceScreen
                    imageLoading = true
                    scope.launch {
                        runCatching { withContext(Dispatchers.IO) { context.importGalleryImage(uri) } }
                            .onSuccess { imported ->
                                selectedImagePath = imported.file.absolutePath
                                preview = imported.preview
                                prefs.edit().putString("VideoPersonReplace_image_path", imported.file.absolutePath).apply()
                                error = null
                            }
                            .onFailure { error = "Could not import replacement photo: ${it.message}" }
                        imageLoading = false
                    }
                },
                onVideo = { uri ->
                    if (uri == null) return@VideoPersonReplaceScreen
                    videoLoading = true
                    scope.launch {
                        runCatching { withContext(Dispatchers.IO) { context.importGalleryVideo(uri) } }
                            .onSuccess { imported ->
                                selectedVideoPath = imported.file.absolutePath
                                videoPoster = imported.poster
                                videoDurationMs = imported.durationMs
                                videoTrimStartMs = 0L
                                prefs.edit().putString("VideoPersonReplace_video_path", imported.file.absolutePath).putLong("VideoPersonReplace_trim_start_ms", 0L).apply()
                                error = null
                            }
                            .onFailure { error = "Could not import source video: ${it.message}" }
                        videoLoading = false
                    }
                },
                onEngine = {
                    videoEngine = it
                    prefs.edit().putString("VideoPersonReplace_engine", it.name).apply()
                },
                onTrimStart = {
                    videoTrimStartMs = it
                    prefs.edit().putLong("VideoPersonReplace_trim_start_ms", it).apply()
                },
                onPrompt = {
                    prompt = it
                    prefs.edit().putString("VideoPersonReplace_prompt", it).apply()
                },
                onGenerate = {
                    val request = currentRequest()
                    if (request == null) {
                        error = "Choose a replacement-person image and a source video."
                    } else {
                        if (addCurrentToQueue()) runQueue()
                    }
                },
                onAbort = { scope.launch {
                    try { abortActiveGeneration() }
                    catch (cancelled: CancellationException) { throw cancelled }
                    catch (failure: Exception) { error = "Cancel failed: ${failure.message ?: "unknown error"}" }
                } },
                onBackToImages = {
                    workflowMode = WorkflowMode.FluxEdit
                    prefs.edit().putString("workflow_mode", workflowMode.name).apply()
                },
                onQueue = { screen = Screen.Queue },
                onHistory = { screen = Screen.History }
            )
        } else MainScreen(
            modelFamily = modelFamily,
            comfyAddress = comfyAddress,
            connected = connected,
            connectionMessage = connectionMessage,
            checking = checking,
            workflowMode = workflowMode,
            selectedUri = selectedUri,
            imageReady = selectedImagePath != null,
            preview = preview,
            poseImageReady = poseImagePath != null,
            posePreview = posePreview,
            characterSheetMode = characterSheetMode,
            characterSheetPreset = characterSheetPreset,
            characterSheetPanels = characterSheetPanels,
            characterSheetRenderStrategy = characterSheetRenderStrategy,
            characterSheetPanelSize = characterSheetPanelSize,
            poseUseFullReferencePhoto = poseUseFullReferencePhoto,
            qwen21PoseSkeletonEnabled = qwen21PoseSkeletonEnabled,
            poseFastRolesConfirmed = poseFastRolesConfirmed,
            expressionCopyHeadDirection = expressionCopyHeadDirection,
            physiqueTransferScope = physiqueTransferScope,
            physiquePromptOverride = physiquePromptOverride,
            humanCreatorName = humanCreatorName,
            qwen21ReferencePreviews = qwen21ReferencePreviews.toList(),
            qwen21ReferenceRoles = qwen21ReferenceRoles.toList(),
            qwen21ReferenceLoading = qwen21ReferenceLoading,
            sheetDesignerReferencePreviews = sheetDesignerReferencePreviews.toList(),
            sheetDesignerReferenceRoles = sheetDesignerReferenceRoles.toList(),
            sheetDesignerViews = sheetDesignerViews.toList(),
            sheetDesignerBodyHeight = sheetDesignerBodyHeight,
            poseStudioReady = poseStudioState.isNotBlank(),
            qwen21Transparent = qwen21Transparent,
            qwen21Aspect = qwen21Aspect,
            prompt = prompt,
            negative = negative,
            steps = steps,
            cfg = cfg,
            megapixels = megapixels,
            denoise = denoise,
            seed = seed,
            lora1Enabled = lora1Enabled,
            selectedLora1 = selectedLora1,
            lora2Enabled = lora2Enabled,
            selectedLora2 = selectedLora2,
            loraChoices = loraChoices,
            lora1Strength = lora1Strength,
            lora2Strength = lora2Strength,
            qwenPerformanceProfile = qwenPerformanceProfile,
            qwen21CacheMode = qwen21CacheMode,
            qwenOptionalExtra1Enabled = qwenOptionalExtra1Enabled,
            qwenOptionalSelectedExtra1 = qwenOptionalSelectedExtra1,
            qwenOptionalExtra1Strength = qwenOptionalExtra1Strength,
            qwenOptionalExtra2Enabled = qwenOptionalExtra2Enabled,
            qwenOptionalSelectedExtra2 = qwenOptionalSelectedExtra2,
            qwenOptionalExtra2Strength = qwenOptionalExtra2Strength,
            advancedOpen = advancedOpen,
            generating = generating,
            imageLoading = imageLoading,
            poseImageLoading = poseImageLoading,
            progressText = progressText,
            progressValue = progressValue,
            queueSize = queueItems.size,
            error = error,
            onModels = { workflowChooserOpen = true },
            onSettings = { settingsReturnScreen = screen; screen = Screen.Settings },
            onUri = { uri ->
                selectedUri = null
                selectedImagePath = null
                prefs.edit().remove("selected_image_path").apply()
                preview = null
                error = null
                if (uri == null) return@MainScreen
                imageLoading = true
                scope.launch {
                    val imported = withContext(Dispatchers.IO) {
                        runCatching { context.importGalleryImage(uri) }
                    }
                    imageLoading = false
                    imported
                        .onSuccess { importedImage ->
                            selectedUri = uri
                            selectedImagePath = importedImage.file.absolutePath
                            prefs.edit()
                                .putString("selected_image_path", importedImage.file.absolutePath)
                                .putString("${workspaceStateKey(modelFamily, workflowMode)}_image_path", importedImage.file.absolutePath)
                                .apply()
                            preview = importedImage.preview
                            error = null
                        }
                        .onFailure { throwable ->
                            error = "Could not import image. Open it once in Gallery, then pick it again. ${throwable.message ?: ""}".trim()
                        }
                }
            },
            onPoseUri = { uri ->
                poseImagePath = null
                prefs.edit().remove("pose_image_path").apply()
                posePreview = null
                error = null
                if (uri == null) return@MainScreen
                poseImageLoading = true
                scope.launch {
                    val imported = withContext(Dispatchers.IO) {
                        runCatching { context.importGalleryImage(uri) }
                    }
                    poseImageLoading = false
                    imported
                        .onSuccess { importedImage ->
                            poseImagePath = importedImage.file.absolutePath
                            prefs.edit()
                                .putString("pose_image_path", importedImage.file.absolutePath)
                                .putString("${workspaceStateKey(modelFamily, workflowMode)}_secondary_image_path", importedImage.file.absolutePath)
                                .apply()
                            posePreview = importedImage.preview
                            error = null
                        }
                        .onFailure { throwable ->
                            error = "Could not import pose image. Open it once in Gallery, then pick it again. ${throwable.message ?: ""}".trim()
                        }
                }
            },
            onQwen21References = sheetDesignerActions::addReferences,
            onQwen21ReferenceRole = { index, role ->
                if (index in qwen21ReferenceRoles.indices) qwen21ReferenceRoles[index] = role
                prefs.edit().putStringList("QwenImage21_reference_roles", qwen21ReferenceRoles).apply()
            },
            onRemoveQwen21Reference = { index ->
                if (index in qwen21ReferencePaths.indices) {
                    qwen21ReferencePaths.removeAt(index)
                    qwen21ReferencePreviews.removeAt(index)
                    qwen21ReferenceRoles.removeAt(index)
                    prefs.edit().putStringList("QwenImage21_reference_paths", qwen21ReferencePaths)
                        .putStringList("QwenImage21_reference_roles", qwen21ReferenceRoles).apply()
                }
            },
            onSheetDesignerReferenceRole = sheetDesignerActions::setRole,
            onRemoveSheetDesignerReference = sheetDesignerActions::removeReference,
            onSheetDesignerView = sheetDesignerActions::setView,
            onSheetDesignerBodyHeight = sheetDesignerActions::setBodyHeight,
            onOpenPoseStudio = { json -> if (json == null) { discardRetainedPoseView(context); screen = Screen.PoseEditor } else poseStudioActions.apply(json) },
            onQwen21Transparent = { qwen21Transparent = it; prefs.edit().putBoolean("QwenImage21_transparent", it).apply() },
            onQwen21Aspect = { qwen21Aspect = it; prefs.edit().putString("QwenImage21_aspect", it.name).apply() },
            onPrompt = { prompt = it; prefs.edit().putString("${workspaceStateKey(modelFamily, workflowMode)}_prompt", it).apply() },
            onNegative = { negative = it; prefs.edit().putString("${workspaceStateKey(modelFamily, workflowMode)}_negative", it).apply() },
            onSteps = {
                steps = it
                val key = workspaceStateKey(modelFamily, workflowMode)
                prefs.edit()
                    .putInt("${key}_steps", it)
                    .putBoolean("${key}_qwen21_steps_user_set", modelFamily == ModelFamily.QwenImage21)
                    .apply()
            },
            onCfg = { cfg = it; prefs.edit().putFloat("${workspaceStateKey(modelFamily, workflowMode)}_cfg", it).apply() },
            onMegapixels = { megapixels = it; prefs.edit().putFloat("${workspaceStateKey(modelFamily, workflowMode)}_megapixels", it).apply() },
            onDenoise = { denoise = it; prefs.edit().putFloat("${workspaceStateKey(modelFamily, workflowMode)}_denoise", it).apply() },
            onSeed = { seed = it; prefs.edit().putString("${workspaceStateKey(modelFamily, workflowMode)}_seed", it).apply() },
            onLora1Enabled = {
                lora1Enabled = it
                prefs.edit().putBoolean("${workspaceStateKey(modelFamily, workflowMode)}_lora1_enabled", it).apply()
            },
            onSelectedLora1 = {
                selectedLora1 = it
                prefs.edit().putString("${workspaceStateKey(modelFamily, workflowMode)}_lora1_name", it).apply()
            },
            onLora2Enabled = {
                lora2Enabled = it
                prefs.edit().putBoolean("${workspaceStateKey(modelFamily, workflowMode)}_lora2_enabled", it).apply()
            },
            onSelectedLora2 = {
                selectedLora2 = it
                prefs.edit().putString("${workspaceStateKey(modelFamily, workflowMode)}_lora2_name", it).apply()
            },
            onRefreshLoras = {
                scope.launch {
                    val fetched = ComfyApi.fetchLoras(client, comfyAddress)
                    lastLoraRefreshAt = System.currentTimeMillis()
                    loraChoices = fetched
                    if (modelFamily == ModelFamily.QwenImage21 && fetched.isNotEmpty()) {
                        if (qwenOptionalSelectedExtra1 !in fetched) qwenOptionalSelectedExtra1 = fetched.first()
                        if (qwenOptionalSelectedExtra2 !in fetched) qwenOptionalSelectedExtra2 = fetched.getOrElse(1) { fetched.first() }
                    }
                }
            },
            onLora1Strength = {
                lora1Strength = it.coerceIn(0f, 1f)
                prefs.edit().putFloat("${workspaceStateKey(modelFamily, workflowMode)}_lora1_strength", lora1Strength).apply()
            },
            onLora2Strength = {
                lora2Strength = it.coerceIn(0f, 1f)
                prefs.edit().putFloat("${workspaceStateKey(modelFamily, workflowMode)}_lora2_strength", lora2Strength).apply()
            },
            onQwenPerformanceProfile = { profile ->
                qwenPerformanceProfile = profile
                val key = workspaceStateKey(modelFamily, workflowMode)
                if (profile != QwenPerformanceProfile.Custom) {
                    steps = profile.effectiveSteps(modelFamily, steps)
                    cfg = 1f
                } else if (modelFamily == ModelFamily.QwenImage21 && !prefs.getBoolean("${key}_qwen21_steps_user_set", false)) {
                    steps = 25
                    cfg = 1f
                }
                prefs.edit()
                    .putString("${key}_qwen_profile", profile.name)
                    .putInt("${key}_steps", steps)
                    .putFloat("${key}_cfg", cfg)
                    .apply()
            },
            onQwen21CacheMode = { mode ->
                qwen21CacheMode = mode
                prefs.edit().putString("${workspaceStateKey(modelFamily, workflowMode)}_qwen21_cache", mode.name).apply()
            },
            onQwenOptionalExtra1Enabled = {
                qwenOptionalExtra1Enabled = it
                if (it && qwenOptionalExtra1Strength <= 0f) qwenOptionalExtra1Strength = 1f
                prefs.edit()
                    .putBoolean("${workspaceStateKey(modelFamily, workflowMode)}_extra1_enabled", it)
                    .putFloat("${workspaceStateKey(modelFamily, workflowMode)}_extra1_strength", qwenOptionalExtra1Strength)
                    .apply()
            },
            onQwenOptionalSelectedExtra1 = {
                qwenOptionalSelectedExtra1 = it
                prefs.edit().putString("${workspaceStateKey(modelFamily, workflowMode)}_extra1_lora", it).apply()
            },
            onQwenOptionalExtra1Strength = {
                qwenOptionalExtra1Strength = it.coerceIn(0f, 1f)
                prefs.edit().putFloat("${workspaceStateKey(modelFamily, workflowMode)}_extra1_strength", qwenOptionalExtra1Strength).apply()
            },
            onQwenOptionalExtra2Enabled = {
                qwenOptionalExtra2Enabled = it
                if (it && qwenOptionalExtra2Strength <= 0f) qwenOptionalExtra2Strength = 1f
                prefs.edit()
                    .putBoolean("${workspaceStateKey(modelFamily, workflowMode)}_extra2_enabled", it)
                    .putFloat("${workspaceStateKey(modelFamily, workflowMode)}_extra2_strength", qwenOptionalExtra2Strength)
                    .apply()
            },
            onQwenOptionalSelectedExtra2 = {
                qwenOptionalSelectedExtra2 = it
                prefs.edit().putString("${workspaceStateKey(modelFamily, workflowMode)}_extra2_lora", it).apply()
            },
            onQwenOptionalExtra2Strength = {
                qwenOptionalExtra2Strength = it.coerceIn(0f, 1f)
                prefs.edit().putFloat("${workspaceStateKey(modelFamily, workflowMode)}_extra2_strength", qwenOptionalExtra2Strength).apply()
            },
            onCharacterSheetMode = {
                characterSheetMode = it
                prefs.edit().putString("CharacterSheet_mode", it.name).apply()
            },
            onCharacterSheetRenderStrategy = {
                characterSheetRenderStrategy = it
                prefs.edit().putString("CharacterSheet_render_strategy", it.name).apply()
            },
            onCharacterSheetPanelSize = {
                characterSheetPanelSize = it
                prefs.edit().putString("CharacterSheet_panel_size", it.name).apply()
            },
            onPoseUseFullReferencePhoto = {
                poseUseFullReferencePhoto = it
                prefs.edit().putBoolean("${workspaceStateKey(modelFamily, workflowMode)}_use_full_reference_photo", it).apply()
            },
            onQwen21PoseSkeletonEnabled = {
                qwen21PoseSkeletonEnabled = it
                prefs.edit().putBoolean("${workspaceStateKey(modelFamily, workflowMode)}_pose_skeleton_enabled", it).apply()
            },
            onConfirmPoseFastRoles = { showPoseFastRoleConfirmation = true },
            onExpressionCopyHeadDirection = {
                expressionCopyHeadDirection = it
                prefs.edit().putBoolean("${workspaceStateKey(modelFamily, workflowMode)}_copy_head_direction", it).apply()
            },
            onPhysiqueTransferScope = {
                physiqueTransferScope = it
                prefs.edit().putString("${workspaceStateKey(modelFamily, workflowMode)}_physique_scope", it.name).apply()
            },
            onPhysiquePromptOverride = {
                physiquePromptOverride = it
                prefs.edit()
                    .putString("${workspaceStateKey(modelFamily, workflowMode)}_full_prompt", it)
                    .apply()
            },
            onHumanCreatorName = {
                humanCreatorName = it
                prefs.edit().putString("${workspaceStateKey(modelFamily, workflowMode)}_person_name", it).apply()
            },
            onCharacterSheetPreset = { preset ->
                characterSheetPreset = preset
                characterSheetPanels = preset.panels
                val editor = prefs.edit().putString("CharacterSheet_preset", preset.name)
                preset.panels.forEachIndexed { index, value -> editor.putString("CharacterSheet_panel_$index", value) }
                editor.apply()
            },
            onCharacterSheetPanel = { index, value ->
                characterSheetPanels = characterSheetPanels.toMutableList().apply { this[index] = value }
                prefs.edit().putString("CharacterSheet_panel_$index", value).apply()
            },
            onAdvancedOpen = { advancedOpen = it },
            onGenerate = {
                val request = currentRequest()
                if (request == null) {
                    error = if (workflowMode.needsPoseImage && selectedImagePath != null) {
                        workflowMode.missingSecondaryImageMessage()
                    } else {
                        "Choose an image first."
                    }
                    return@MainScreen
                }
                if (generating) {
                    addCurrentToQueue()
                    return@MainScreen
                }
                if (addCurrentToQueue()) runQueue()
            },
            onAddQueue = {
                addCurrentToQueue()
            },
            onRunQueue = { runQueue() },
            onAbort = {
                scope.launch {
                    runCatching { abortActiveGeneration() }.onFailure { failure ->
                        if (failure !is CancellationException) error = "Cancel failed: ${failure.message ?: "unknown error"}"
                    }
                }
            },
            onQueue = { screen = Screen.Queue },
            onHistory = { screen = Screen.History }
        )
        Screen.Queue -> QueueScreen(
            comfyAddress = comfyAddress,
            connected = connected,
            connectionMessage = connectionMessage,
            checking = checking,
            generating = generating,
            progressText = progressText,
            progressValue = progressValue,
            queueSize = queueItems.size,
            queueItems = queueItems,
            qwenVideoPoster = qwenVideoPoster,
            qwenVideoStage = qwenVideoStage,
            qwenVideoStatus = qwenVideoStatus,
            qwenVideoProgress = qwenVideoProgress,
            qwenVideoPrompt = qwenVideoPrompt,
            onQwenVideoOpen = {
                modelFamily = ModelFamily.QwenImage21
                workflowMode = WorkflowMode.Qwen21VideoEdit
                screen = Screen.Main
            },
            onQwenVideoPause = { context.startService(Intent(context, ComfyKeepAliveService::class.java).apply { action = ComfyKeepAliveService.ACTION_QWEN_PAUSE }) },
            onQwenVideoResume = {
                val job = VideoJobStore.read(context.filesDir)
                if (job != null) {
                    job.put("intent", "render").put("videoState", VideoJobState.Rendering.name)
                    VideoJobStore.write(context.filesDir, job)
                    prefs.edit().putString("qwen_video_job", job.toString()).putString("qwen_video_stage", "render").commit()
                }
                context.startForegroundService(Intent(context, ComfyKeepAliveService::class.java).apply { action = ComfyKeepAliveService.ACTION_QWEN_VIDEO })
            },
            onQwenVideoCancel = { context.startService(Intent(context, ComfyKeepAliveService::class.java).apply { action = ComfyKeepAliveService.ACTION_QWEN_CANCEL }) },
            onGenerate = { screen = Screen.Main },
            onRunQueue = { runQueue() },
            onRemoveQueued = { id ->
                val remaining = queueItems.filterNot { it.id == id }
                runCatching { persistQueueSnapshot(context, remaining) }
                    .onSuccess { queueItems.removeAll { it.id == id } }
                    .onFailure { error = it.message ?: "Could not update the saved queue." }
            },
            onAbort = {
                scope.launch {
                    runCatching { abortActiveGeneration() }.onFailure { failure ->
                        if (failure !is CancellationException) error = "Cancel failed: ${failure.message ?: "unknown error"}"
                    }
                }
            },
            onHistory = { screen = Screen.History }
        )
        Screen.History -> HistoryScreen(
            historyItems = historyItems,
            onGenerate = { screen = Screen.Main },
            onQueue = { screen = Screen.Queue },
            onOpenResult = { selected ->
                scope.launch {
                    result = withContext(Dispatchers.IO) { selected.loadFullHistoryResult() }
                    resultReturnScreen = Screen.History
                    screen = Screen.Result
                }
            },
            onRemoveResult = { selected ->
                context.deleteHistoryResult(selected)
                historyItems.removeAll { it.historyResultPath == selected.historyResultPath }
                if (result?.historyResultPath == selected.historyResultPath) {
                    result = historyItems.firstOrNull()
                }
            }
        )
        Screen.Settings -> SettingsScreen(
            darkTheme = darkTheme,
            onDarkThemeChange = onDarkThemeChange,
            comfyAddress = comfyAddress,
            controllerAddress = controllerAddress,
            onControllerAddress = { controllerAddress = it },
            controllerToken = controllerToken,
            onControllerToken = { controllerToken = it },
            controllerStatus = controllerStatus,
            controllerComfyState = controllerComfyState,
            controllerBusy = controllerBusy,
            onControllerAction = onControllerAction,
            onUseTailscale = {
                comfyAddress = DEFAULT_TAILSCALE_ADDRESS
                client = ComfyApi.clientForAddress(context, client, DEFAULT_TAILSCALE_ADDRESS)
                lastHealthyAt = 0L
                lastLoraRefreshAt = 0L
                connected = false
            },
            customFilterEnabled = customFilterEnabled,
            customFilterPhrases = customFilterPhrases,
            onComfyAddress = {
                comfyAddress = it
                client = ComfyApi.clientForAddress(context, client, it)
                lastHealthyAt = 0L
                lastLoraRefreshAt = 0L
                connected = false
            },
            discovering = discovering,
            onDiscover = {
                lastAutoDiscoveryAt = 0L
                scope.launch { refreshConnection() }
            },
            onCustomFilterEnabled = { customFilterEnabled = it },
            onCustomFilterPhrases = { customFilterPhrases = it },
            onSave = {
                val editor = prefs.edit()
                    .putString("comfy_address", comfyAddress.trim())
                    .putString("comfy_controller_address", controllerAddress.trim())
                    .putBoolean("custom_filter_enabled", customFilterEnabled)
                    .putString("custom_filter_phrases", customFilterPhrases)
                if (controllerToken.isBlank()) {
                    editor.remove("comfy_controller_token")
                } else {
                    val tokenBytes = controllerToken.trim().toByteArray(Charsets.UTF_8)
                    try {
                        editor.putString("comfy_controller_token", TransportKeyProtection.protect(tokenBytes))
                    } finally {
                        tokenBytes.fill(0)
                    }
                }
                editor.apply()
                scope.launch { refreshConnection() }
                screen = settingsReturnScreen
            },
            onBack = { screen = settingsReturnScreen }
        )
        Screen.Result -> ResultScreen(
            result = result,
            message = error,
            packItems = result?.packId?.let { packId -> historyItems.filter { it.packId == packId } }.orEmpty(),
            onSave = {
                val current = result ?: return@ResultScreen
                scope.launch {
                    val packItems = current.packId?.let { packId -> historyItems.filter { it.packId == packId } }.orEmpty()
                    val ok = if (packItems.isNotEmpty()) context.savePackToGallery(packItems, current.packName ?: "Human Creator")
                    else if (current.mediaType == GenerationMediaType.Video) current.videoPath?.let { context.saveVideoToGallery(File(it)) } ?: false
                    else {
                        val bytes = if (current.bytes.isNotEmpty()) current.bytes else current.historyResultPath?.let { File(it).readBytes() }
                        bytes?.let { context.saveToGallery(it) } ?: false
                    }
                    error = if (ok) null else "Could not save image or pack."
                }
            },
            onShare = {
                val current = result ?: return@ResultScreen
                runCatching { context.shareGeneration(current) }
                    .onFailure { error = "Could not share result: ${it.message}" }
            },
            onAgain = {
                val snapshot = result?.generationSnapshot
                if (!snapshot.isNullOrBlank()) {
                    val restored = GenerationFavoritesStore(prefs).apply(context, snapshot)
                    if (!restored) {
                        error = "Could not restore this generation setup."
                        return@ResultScreen
                    }
                }
                result = null
                progressText = ""
                progressValue = null
                screen = Screen.Main
            },
            onBack = { screen = resultReturnScreen },
            onGenerate = { screen = Screen.Main },
            onQueue = { screen = Screen.Queue }
        )
    }

    if (workflowChooserOpen) {
        WorkflowChooserSheet(
            selectedFamily = modelFamily,
            selectedMode = workflowMode,
            search = workflowSearch,
            recentWorkflowKeys = recentWorkflowKeys,
            onSearch = { workflowSearch = it },
            onClearRecent = {
                recentWorkflowKeys = emptyList()
                prefs.edit().remove("recent_workflow_choices").apply()
            },
            onRemoveRecent = { key ->
                recentWorkflowKeys = recentWorkflowKeys.filterNot { it == key }
                prefs.edit().putString("recent_workflow_choices", recentWorkflowKeys.joinToString("|")).apply()
            },
            onDismiss = { workflowChooserOpen = false; workflowSearch = "" },
            onSelect = { family, mode ->
                workflowChooserOpen = false
                workflowSearch = ""
                val oldKey = workspaceStateKey(modelFamily, workflowMode)
                saveLoraControls(modelFamily, workflowMode)
                prefs.edit()
                    .putString("${oldKey}_prompt", prompt)
                    .putString("${oldKey}_negative", negative)
                    .putInt("${oldKey}_steps", steps)
                    .putFloat("${oldKey}_cfg", cfg)
                    .putFloat("${oldKey}_megapixels", megapixels)
                    .putFloat("${oldKey}_denoise", denoise)
                    .putString("${oldKey}_seed", seed)
                    .putString("${oldKey}_image_path", selectedImagePath)
                    .putString("${oldKey}_secondary_image_path", poseImagePath)
                    .putString("${oldKey}_qwen_profile", qwenPerformanceProfile.name)
                    .putString("${oldKey}_qwen21_cache", qwen21CacheMode.name)
                    .putBoolean("${oldKey}_pose_skeleton_enabled", qwen21PoseSkeletonEnabled)
                    .apply()
                modelFamily = family
                workflowMode = mode
                val key = workspaceStateKey(family, mode)
                physiquePromptOverride = prefs.getString("${key}_full_prompt", "") ?: ""
                poseUseFullReferencePhoto = prefs.getBoolean("${key}_use_full_reference_photo", false)
                qwen21PoseSkeletonEnabled = prefs.getBoolean("${key}_pose_skeleton_enabled", true)
                expressionCopyHeadDirection = prefs.getBoolean("${key}_copy_head_direction", false)
                physiqueTransferScope = runCatching {
                    PhysiqueTransferScope.valueOf(prefs.getString("${key}_physique_scope", PhysiqueTransferScope.UpperTorso.name).orEmpty())
                }.getOrDefault(PhysiqueTransferScope.UpperTorso)
                val familyDefaultPrompt = defaultPromptFor(family, mode)
                prompt = prefs.getString("${key}_prompt", familyDefaultPrompt) ?: familyDefaultPrompt
                negative = prefs.getString("${key}_negative", "") ?: ""
                qwenPerformanceProfile = runCatching {
                    QwenPerformanceProfile.valueOf(prefs.getString("${key}_qwen_profile", family.defaultQwenProfile().name).orEmpty())
                }.getOrDefault(family.defaultQwenProfile())
                qwen21CacheMode = runCatching {
                    Qwen21CacheMode.valueOf(prefs.getString("${key}_qwen21_cache", Qwen21CacheMode.AutoInt8.name).orEmpty())
                }.getOrDefault(Qwen21CacheMode.AutoInt8)
                steps = prefs.getInt("${key}_steps", family.defaultStepsFor(mode))
                cfg = prefs.getFloat("${key}_cfg", family.defaultCfgFor(mode))
                megapixels = prefs.getFloat("${key}_megapixels", mode.defaultMegapixels)
                denoise = prefs.getFloat("${key}_denoise", mode.defaultDenoise)
                seed = prefs.getString("${key}_seed", "") ?: ""
                selectedImagePath = prefs.getString("${key}_image_path", null)
                poseImagePath = prefs.getString("${key}_secondary_image_path", null)
                poseFastRolesConfirmed = mode != WorkflowMode.Qwen21PoseFast ||
                    prefs.getBoolean("qwen21_pose_fast_roles_v1_confirmed", false) ||
                    (selectedImagePath == null && poseImagePath == null)
                preview = selectedImagePath?.let { decodePreview(File(it)) }
                posePreview = poseImagePath?.let { decodePreview(File(it)) }
                humanCreatorName = prefs.getString("${key}_person_name", "") ?: ""
                loadLoraControls(family, mode)
                prefs.edit().putString("model_family", family.name).putString("workflow_mode", mode.name).apply()
                screen = Screen.Main
            }
        )
    }
    PoseRoleConfirmationDialog(showPoseFastRoleConfirmation,
        onDismiss = { showPoseFastRoleConfirmation = false },
        onConfirm = {
            poseFastRolesConfirmed = true
            showPoseFastRoleConfirmation = false
            prefs.edit().putBoolean("qwen21_pose_fast_roles_v1_confirmed", true).apply()
        })
}

private fun migratePromptAndLoraDefaults(prefs: android.content.SharedPreferences) {
    if (!prefs.getBoolean("workflow_prompt_defaults_v2", false)) {
        val old2511Default = "Change only the text \"OLD TEXT\" to \"NEW TEXT\". Keep the same font style, size, color, position, spacing and background. Do not change anything else."
        val oldEditDefault = "Photorealistic photo of subject's full body, same face, same skin tone, head to toe, full body in frame, same facial features preserved exactly."
        val editor = prefs.edit()
        ModelFamily.entries.forEach { family ->
            family.workspaceModes().forEach { mode ->
                val key = workspaceStateKey(family, mode)
                when (prefs.getString("${key}_prompt", null)) {
                    old2511Default -> editor.putString("${key}_prompt", WorkflowMode.Qwen21StandardCreate.defaultPrompt)
                    oldEditDefault -> editor.putString("${key}_prompt", WorkflowMode.QwenEdit.defaultPrompt)
                }
            }
        }
        editor.putBoolean("workflow_prompt_defaults_v2", true).apply()
    }
    if (!prefs.getBoolean("qwen2511_two_lora_slots_v2", false)) {
        val characterPrefix = WorkflowMode.Qwen21StandardCharacterSheet.name
        val editor = prefs.edit()
        if (!prefs.contains("${characterPrefix}_extra1_enabled")) {
            editor.putBoolean("${characterPrefix}_extra1_enabled", prefs.getBoolean("CharacterSheet_extra_enabled", false))
                .putString("${characterPrefix}_extra1_lora", prefs.getString("CharacterSheet_extra_lora", DEFAULT_LORA_NAME))
                .putFloat("${characterPrefix}_extra1_strength", prefs.getFloat("CharacterSheet_extra_strength", 0f))
        }
        editor.putBoolean("qwen2511_two_lora_slots_v2", true).apply()
    }
}

@Composable
private fun PoseRoleConfirmationDialog(open: Boolean, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    if (open) AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirm saved image roles") },
        text = { Text("The existing images remain in their current slots. Confirm that image 1 is the action photo and image 2 is the person whose identity and clothing should replace the actor. If not, cancel and select the correct images above.") },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Confirm roles") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Review images") } }
    )
}

private class PoseStudioBridge(
    private val apply: (String) -> Unit,
    private val close: () -> Unit,
    private val status: (String) -> Unit,
    private val error: (String) -> Unit
) {
    private val main = Handler(Looper.getMainLooper())
    @JavascriptInterface fun applyPose(json: String) { main.post { apply(json) } }
    @JavascriptInterface fun closeEditor() { main.post(close) }
    @JavascriptInterface fun reportStatus(message: String) { main.post { status(message) } }
    @JavascriptInterface fun reportError(message: String) { main.post { error(message) } }
}

private fun discardRetainedPoseView(context: Context) {
    val activity = context as? MainActivity ?: return
    activity.retainedPoseView?.let { view ->
        (view.parent as? android.view.ViewGroup)?.removeView(view)
        view.destroy()
    }
    activity.retainedPoseView = null
    activity.retainedPoseReady = false
}

private fun persistPoseStudioDocument(file: File, json: String): String? = runCatching {
    val parsed = JSONObject(json)
    require(parsed.optString("kind") == "vnccs-free-pose") { "Unexpected pose document." }
    require(json.length <= 12_000_000) { "Pose data is too large." }
    val temp = File(file.parentFile, "${file.name}.tmp")
    temp.writeText(json)
    if (file.exists()) check(file.delete())
    check(temp.renameTo(file))
}.exceptionOrNull()?.message

private fun persistSheetViewSelection(
    views: MutableList<SheetDesignerView>, view: SheetDesignerView, selected: Boolean,
    prefs: android.content.SharedPreferences
) {
    if (selected && view !in views) views.add(view)
    else if (!selected) views.remove(view)
    prefs.edit().putStringList("Qwen21SheetDesigner_views", views.map { it.name }).apply()
}

private class SheetDesignerUiActions(
    private val context: Context,
    private val prefs: android.content.SharedPreferences,
    private val scope: kotlinx.coroutines.CoroutineScope,
    private val mode: () -> Boolean,
    private val sheetPaths: MutableList<String>,
    private val sheetPreviews: MutableList<Bitmap?>,
    private val sheetRoles: MutableList<String>,
    private val normalPaths: MutableList<String>,
    private val normalPreviews: MutableList<Bitmap?>,
    private val normalRoles: MutableList<String>,
    private val views: MutableList<SheetDesignerView>,
    private val onLoading: (Boolean) -> Unit,
    private val onError: (String) -> Unit,
    private val onBodyHeight: (Int) -> Unit
) {
    fun addReferences(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val designer = mode()
        val paths = if (designer) sheetPaths else normalPaths
        val previews = if (designer) sheetPreviews else normalPreviews
        val roles = if (designer) sheetRoles else normalRoles
        val max = if (designer) 3 else 9
        if (paths.size >= max) return
        onLoading(true)
        scope.launch {
            runCatching {
                val imported = withContext(Dispatchers.IO) {
                    uris.take((max - paths.size).coerceAtLeast(0)).map { context.importGalleryImage(it) }
                }
                imported.forEach { item ->
                    paths.add(item.file.absolutePath)
                    previews.add(item.preview)
                    roles.add(if (designer) SheetDesignerReferenceRole.SameCharacter.id else "Reference ${roles.size + 1}")
                }
                prefs.edit()
                    .putStringList(if (designer) "Qwen21SheetDesigner_reference_paths" else "QwenImage21_reference_paths", paths)
                    .putStringList(if (designer) "Qwen21SheetDesigner_reference_roles" else "QwenImage21_reference_roles", roles)
                    .apply()
            }.onFailure { onError("Could not import reference: ${it.message}") }
            onLoading(false)
        }
    }

    fun setRole(index: Int, role: String) {
        if (index in sheetRoles.indices) sheetRoles[index] = role
        prefs.edit().putStringList("Qwen21SheetDesigner_reference_roles", sheetRoles).apply()
    }

    fun removeReference(index: Int) {
        if (index !in sheetPaths.indices) return
        sheetPaths.removeAt(index)
        sheetPreviews.removeAt(index)
        sheetRoles.removeAt(index)
        prefs.edit().putStringList("Qwen21SheetDesigner_reference_paths", sheetPaths)
            .putStringList("Qwen21SheetDesigner_reference_roles", sheetRoles).apply()
    }

    fun setView(view: SheetDesignerView, selected: Boolean) = persistSheetViewSelection(views, view, selected, prefs)
    fun setBodyHeight(value: Int) = onBodyHeight(value)
}

private class PoseStudioUiActions(
    private val file: File,
    private val onSaved: (String) -> Unit,
    private val onError: (String) -> Unit
) {
    fun apply(json: String) {
        val failure = persistPoseStudioDocument(file, json)
        if (failure == null) onSaved(json) else onError("Could not save mannequin pose: $failure")
    }
}

private fun sameWebOrigin(first: String, second: String): Boolean {
    val a = Uri.parse(first)
    val b = Uri.parse(second)
    return a.scheme.equals(b.scheme, ignoreCase = true) && a.host.equals(b.host, ignoreCase = true) && a.port == b.port
}

internal fun poseStudioBaseAddress(address: String): String {
    val raw = address.trim().trimEnd('/')
    val normalized = if (raw.startsWith("http://", true) || raw.startsWith("https://", true)) raw else "http://$raw"
    val authorityStart = normalized.indexOf("://") + 3
    if (authorityStart < 3) return normalized
    val authorityEnd = normalized.indexOfAny(charArrayOf('/', '?', '#'), authorityStart).let { if (it < 0) normalized.length else it }
    val authority = normalized.substring(authorityStart, authorityEnd)
    val hasPort = if (authority.startsWith("[")) {
        val bracket = authority.indexOf(']')
        bracket >= 0 && authority.getOrNull(bracket + 1) == ':'
    } else authority.substringAfterLast(':', "").toIntOrNull() != null
    if (hasPort || authority.isBlank()) return normalized
    val defaultPortAuthority = if (authority.startsWith("[")) {
        val bracket = authority.indexOf(']')
        if (bracket >= 0) authority.substring(0, bracket + 1) + ":8188" + authority.substring(bracket + 1)
        else "$authority:8188"
    } else "$authority:8188"
    return normalized.replaceRange(authorityStart, authorityEnd, defaultPortAuthority)
}

private fun poseStudioLocalizationScript(poseJson: String): String {
    val translations = JSONObject().apply {
        mapOf(
            "姿势与镜头" to "Pose & Camera", "摆好动作，定好镜头，再生成" to "Set the pose and camera, then generate",
            "编辑后应用到节点" to "Apply your pose when finished", "撤销 Ctrl+Z" to "Undo Ctrl+Z",
            "↶ 撤销" to "↶ Undo", "↷" to "↷ Redo", "取消" to "Cancel", "仅应用" to "Apply Pose",
            "应用并生成" to "Apply & Generate", "一键摆姿" to "Pose Presets", "常用姿势" to "Common Poses",
            "FISHER小彩蛋" to "Fisher Picks", "我的图库" to "My Library", "清空" to "Clear",
            "上传姿势参考图" to "Upload Pose Reference", "使用已接人物图" to "Use Character Reference",
            "姿势识别方式" to "Pose Detection", "DWPose · 默认" to "DWPose · Default",
            "SDPose · 推荐单人" to "SDPose · Recommended for one person", "检查模型" to "Check Models",
            "先选择姿势参考图" to "Select a pose reference first", "一键识别并应用" to "Detect Pose & Apply",
            "识别出的骨骼" to "Detected Skeleton", "下载骨架图" to "Download Skeleton Image",
            "叠加原图对照" to "Overlay on Original", "修正骨架" to "Adjust Skeleton",
            "估算身材比例" to "Estimate Body Proportions", "应用到当前人偶" to "Apply to Mannequin",
            "深度修正" to "Depth Adjustment", "贴合原图" to "Match Original", "估算立体" to "Estimate 3D Depth",
            "手势" to "Hands", "张开" to "Open", "并拢" to "Together", "握拳" to "Fist",
            "1 摆姿势" to "1 · Pose", "2 定镜头" to "2 · Camera",
            "拖关节摆动作，拖空白处换方向观察。观察方向不改变镜头。" to "Drag joints to pose the mannequin. Drag empty space to orbit the view; this does not change the output camera.",
            "拖关节摆动作，拖空白处换方向观察。观察方向不改变已定好的镜头。" to "Drag joints to pose the mannequin. Drag empty space to orbit; this does not change the output camera.",
            "拖空白处换方向观察" to "drag empty space to orbit",
            "观察方向不改变已定好的镜头" to "orbiting does not change the output camera",
            "橙框 = 最终拍摄范围" to "Orange frame = output area", "回到拍摄视角" to "Reset View",
            "拖空白处转视角 · 拖关节摆姿 · Shift+拖 移动人物" to "Drag empty space to orbit · drag joints to pose · Shift-drag to move the person",
            "拖关节摆姿 · Shift+拖动移动人物" to "Drag joints to pose · Shift-drag to move the person",
            "摆姿势 · 拖关节调整，Shift+拖动移动人物" to "Pose · drag joints to adjust · Shift-drag to move the person",
            "定镜头 · 拖动转镜头，滚轮调远近" to "Camera · drag to rotate · scroll to zoom",
            "拖动画面定拍摄角度，滚轮调远近，右键拖动调构图。橙框内是拍摄范围。" to "Drag to set camera angle, scroll to zoom, right-drag to frame. The orange box is the output area.",
            "拖彩色轴移动当前人物 · 拖空白处观察 · 侧面观察更容易拖动 Z 轴" to "Drag a colored axis to move the person · drag empty space to orbit · side view helps move along Z",
            "镜头" to "Camera", "关节" to "Joints", "体型" to "Body", "比例" to "Proportions",
            "拍摄镜头" to "Output Camera", "恢复正面" to "Reset Front View", "立即适配" to "Fit Frame",
            "自动全身入框" to "Auto-fit Full Body", "骨骼参考" to "Skeleton Guide", "随人偶图输出" to "Include with Mannequin Image",
            "人物位置与朝向" to "Person Position & Facing", "撑满" to "Fit", "正面" to "Front",
            "左前" to "Front Left", "左侧" to "Left", "背面" to "Back", "右侧" to "Right", "右前" to "Front Right",
            "大小" to "Size", "左右" to "Left / Right", "上下" to "Up / Down", "前后（远 ← → 近）" to "Depth (far ← → near)",
            "拍摄画框" to "Output Frame", "参考图对位" to "Reference Overlay", "不叠加" to "None",
            "当前人物照片" to "Current Character Photo", "姿势参考图" to "Pose Reference", "自选图片" to "Choose Image",
            "仅辅助编辑，不进入人偶参考或最终输出。按原比例完整显示。" to "For editing guidance only; not sent as a mannequin reference or included in output. Aspect ratio is preserved.",
            "编辑器加载失败" to "Pose editor failed to load", "加载失败" to "Loading failed",
            "正在加载 MakeHuman 人体（约 86MB）…" to "Loading mannequin model (~86 MB)…",
            "人体数据文件不存在。" to "The mannequin data file is missing.",
            "人体数据请求失败：" to "Mannequin data request failed: ",
            "人体数据请求被中断。" to "The mannequin data request was interrupted.",
            "人体数据读取失败：" to "Could not read mannequin data: ",
            "请重启 ComfyUI，加载新版插件后重试。" to "Restart ComfyUI to load the updated pose extension, then retry.",
            "＋ 保存当前人物身材" to "+ Save Current Body Shape", "＋ 保存当前姿势" to "+ Save Current Pose",
            "＋ 第二个人" to "+ Add Person 2", "人偶图尺寸" to "Mannequin Image Size", "内部姿势参考" to "Internal Pose Reference",
            "姿势参考尺寸" to "Pose Reference Size", "最终尺寸在节点设置" to "Final size is set in the workflow node",
            "参考图与提示词" to "Reference & Prompt", "人物图" to "Character Image", "人物照片" to "Person Photo",
            "人物 1" to "Person 1", "人物 2" to "Person 2", "拍摄画框" to "Output Frame", "输出" to "Output",
            "人物对应" to "Person Mapping", "人物如何对应？" to "How are people matched?",
            "一张合照" to "One Group Photo", "两张单人照" to "Two Separate Photos", "交换对应" to "Swap Mapping",
            "导入骨架文件夹" to "Import Skeleton Folder", "导入骨架图片" to "Import Skeleton Images",
            "我的身材" to "My Body Shapes", "我的姿势" to "My Poses", "头颈与四肢比例" to "Head, Neck & Limb Proportions",
            "体型只影响人偶轮廓，外观仍来自人物图。" to "Body shape changes only the mannequin silhouette; final appearance comes from the character image.",
            "100% 为默认比例，左右对称调整。改动后姿势保持不变，手脚位置会随骨长变化。" to "100% is the default. Changes are mirrored; the pose stays fixed while hands and feet follow limb length.",
            "点关节圆点选中；手、脚、髋部可直接拖动做 IK，点住不动会出现旋转环。手指关节也可单独选中。" to "Tap a joint to select it. Drag hands, feet, or hips for IK; press and hold for the rotation ring. Finger joints can be selected too.",
            "复位选中关节" to "Reset Selected Joint", "复制" to "Copy", "重置" to "Reset", "选中关节" to "Selected Joint",
            "整条" to "Whole Limb", "小臂" to "Forearm", "小腿" to "Lower Leg", "手势" to "Hand Pose",
            "左手" to "Left Hand", "右手" to "Right Hand", "左腿" to "Left Leg", "右腿" to "Right Leg",
            "左臂" to "Left Arm", "右臂" to "Right Arm", "左手握紧" to "Left Grip", "右手握紧" to "Right Grip",
            "正/背面" to "Front / Back", "上身前/后倾" to "Torso Lean", "摆关节" to "Pose Joints",
            "移动人物 · XYZ" to "Move Person · XYZ", "斜看三轴" to "3D Axis View", "回到拍摄视角" to "Reset Output View",
            "打开完整工作流" to "Open Full Workflow", "把观察角度用作镜头" to "Use Current View as Camera",
            "换镜头生成" to "Generate with Camera Change", "只生成正面姿势。需要转镜头时，请打开完整工作流。" to "This workflow outputs front poses only. Open the full workflow to change the camera.",
            "默认贴合原图中的动作方向。遮挡关节可能识别不准，手指需单独调整。" to "Pose follows the reference direction. Occluded joints may be inaccurate; adjust fingers separately.",
            "想让骨架更贴合参考图？单人图推荐尝试 SDPose；多人合照请选择 DWPose。" to "For a closer skeleton match, try SDPose for one person or DWPose for group photos.",
            "选 OpenPose 骨架图（黑底彩色），点缩略图即摆好姿势。也可把图片拖到这里。" to "Choose a colored OpenPose skeleton on a black background, or drag an image here. Tap a thumbnail to apply the pose.",
            "补充要求（建议英文）" to "Additional direction (English recommended)", "补充要求会在生成时一并使用" to "This direction is included when generating.",
            "编辑后应用到节点" to "Apply your pose when finished", "调整完成后点「应用并生成」" to "When finished, tap Apply & Generate.",
            "最终机位 · 人偶示意" to "Output Camera · Mannequin Preview", "正面镜头" to "Front Camera",
            "贴合原图保留二维动作方向；估算立体根据骨长猜测前后，可再手动翻转。" to "Match Original preserves 2D pose direction; Estimate Depth guesses front/back from limb length and can be flipped manually.",
            "完整合照一起送入模型。按原图左右指认两个人，姿势和位置由对应人偶决定；可交换对应。模型仍可能出现人物混淆。" to "The full group photo is used. Match people left-to-right as shown; each mannequin controls its pose and position. You can swap matches. The model may still confuse identities.",
            "仅辅助编辑，不进入人偶参考或最终输出。按原比例完整显示。" to "Editor aid only; not used as a mannequin reference or in the final output. Aspect ratio is preserved.",
            "下载 SDPose 模型" to "Download SDPose Model", "叠加到拍摄画框" to "Overlay in Output Frame", "透明度" to "Opacity",
            "选择姿势参考图" to "Select Pose Reference", "先选择姿势参考图" to "Select a pose reference first",
            "默认" to "Default", "正面" to "Front", "背面" to "Back", "高" to "High", "宽" to "Width"
        ).forEach { (source, target) -> put(source, target) }
    }
    return """
        (function(){
          const tr=$translations;
          document.documentElement.lang='en';
          const replace=s=>{if(!s)return s;let v=tr[s.trim()];if(v)return s.replace(s.trim(),v);for(const k of Object.keys(tr)){if(s.includes(k))s=s.split(k).join(tr[k]);}return s;};
          function translate(root){
            const w=document.createTreeWalker(root,NodeFilter.SHOW_TEXT);let n;
            while(n=w.nextNode()){const x=replace(n.nodeValue);if(x!==n.nodeValue)n.nodeValue=x;}
            root.querySelectorAll?.('[title],[aria-label],[placeholder]').forEach(e=>['title','aria-label','placeholder'].forEach(a=>{if(e.hasAttribute(a))e.setAttribute(a,replace(e.getAttribute(a)));}));
          }
          translate(document);
            new MutationObserver(ms=>ms.forEach(m=>{if(m.type==='childList')m.addedNodes.forEach(n=>{if(n.nodeType===1)translate(n);else if(n.nodeType===3){const x=replace(n.nodeValue);if(x!==n.nodeValue)n.nodeValue=x;}});else if(m.type==='characterData'){const x=replace(m.target.nodeValue);if(x!==m.target.nodeValue)m.target.nodeValue=x;}})).observe(document.body,{subtree:true,childList:true,characterData:true});
          const style=document.createElement('style');style.textContent='@media(max-width:760px){html,body{min-width:0!important;width:100%!important;overflow-x:hidden!important}.fp-main{display:flex!important;flex-direction:column!important}.workspace{order:-1!important;width:100%!important;min-height:52vh!important}.fp-stage{height:52vh!important;min-height:340px!important}.fp-left,.right-panel{width:100%!important;max-width:none!important;max-height:none!important}.appbar{height:auto!important;flex-wrap:wrap!important}.header-actions{flex-wrap:wrap!important}}.fp-inset img:not([src]),#angle-preview:not([src]){display:none!important}';document.head.appendChild(style);
          const status=(s)=>{try{ComfyAppPose.reportStatus(s)}catch(_){}};
          const fail=(s)=>{try{ComfyAppPose.reportError(replace(s)||'The pose editor could not finish loading. Check the ComfyUI connection and retry.')}catch(_){}};
          const payload={pose_json:${JSONObject.quote(poseJson)},extra_prompt:'',studio:{camera:false,canGenerate:false,canOpenWorkflow:false}};
          const originalFetch=window.fetch.bind(window);window.fetch=(input,init)=>{const url=String(input?.url||input);if(url.includes('/fisher_pose/body_pack'))status('Requesting mannequin asset from ComfyUI…');return originalFetch(input,init).then(response=>{if(url.includes('/fisher_pose/body_pack'))status(response.ok?'Mannequin asset received; preparing 3D model…':'Mannequin asset request failed (HTTP '+response.status+').');return response;},error=>{if(url.includes('/fisher_pose/body_pack'))fail('Could not download mannequin asset: '+(error?.message||error));throw error;});};
          let poseSent=false, attempts=0;
          const sendPose=()=>{if(poseSent)return;if(window.freePose){poseSent=true;clearInterval(loadRetry);status('3D editor scripts are ready. Initializing the mannequin…');window.postMessage({type:'fisher-load',payload},location.origin);return;}if(++attempts%20===0)status('Loading 3D editor scripts… '+Math.round(attempts/2)+'s');if(attempts>=240){clearInterval(loadRetry);fail('The Fisher editor scripts did not initialize within two minutes. Check the extension assets in ComfyUI and retry.');}};
          const loadRetry=setInterval(sendPose,500);
          window.addEventListener('message',e=>{if(e.source!==window||e.origin!==location.origin)return;const d=e.data||{};if(d.type==='fisher-apply')ComfyAppPose.applyPose(String(d.payload?.pose_json||''));if(d.type==='fisher-close')ComfyAppPose.closeEditor();if(d.type==='fisher-ready')status('3D controls initialized. Loading the mannequin model (~86 MB)…');if(d.type==='fisher-editor-error')fail(String(d.message||'Pose editor initialization failed.'));});
          const poll=setInterval(()=>{const l=document.querySelector('#loading');if(!l)return;const t=document.querySelector('#loading-text')?.textContent||'';if(l.hidden){clearInterval(poll);status('Pose editor ready. Your pose is stored on this device.');}else if(t.includes('加载失败')){clearInterval(poll);fail(t);}},700);
          setTimeout(()=>{if(!document.querySelector('#loading')?.hidden){const text=document.querySelector('#loading-text')?.textContent||'';status(text.includes('加载失败')?'Mannequin load failed: '+replace(text):'Mannequin is still initializing. Check that the Fisher mannequin asset is available and use Retry if this does not finish.');}},45000);
          sendPose();
        })();
    """.trimIndent()
}

@Composable
private fun InlinePoseStudio(comfyAddress: String, poseJson: String, onApply: (String) -> Unit) {
    val activity = LocalContext.current as? MainActivity
    var webView by remember { mutableStateOf<WebView?>(null) }
    var ready by remember { mutableStateOf(activity?.retainedPoseReady == true) }
    var status by remember { mutableStateOf(if (activity?.retainedPoseReady == true) "Pose editor ready." else "Loading 3D mannequin…") }
    var retry by remember { mutableIntStateOf(0) }
    var orbitMode by remember { mutableStateOf(false) }
    val base = remember(comfyAddress) { poseStudioBaseAddress(comfyAddress) }
    val origin = remember(base) { Uri.parse(base).let { "${it.scheme}://${it.authority}" } }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("3D pose", fontWeight = FontWeight.SemiBold)
        Text(status, color = GalleryPalette.Muted, fontSize = 12.sp)
        key(base, retry) {
            AndroidView(modifier = Modifier.fillMaxWidth().height(420.dp), factory = { context ->
                val existing = activity?.retainedPoseView?.takeIf { activity.retainedPoseAddress == base }
                val view = existing ?: WebView(context)
                (view.parent as? android.view.ViewGroup)?.removeView(view)
                view.apply {
                    webView = this
                    setOnTouchListener { v, event ->
                        when (event.actionMasked) {
                            android.view.MotionEvent.ACTION_DOWN -> v.parent?.requestDisallowInterceptTouchEvent(true)
                            android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL -> v.parent?.requestDisallowInterceptTouchEvent(false)
                        }
                        false
                    }
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    removeJavascriptInterface("ComfyAppPose")
                    addJavascriptInterface(PoseStudioBridge(onApply, {}, { message ->
                        status = message
                        if (message.startsWith("Pose editor ready")) { ready = true; activity?.retainedPoseReady = true }
                    }, { message -> status = message; ready = false; activity?.retainedPoseReady = false }), "ComfyAppPose")
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView, url: String) {
                            if (!sameWebOrigin(url, origin)) return
                            view.evaluateJavascript(poseStudioLocalizationScript(poseJson), null)
                            view.evaluateJavascript("""(function(){let touch=false;const canvas=document.getElementById('viewport-canvas');canvas.addEventListener('pointerdown',e=>{touch=e.pointerType==='touch'},true);canvas.addEventListener('pointerup',()=>{touch=false},true);canvas.addEventListener('pointercancel',()=>{touch=false},true);const timer=setInterval(()=>{const v=window.freePose?.viewer;if(!v||!v._getRaycastableJointMarkers||!v.orbit)return;clearInterval(timer);v.orbit.enableRotate=false;v.orbit.enablePan=false;v.orbit.enableZoom=false;if(v.__comfyTouchTargets)return;v.__comfyTouchTargets=true;const original=v._getRaycastableJointMarkers.bind(v);v._getRaycastableJointMarkers=function(){const markers=original();for(const marker of markers){if(marker.userData.__comfyTouchRaycast)continue;marker.userData.__comfyTouchRaycast=true;const raycast=marker.raycast;marker.raycast=function(ray,hits){if(!touch)return raycast.call(this,ray,hits);const scale=this.scale.clone();try{this.scale.multiplyScalar(2.2);this.updateMatrixWorld(true);return raycast.call(this,ray,hits)}finally{this.scale.copy(scale);this.updateMatrixWorld(true)}}}return markers};},250);setTimeout(()=>clearInterval(timer),120000)})()""", null)
                            view.evaluateJavascript("""(function(){const s=document.createElement('style');s.textContent='.appbar,.fp-left,.right-panel,.fp-workflow-bar,.fp-inset,.fp-movement-tools,.workspace > :not(.fp-stage){display:none!important}html,body,.fp-main{margin:0!important;padding:0!important;width:100%!important;height:100%!important;min-height:0!important;overflow:hidden!important}.workspace{display:block!important;position:fixed!important;inset:0!important;margin:0!important;padding:0!important;width:100%!important;height:100%!important;min-height:0!important;overflow:hidden!important}.fp-stage{display:block!important;position:absolute!important;inset:0!important;margin:0!important;width:100%!important;height:100%!important;min-height:0!important;max-height:none!important;flex:none!important}';document.head.appendChild(s);requestAnimationFrame(()=>window.dispatchEvent(new Event('resize')));setTimeout(()=>window.dispatchEvent(new Event('resize')),1500)})()""", null)
                        }
                        override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean = !sameWebOrigin(url, origin)
                        override fun onReceivedError(view: WebView, request: android.webkit.WebResourceRequest, error: android.webkit.WebResourceError) {
                            if (request.isForMainFrame) { status = "Cannot load poser: ${error.description}"; ready = false }
                        }
                    }
                    if (existing == null) {
                        activity?.retainedPoseView?.destroy()
                        activity?.retainedPoseView = this
                        activity?.retainedPoseAddress = base
                        activity?.retainedPoseReady = false
                        loadUrl("$base/extensions/ComfyUI-Fisher-Pose/editor/freepose.html?embedded=1&comfyapp=1")
                    } else {
                        post { evaluateJavascript("if(window.freePose){const v=freePose.viewer;v.options.enablePoseInteraction=true;v.orbit.enabled=true;v.orbit.enableRotate=false;v.orbit.enablePan=false;v.orbit.enableZoom=false}window.dispatchEvent(new Event('resize'))", null) }
                    }
                }
            }, onRelease = { if (activity == null) it.destroy(); if (webView === it) webView = null })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            if (!orbitMode) Button(onClick = {}, modifier = Modifier.weight(1f)) { Text("Pose joints") }
            else OutlinedButton(onClick = { orbitMode = false; webView?.evaluateJavascript("if(window.freePose){const v=freePose.viewer;v.options.enablePoseInteraction=true;v.orbit.enabled=true;v.orbit.enableRotate=false;v.orbit.enablePan=false;v.orbit.enableZoom=false}", null) }, modifier = Modifier.weight(1f)) { Text("Pose joints") }
            if (orbitMode) Button(onClick = {}, modifier = Modifier.weight(1f)) { Text("Rotate view") }
            else OutlinedButton(onClick = { orbitMode = true; webView?.evaluateJavascript("if(window.freePose){const v=freePose.viewer;v.options.enablePoseInteraction=false;v.orbit.enabled=true;v.orbit.enableRotate=true;v.orbit.enablePan=true;v.orbit.enableZoom=true}", null) }, modifier = Modifier.weight(1f)) { Text("Rotate view") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { webView?.evaluateJavascript("document.getElementById('undo')?.click()", null) }, enabled = ready, modifier = Modifier.weight(1f)) { Text("Undo") }
            OutlinedButton(onClick = { webView?.evaluateJavascript("document.getElementById('redo')?.click()", null) }, enabled = ready, modifier = Modifier.weight(1f)) { Text("Redo") }
            OutlinedButton(onClick = { webView?.evaluateJavascript("document.getElementById('snap-view')?.click()", null) }, enabled = ready, modifier = Modifier.weight(1f)) { Text("Front") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { webView?.evaluateJavascript("document.getElementById('apply-editor')?.click()", null) },
                enabled = ready, modifier = Modifier.weight(1f)) { Text("Save pose") }
            OutlinedButton(onClick = { activity?.retainedPoseView?.let { (it.parent as? android.view.ViewGroup)?.removeView(it); it.destroy() }; activity?.retainedPoseView = null; activity?.retainedPoseReady = false; ready = false; status = "Loading 3D mannequin…"; retry++ }) { Text("Retry") }
        }
    }
}

@Composable
private fun PoseStudioEditorScreen(
    comfyAddress: String,
    poseJson: String,
    onApply: (String) -> Unit,
    onBack: () -> Unit
) {
    var pageError by remember { mutableStateOf<String?>(null) }
    var pageStatus by remember { mutableStateOf("Connecting to ComfyUI pose editor…") }
    var retryCount by remember { mutableIntStateOf(0) }
    var poseEditorReady by remember { mutableStateOf(false) }
    LaunchedEffect(retryCount) {
        delay(120_000)
        if (!poseEditorReady && pageError == null) {
            pageError = "The pose editor did not finish initializing in 2 minutes. Check ComfyUI and the Fisher Pose extension, then tap Retry."
            pageStatus = ""
        }
    }
    val base = remember(comfyAddress) {
        poseStudioBaseAddress(comfyAddress)
    }
    val origin = remember(base) { Uri.parse(base).let { "${it.scheme}://${it.authority}" } }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("Back") }
            Text("3D Pose Studio", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            TextButton(onClick = { pageError = null; poseEditorReady = false; pageStatus = "Retrying pose editor…"; retryCount++ }) { Text("Retry") }
        }
        Text(pageError ?: pageStatus, color = if (pageError == null) GalleryPalette.Muted else GalleryPalette.Error,
            fontSize = 13.sp, modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp))
        Text("Move the mannequin, then tap Apply Pose. The 3D model loads from your ComfyUI server; character photos stay on your device until encrypted generation upload.",
            color = GalleryPalette.Muted, fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp))
        key(retryCount) { AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    addJavascriptInterface(PoseStudioBridge(onApply, onBack,
                        { message ->
                            pageStatus = message
                            pageError = null
                            if (message.startsWith("Pose editor ready")) poseEditorReady = true
                        },
                        { message -> pageError = message; pageStatus = "" }), "ComfyAppPose")
                    webChromeClient = object : WebChromeClient() {
                        override fun onConsoleMessage(message: android.webkit.ConsoleMessage): Boolean {
                            if (message.messageLevel() == android.webkit.ConsoleMessage.MessageLevel.ERROR) {
                                pageError = "Pose editor script error: ${message.message().take(240)}"
                                pageStatus = ""
                            }
                            return true
                        }
                    }
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView, url: String) {
                            pageStatus = "Page loaded. Loading the 3D mannequin asset (~86 MB)…"
                            view.evaluateJavascript(poseStudioLocalizationScript(poseJson), null)
                        }

                        override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean = !sameWebOrigin(url, origin)

                        override fun onReceivedError(view: WebView, request: android.webkit.WebResourceRequest, error: android.webkit.WebResourceError) {
                            if (request.isForMainFrame) {
                                pageError = "Pose editor could not load from ComfyUI: ${error.description}. Check the ComfyUI address and retry."
                                pageStatus = ""
                            }
                        }

                        override fun onReceivedHttpError(view: WebView, request: android.webkit.WebResourceRequest, errorResponse: android.webkit.WebResourceResponse) {
                            val path = request.url.path.orEmpty()
                            if (errorResponse.statusCode >= 400 &&
                                (request.isForMainFrame || path.contains("body_pack") || path.endsWith(".mjs") ||
                                    path.endsWith(".js") || path.endsWith(".css") || path.endsWith(".wasm") || path.endsWith(".bin"))) {
                                val resource = request.url.lastPathSegment ?: "editor resource"
                                pageError = "Pose editor could not load $resource (HTTP ${errorResponse.statusCode}). Check ComfyUI and the Fisher Pose extension."
                                pageStatus = ""
                            }
                        }
                    }
                    loadUrl("$base/extensions/ComfyUI-Fisher-Pose/editor/freepose.html?embedded=1&comfyapp=1")
                }
            },
            update = {}
        ) }
    }
}

@Composable
private fun QwenVideoEditScreen(
    connected: Boolean, connectionMessage: String, videoPoster: Bitmap?, durationMs: Long,
    referencePreview: Bitmap?, mode: QwenVideoMode, trimStartMs: Long, prompt: String,
    preview: Bitmap?, stage: String, status: String, progress: Float, error: String?, fastSteps: Boolean,
    silentResultAvailable: Boolean, onRetryAudio: () -> Unit, onSaveSilent: () -> Unit,
    onMode: (QwenVideoMode) -> Unit, onFastSteps: (Boolean) -> Unit, onReference: (Uri?) -> Unit,
    onClearReference: () -> Unit, onVideo: (Uri?) -> Unit,
    onTrim: (Long) -> Unit, onPrompt: (String) -> Unit, onPreview: () -> Unit,
    onRender: () -> Unit, onPause: () -> Unit, onCancel: () -> Unit,
    onSettings: () -> Unit, onBack: () -> Unit, onQueue: () -> Unit, onHistory: () -> Unit
) {
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent(), onReference)
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent(), onVideo)
    val busy = isQwenVideoBusyStage(stage)
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp).padding(bottom = 166.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("Back") }
                Text("Qwen 2.1 Video Edit", modifier = Modifier.weight(1f), fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold)
                TextButton(onClick = onSettings) { Text("Settings") }
            }
            Text("Experimental · joint 2×2 frame editing · 2 seconds · 12 FPS", color = GalleryPalette.Muted, fontSize = 13.sp)
            Text(if (connected) "Connected" else connectionMessage.ifBlank { "Not connected" },
                color = if (connected) GalleryPalette.Teal else GalleryPalette.Error, fontSize = 13.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QwenVideoMode.entries.forEach { option ->
                    if (option == mode) Button(onClick = { onMode(option) }, modifier = Modifier.weight(1f), enabled = !busy) {
                        Text(option.label, maxLines = 2)
                    } else OutlinedButton(onClick = { onMode(option) }, modifier = Modifier.weight(1f), enabled = !busy) {
                        Text(option.label, maxLines = 2)
                    }
                }
            }
            Text("Inference profile", fontWeight = FontWeight.SemiBold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(true to "Pruna · 8 steps", false to "Standard · 25 steps").forEach { (fast, label) ->
                    if (fast == fastSteps) Button(onClick = { onFastSteps(fast) }, modifier = Modifier.weight(1f), enabled = !busy) {
                        Text(label, maxLines = 2)
                    } else OutlinedButton(onClick = { onFastSteps(fast) }, modifier = Modifier.weight(1f), enabled = !busy) {
                        Text(label, maxLines = 2)
                    }
                }
            }
            VideoPickerTile("Source video", "Choose a clip with one continuous shot", videoPoster, busy) {
                if (!busy) videoPicker.launch("video/*")
            }
            if (durationMs > 2_000L) {
                Text("Start at %.1f seconds".format(trimStartMs / 1000f), color = GalleryPalette.Muted)
                Slider(value = trimStartMs.toFloat(), onValueChange = { onTrim(it.toLong()) },
                    valueRange = 0f..(durationMs - 2_000L).coerceAtLeast(0L).toFloat(), enabled = !busy)
            }
            if (mode == QwenVideoMode.ReplacePerson || mode == QwenVideoMode.EditAnything) {
                VideoPickerTile(if (mode == QwenVideoMode.ReplacePerson) "Replacement character" else "Appearance reference (optional)",
                    if (mode == QwenVideoMode.ReplacePerson) "Supplies the person’s appearance and clothing; video frames supply dance pose and scene" else "Use only when the edit needs a visual reference",
                    referencePreview, busy) { if (!busy) imagePicker.launch("image/*") }
                if (referencePreview != null && !busy) TextButton(onClick = onClearReference) { Text("Remove reference") }
            }
            OutlinedTextField(value = prompt, onValueChange = onPrompt,
                label = { Text(if (mode == QwenVideoMode.ReplacePerson) "Additional direction" else "Describe the edit") },
                minLines = 2, maxLines = 5, modifier = Modifier.fillMaxWidth(), enabled = !busy)
            if (preview != null) {
                Text("Four-pose motion preview", fontWeight = FontWeight.SemiBold)
                Image(preview.asImageBitmap(), "Four edited video poses in chronological panel order", contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(280.dp).background(GalleryPalette.SurfaceAlt))
            }
            if (status.isNotBlank()) {
                Text(status, color = if (stage == "failed") GalleryPalette.Error else GalleryPalette.Muted)
                if (busy) LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
            }
            if (stage == "failed" && silentResultAvailable) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onSaveSilent, modifier = Modifier.weight(1f)) { Text("Save Silent Video") }
                    Button(onClick = onRetryAudio, modifier = Modifier.weight(1f)) { Text("Retry Audio") }
                }
            }
            error?.let { Text(it, color = GalleryPalette.Error) }
        }
        Column(Modifier.align(Alignment.BottomCenter).background(GalleryPalette.Canvas)
            .navigationBarsPadding().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (busy || stage == "paused") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (stage == "render" || stage == "paused") {
                        OutlinedButton(onClick = if (stage == "paused") onRender else onPause,
                            modifier = Modifier.weight(1f).height(54.dp)) {
                            Text(if (stage == "paused") "Resume" else "Pause")
                        }
                    }
                    OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f).height(54.dp)) { Text("Cancel") }
                }
            } else Button(onClick = if ((stage == "ready" && preview != null) || (stage == "failed" && preview != null)) onRender else onPreview,
                enabled = connected && videoPoster != null && durationMs >= 2_000L &&
                    (mode != QwenVideoMode.EditAnything || prompt.isNotBlank()) &&
                    (mode != QwenVideoMode.ReplacePerson || referencePreview != null),
                modifier = Modifier.fillMaxWidth().height(54.dp)) {
                Text(when (stage) {
                    "ready" -> if (preview != null) "Render Clip" else "Preview 4 Poses"
                    "failed" -> if (preview != null) "Resume Render" else "Retry Preview"
                    else -> "Preview 4 Poses"
                }, maxLines = 2)
            }
            BottomNav(selected = Screen.Main, onGenerate = {}, onQueue = onQueue, onHistory = onHistory)
        }
    }
}

@Composable
private fun VideoPersonReplaceScreen(
    connected: Boolean, connectionMessage: String, referencePreview: Bitmap?, videoPoster: Bitmap?,
    videoDurationMs: Long, videoEngine: VideoEngine, trimStartMs: Long, prompt: String,
    generating: Boolean, progressText: String, progressValue: Float?, error: String?,
    imageLoading: Boolean, videoLoading: Boolean, onSettings: () -> Unit,
    onReference: (Uri?) -> Unit, onVideo: (Uri?) -> Unit, onEngine: (VideoEngine) -> Unit,
    onTrimStart: (Long) -> Unit, onPrompt: (String) -> Unit, onGenerate: () -> Unit,
    onAbort: () -> Unit, onBackToImages: () -> Unit, onQueue: () -> Unit, onHistory: () -> Unit
) {
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent(), onReference)
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent(), onVideo)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).padding(bottom = 92.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) { Text("Video Person Replace", fontSize = 25.sp, fontWeight = FontWeight.Bold); Text("Wan video edit - 2.75 second clip", color = GalleryPalette.Muted, fontSize = 13.sp) }
            TextButton(onClick = onSettings) { Text("Settings") }
        }
        Card(colors = CardDefaults.cardColors(containerColor = if (connected) GalleryPalette.PositiveSurface else GalleryPalette.ErrorSurface)) { Column(Modifier.padding(14.dp)) { Text(if (connected) "Connected" else "Not connected", color = if (connected) GalleryPalette.Teal else GalleryPalette.Error, fontWeight = FontWeight.Bold); Text(connectionMessage, fontSize = 13.sp, color = GalleryPalette.Muted) } }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) { VideoEngine.entries.forEach { engine -> Button(onClick = { onEngine(engine) }, modifier = Modifier.weight(1f), enabled = !generating, colors = if (videoEngine == engine) ButtonDefaults.buttonColors() else ButtonDefaults.outlinedButtonColors()) { Text(engine.label) } } }
        Text(videoEngine.detail, color = if (videoEngine == VideoEngine.Quality) GalleryPalette.Warning else GalleryPalette.Muted, fontSize = 13.sp)
        VideoPickerTile("Replacement person", "One clear reference image", referencePreview, imageLoading) { imagePicker.launch("image/*") }
        VideoPickerTile("Source video", "One visible target person. Audio stays on this phone.", videoPoster, videoLoading) { videoPicker.launch("video/*") }
        if (videoDurationMs > 2_750L) {
            Text("Trim start: %.1f s of %.1f s".format(trimStartMs / 1000f, videoDurationMs / 1000f), color = GalleryPalette.Muted)
            Slider(value = trimStartMs.toFloat(), onValueChange = { onTrimStart(it.toLong()) }, valueRange = 0f..(videoDurationMs - 2_750L).coerceAtLeast(0L).toFloat())
        }
        OutlinedTextField(value = prompt, onValueChange = onPrompt, label = { Text("Additional direction") }, minLines = 3, modifier = Modifier.fillMaxWidth())
        if (generating) Card { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Text(progressText.ifBlank { "Preparing video..." }, fontWeight = FontWeight.SemiBold); if (progressValue != null) LinearProgressIndicator(progress = { progressValue }, modifier = Modifier.fillMaxWidth()); OutlinedButton(onClick = onAbort, modifier = Modifier.fillMaxWidth()) { Text("Abort video") } } }
        error?.let { Text(it, color = GalleryPalette.Error, fontSize = 13.sp) }
        Button(onClick = onGenerate, enabled = connected && !imageLoading && !videoLoading, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text(if (generating) "Add Video to Queue" else "Generate Video", fontSize = 17.sp, fontWeight = FontWeight.Bold) }
        TextButton(onClick = onBackToImages, modifier = Modifier.fillMaxWidth()) { Text("Back to image workflows") }
        BottomNav(selected = Screen.Main, onGenerate = {}, onQueue = onQueue, onHistory = onHistory)
    }
}

@Composable
private fun VideoPickerTile(title: String, subtitle: String, bitmap: Bitmap?, loading: Boolean, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) { Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (bitmap != null) Image(bitmap.asImageBitmap(), null, contentScale = ContentScale.Fit, modifier = Modifier.size(86.dp).clip(RoundedCornerShape(8.dp)))
        else Box(Modifier.size(86.dp).background(GalleryPalette.SurfaceAlt, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) { if (loading) CircularProgressIndicator(Modifier.size(24.dp)) else Text("Select", color = GalleryPalette.Muted) }
        Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.Bold, fontSize = 17.sp); Text(subtitle, color = GalleryPalette.Muted, fontSize = 13.sp) }
    } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModelHomeScreen(
    selected: ModelFamily,
    readiness: Map<ModelFamily, String>,
    onSelect: (ModelFamily) -> Unit,
    onQueue: () -> Unit,
    onHistory: () -> Unit
) {
    Box(Modifier.fillMaxSize().padding(16.dp)) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Comfy Mobile", fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text("Models", color = GalleryPalette.Ink, fontSize = 16.sp)
            listOf(ModelFamily.Flux2Klein9B, ModelFamily.QwenImage21, ModelFamily.WanVideo).forEach { family ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (family == selected) GalleryPalette.SelectedSurface else GalleryPalette.White),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().clickable { onSelect(family) }
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(family.label, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(family.detail, color = GalleryPalette.Muted)
                        val status = readiness[family] ?: "Checking..."
                        Text(status, color = if (status.startsWith("Ready")) GalleryPalette.Coral else if (status == "Checking...") GalleryPalette.Warning else GalleryPalette.Error, fontSize = 12.sp)
                    }
                }
            }
            var legacyOpen by remember { mutableStateOf(false) }
            TextButton(onClick = { legacyOpen = !legacyOpen }) { Text(if (legacyOpen) "Hide Legacy Qwen" else "Legacy Qwen") }
            AnimatedVisibility(legacyOpen) {
                OutlinedButton(onClick = { onSelect(ModelFamily.LegacyQwen) }, modifier = Modifier.fillMaxWidth()) { Text("Open Legacy Qwen") }
            }
        }
        BottomNav(Screen.Home, onGenerate = {}, onQueue = onQueue, onHistory = onHistory, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScreen(
    modelFamily: ModelFamily,
    comfyAddress: String,
    connected: Boolean,
    connectionMessage: String,
    checking: Boolean,
    workflowMode: WorkflowMode,
    selectedUri: Uri?,
    imageReady: Boolean,
    preview: Bitmap?,
    poseImageReady: Boolean,
    posePreview: Bitmap?,
    characterSheetMode: CharacterSheetMode,
    characterSheetPreset: CharacterSheetPosePreset,
    characterSheetPanels: List<String>,
    characterSheetRenderStrategy: CharacterSheetRenderStrategy,
    characterSheetPanelSize: CharacterSheetPanelSize,
    poseUseFullReferencePhoto: Boolean,
    qwen21PoseSkeletonEnabled: Boolean,
    poseFastRolesConfirmed: Boolean,
    expressionCopyHeadDirection: Boolean,
    physiqueTransferScope: PhysiqueTransferScope,
    physiquePromptOverride: String,
    humanCreatorName: String,
    qwen21ReferencePreviews: List<Bitmap?>,
    qwen21ReferenceRoles: List<String>,
    qwen21ReferenceLoading: Boolean,
    sheetDesignerReferencePreviews: List<Bitmap?>,
    sheetDesignerReferenceRoles: List<String>,
    sheetDesignerViews: List<SheetDesignerView>,
    sheetDesignerBodyHeight: Int,
    poseStudioReady: Boolean,
    qwen21Transparent: Boolean,
    qwen21Aspect: Qwen21Aspect,
    prompt: String,
    negative: String,
    steps: Int,
    cfg: Float,
    megapixels: Float,
    denoise: Float,
    seed: String,
    lora1Enabled: Boolean,
    selectedLora1: String,
    lora2Enabled: Boolean,
    selectedLora2: String,
    loraChoices: List<String>,
    lora1Strength: Float,
    lora2Strength: Float,
    qwenPerformanceProfile: QwenPerformanceProfile,
    qwen21CacheMode: Qwen21CacheMode,
    qwenOptionalExtra1Enabled: Boolean,
    qwenOptionalSelectedExtra1: String,
    qwenOptionalExtra1Strength: Float,
    qwenOptionalExtra2Enabled: Boolean,
    qwenOptionalSelectedExtra2: String,
    qwenOptionalExtra2Strength: Float,
    advancedOpen: Boolean,
    generating: Boolean,
    imageLoading: Boolean,
    poseImageLoading: Boolean,
    progressText: String,
    progressValue: Float?,
    queueSize: Int,
    error: String?,
    onModels: () -> Unit,
    onSettings: () -> Unit,
    onUri: (Uri?) -> Unit,
    onPoseUri: (Uri?) -> Unit,
    onQwen21References: (List<Uri>) -> Unit,
    onQwen21ReferenceRole: (Int, String) -> Unit,
    onRemoveQwen21Reference: (Int) -> Unit,
    onSheetDesignerReferenceRole: (Int, String) -> Unit,
    onRemoveSheetDesignerReference: (Int) -> Unit,
    onSheetDesignerView: (SheetDesignerView, Boolean) -> Unit,
    onSheetDesignerBodyHeight: (Int) -> Unit,
    onOpenPoseStudio: (String?) -> Unit,
    onQwen21Transparent: (Boolean) -> Unit,
    onQwen21Aspect: (Qwen21Aspect) -> Unit,
    onCharacterSheetMode: (CharacterSheetMode) -> Unit,
    onCharacterSheetRenderStrategy: (CharacterSheetRenderStrategy) -> Unit,
    onCharacterSheetPanelSize: (CharacterSheetPanelSize) -> Unit,
    onPoseUseFullReferencePhoto: (Boolean) -> Unit,
    onQwen21PoseSkeletonEnabled: (Boolean) -> Unit,
    onConfirmPoseFastRoles: () -> Unit,
    onExpressionCopyHeadDirection: (Boolean) -> Unit,
    onPhysiqueTransferScope: (PhysiqueTransferScope) -> Unit,
    onPhysiquePromptOverride: (String) -> Unit,
    onHumanCreatorName: (String) -> Unit,
    onCharacterSheetPreset: (CharacterSheetPosePreset) -> Unit,
    onCharacterSheetPanel: (Int, String) -> Unit,
    onPrompt: (String) -> Unit,
    onNegative: (String) -> Unit,
    onSteps: (Int) -> Unit,
    onCfg: (Float) -> Unit,
    onMegapixels: (Float) -> Unit,
    onDenoise: (Float) -> Unit,
    onSeed: (String) -> Unit,
    onLora1Enabled: (Boolean) -> Unit,
    onSelectedLora1: (String) -> Unit,
    onLora2Enabled: (Boolean) -> Unit,
    onSelectedLora2: (String) -> Unit,
    onRefreshLoras: () -> Unit,
    onLora1Strength: (Float) -> Unit,
    onLora2Strength: (Float) -> Unit,
    onQwenPerformanceProfile: (QwenPerformanceProfile) -> Unit,
    onQwen21CacheMode: (Qwen21CacheMode) -> Unit,
    onQwenOptionalExtra1Enabled: (Boolean) -> Unit,
    onQwenOptionalSelectedExtra1: (String) -> Unit,
    onQwenOptionalExtra1Strength: (Float) -> Unit,
    onQwenOptionalExtra2Enabled: (Boolean) -> Unit,
    onQwenOptionalSelectedExtra2: (String) -> Unit,
    onQwenOptionalExtra2Strength: (Float) -> Unit,
    onAdvancedOpen: (Boolean) -> Unit,
    onGenerate: () -> Unit,
    onAddQueue: () -> Unit,
    onRunQueue: () -> Unit,
    onAbort: () -> Unit,
    onQueue: () -> Unit,
    onHistory: () -> Unit
) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        onUri(uri)
    }
    val posePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        onPoseUri(uri)
    }
    val referencePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        onQwen21References(uris)
    }
    val visibleLoraChoices = loraChoices
    val context = LocalContext.current
    val maskPrefs = context.getSharedPreferences("comfyapp", Context.MODE_PRIVATE)
    val favoritesStore = remember { GenerationFavoritesStore(maskPrefs) }
    var favoritesOpen by remember { mutableStateOf(false) }
    var favoriteRestoreError by remember { mutableStateOf<String?>(null) }
    val imagePath = if (imageReady) maskPrefs.getString("${workspaceStateKey(modelFamily, workflowMode)}_image_path", null) else null
    val targetMask = rememberTargetMaskDraft(maskPrefs, "${workspaceStateKey(modelFamily, workflowMode)}_target_mask", imagePath)
    TargetMaskDialogHost(targetMask, preview)
    if (favoritesOpen) GenerationFavoritesSheet(
        favorites = favoritesStore.items,
        onDismiss = { favoritesOpen = false },
        onApply = { favorite ->
            if (favoritesStore.apply(context, favorite.snapshot)) favoritesOpen = false
            else favoriteRestoreError = "Could not restore this saved combination."
        },
        onDelete = favoritesStore::delete
    )
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
                .padding(top = 8.dp, bottom = if (imeVisible) 16.dp else 164.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text(modelFamily.label.uppercase(), fontSize = 12.sp, color = GalleryPalette.Teal, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(modelFamily.workflowLabel(workflowMode), fontSize = 23.sp, fontWeight = FontWeight.Bold, color = GalleryPalette.Ink, maxLines = 2, fontFamily = GalleryDisplayFont)
                }
                    TextButton(onClick = onModels, modifier = Modifier.heightIn(min = 48.dp)) { Text("Workflows") }
                TextButton(onClick = onSettings, modifier = Modifier.heightIn(min = 48.dp)) { Text("Settings") }
            }
            if (modelFamily == ModelFamily.QwenImage21) {
                Text(
                    modelFamily.executionSummary(workflowMode, qwenPerformanceProfile, steps),
                    color = GalleryPalette.Muted,
                    fontSize = 12.sp
                )
            }
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(if (connected) GalleryPalette.PositiveSurface else GalleryPalette.WarningSurface).padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(if (connected) GalleryPalette.Teal else GalleryPalette.Warning))
                Spacer(Modifier.width(8.dp))
                Text(if (connected) "Connected" else if (checking) "Connecting" else "Offline", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                Spacer(Modifier.width(8.dp))
                Text(comfyAddress, color = GalleryPalette.Muted, fontSize = 12.sp, maxLines = 1, modifier = Modifier.weight(1f))
            }
            if (connected && connectionMessage.startsWith("ComfyUI is busy")) {
                Text(connectionMessage, color = GalleryPalette.Warning, fontSize = 12.sp)
            }
            OutlinedButton(onClick = { favoritesOpen = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)) {
                Text("Saved combinations${if (favoritesStore.items.isNotEmpty()) " · ${favoritesStore.items.size}" else ""}")
            }
            favoriteRestoreError?.let { Text(it, color = GalleryPalette.Error, fontSize = 12.sp) }

        if (!(modelFamily == ModelFamily.QwenImage21 && workflowMode.isQwen21Create())) Row(
            Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ImagePickerTile(
            title = when {
                workflowMode.isQwenSheetDesigner() -> "Character identity"
                workflowMode.isQwen21PoseStudio() -> "Character reference"
                workflowMode == WorkflowMode.Qwen21CharacterReplacementFast -> "1. Source scene"
                workflowMode == WorkflowMode.Qwen21PoseFast -> "1. Action photo"
                workflowMode.isQwenStandardHumanCreator() -> "1. Front reference"
                workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21StandardPhysiqueTransfer -> "1. Person to edit"
                workflowMode.isQwenStandardReferenceTransfer() -> "1. Person to edit"
                workflowMode.needsPoseImage -> "1. Character reference"
                workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21StandardCharacterSheet -> "1. Identity reference"
                else -> "Input image"
            },
            subtitle = when {
                workflowMode.isQwenSheetDesigner() -> "Person whose appearance the generated views should follow"
                workflowMode.isQwen21PoseStudio() -> "Image remains private and is uploaded through encrypted transport"
                workflowMode == WorkflowMode.Qwen21CharacterReplacementFast -> "Pose, expression, framing, lighting and background to preserve"
                workflowMode == WorkflowMode.Qwen21PoseFast -> "Canvas, pose, and scene to preserve"
                workflowMode.needsPoseImage || workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21StandardCharacterSheet -> "Identity, pose, and scene"
                workflowMode.isQwenStandardHumanCreator() -> "Required. Full-body front view; identity and front details"
                workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21StandardPhysiqueTransfer -> "Required. Canvas: face, pose, scene, framing, and lighting stay here"
                workflowMode.isQwenStandardReferenceTransfer() -> "Required. Identity, appearance, scene, and lighting"
                workflowMode.needsPoseImage -> "Identity and appearance to transfer"
                workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21StandardCharacterSheet -> "Required. Face, hair, and defining details"
                else -> "Tap to select from Gallery"
            },
            preview = preview,
            overlayMaskStrokes = if (targetMask.encoded.isNotBlank()) runCatching { decodeMaskStrokes(targetMask.encoded) }.getOrDefault(emptyList()) else emptyList(),
            loading = imageLoading,
            compact = workflowMode.needsPoseImage || workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21StandardCharacterSheet,
            modifier = if (workflowMode.needsPoseImage || workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21StandardCharacterSheet) Modifier.weight(1f) else Modifier.weight(1f),
            onClick = { picker.launch("image/*") }
            )
            if (workflowMode.needsPoseImage || workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21StandardCharacterSheet) {
                ImagePickerTile(
                    title = when (workflowMode.qwen21OriginalMode()) {
                        WorkflowMode.Qwen21CharacterReplacementFast -> "2. Replacement character"
                        WorkflowMode.Qwen21StandardHumanCreator -> "2. Back reference"
                        WorkflowMode.Qwen21StandardCharacterSheet -> "2. Full-body (optional)"
                        WorkflowMode.Qwen21StandardPoseTransfer -> if (workflowMode == WorkflowMode.Qwen21PoseFast) "2. Replacement person" else "2. Pose reference"
                        WorkflowMode.Qwen21StandardExpressionTransfer -> "2. Expression reference"
                        WorkflowMode.Qwen21StandardPhysiqueTransfer -> "2. Physique reference"
                        else -> "2. Target pose"
                    },
                    subtitle = when (workflowMode.qwen21OriginalMode()) {
                        WorkflowMode.Qwen21CharacterReplacementFast -> "Whole-person identity, physique, clothing and accessories to transfer"
                        WorkflowMode.Qwen21StandardHumanCreator -> "Same person, back view"
                        WorkflowMode.Qwen21StandardCharacterSheet -> "Body and outfit details"
                        WorkflowMode.Qwen21StandardPoseTransfer -> if (workflowMode == WorkflowMode.Qwen21PoseFast) "Identity, appearance, and clothing to transfer" else "Pose only"
                        WorkflowMode.Qwen21StandardExpressionTransfer -> "Expression only"
                        WorkflowMode.Qwen21StandardPhysiqueTransfer -> "Body details"
                        else -> "Reference image"
                    },
                    preview = posePreview,
                    loading = poseImageLoading,
                    compact = true,
                    modifier = Modifier.weight(1f),
                    onClick = { posePicker.launch("image/*") }
                )
            }
        }

        if (workflowMode == WorkflowMode.Qwen21PoseFast && !poseFastRolesConfirmed) {
            Card(colors = CardDefaults.cardColors(containerColor = GalleryPalette.WarningSurface)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Review saved image roles", fontWeight = FontWeight.Bold)
                    Text("Saved images have not been moved. Image 1 is now the action photo; image 2 is the replacement person. Check both previews above, reselect either image if needed, then confirm before generating.", color = GalleryPalette.Ink, fontSize = 13.sp)
                    OutlinedButton(onClick = onConfirmPoseFastRoles, modifier = Modifier.fillMaxWidth()) {
                        Text("Confirm image roles")
                    }
                }
            }
        }

        if (supportsTargetMask(modelFamily, workflowMode) && imageReady) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = targetMask::openEditor, modifier = Modifier.weight(1f).height(48.dp), enabled = preview != null) {
                        Text(if (targetMask.encoded.isNotBlank()) "Edit mask" else "Paint edit area")
                    }
                    if (targetMask.encoded.isNotBlank()) {
                        OutlinedButton(onClick = targetMask::clear, modifier = Modifier.height(48.dp)) { Text("Clear") }
                    }
                }
                Text(
                    if (targetMask.encoded.isNotBlank()) "Mask ready: only the painted area is regenerated."
                    else "No mask selected: the workflow edits the full image.",
                    color = GalleryPalette.Muted,
                    fontSize = 12.sp
                )
            }
        }

        if (modelFamily == ModelFamily.QwenImage21) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Canvas", fontWeight = FontWeight.Bold)
                Qwen21Aspect.entries.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { option ->
                            val buttonModifier = if (row.size == 1) Modifier.fillMaxWidth() else Modifier.weight(1f)
                            if (option == qwen21Aspect) Button(onClick = { onQwen21Aspect(option) }, modifier = buttonModifier.height(48.dp)) {
                                Text(option.label, maxLines = 1)
                            } else OutlinedButton(onClick = { onQwen21Aspect(option) }, modifier = buttonModifier.height(48.dp)) {
                                Text(option.label, maxLines = 1)
                            }
                        }
                    }
                }
                if (workflowMode.isQwen21Create()) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) {
                            Text("Transparent background", fontWeight = FontWeight.SemiBold)
                            Text("Request an alpha background for isolated assets", color = GalleryPalette.Muted, fontSize = 12.sp)
                        }
                        Switch(checked = qwen21Transparent, onCheckedChange = onQwen21Transparent)
                    }
                }
            }
        }

        if (workflowMode.isQwen21MultiReference()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Ordered references", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Picture 1 is the canvas above. Assign one job to every additional picture.", color = GalleryPalette.Muted, fontSize = 13.sp)
                qwen21ReferencePreviews.forEachIndexed { index, bitmap ->
                    Card(shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = GalleryPalette.SurfaceAlt)) {
                        Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (bitmap != null) Image(bitmap.asImageBitmap(), null, contentScale = ContentScale.Fit, modifier = Modifier.size(70.dp).clip(RoundedCornerShape(6.dp)))
                            OutlinedTextField(value = qwen21ReferenceRoles.getOrElse(index) { "" }, onValueChange = { onQwen21ReferenceRole(index, it) }, label = { Text("Picture ${index + 2} role") }, modifier = Modifier.weight(1f))
                            TextButton(onClick = { onRemoveQwen21Reference(index) }) { Text("Remove") }
                        }
                    }
                }
                OutlinedButton(onClick = { referencePicker.launch("image/*") }, enabled = !qwen21ReferenceLoading && qwen21ReferencePreviews.size < 9, modifier = Modifier.fillMaxWidth()) {
                    Text(if (qwen21ReferenceLoading) "Importing..." else "Add reference images")
                }
            }
        }

        if (workflowMode.isQwenSheetDesigner()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Views to generate", fontWeight = FontWeight.Bold)
                SheetDesignerView.entries.chunked(2).forEach { rowViews ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        rowViews.forEach { view ->
                            val selected = view in sheetDesignerViews
                            val modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                            if (selected) Button(onClick = { onSheetDesignerView(view, false) }, modifier = modifier) {
                                Text(view.label, maxLines = 2)
                            } else OutlinedButton(onClick = { onSheetDesignerView(view, true) }, modifier = modifier) {
                                Text(view.label, maxLines = 2)
                            }
                        }
                        if (rowViews.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                Text("Body height ${sheetDesignerBodyHeight}px", color = GalleryPalette.Muted, fontSize = 13.sp)
                Slider(
                    value = sheetDesignerBodyHeight.toFloat(),
                    onValueChange = { onSheetDesignerBodyHeight(it.toInt()) },
                    valueRange = 512f..2048f,
                    steps = 47
                )
                Text("Additional references (optional)", fontWeight = FontWeight.SemiBold)
                sheetDesignerReferencePreviews.forEachIndexed { index, bitmap ->
                    Card(shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = GalleryPalette.SurfaceAlt)) {
                        Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (bitmap != null) Image(bitmap.asImageBitmap(), null, contentScale = ContentScale.Fit,
                                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(6.dp)))
                            Column(Modifier.weight(1f)) {
                                Text("Reference ${index + 1}", fontWeight = FontWeight.Medium)
                                val roles = SheetDesignerReferenceRole.entries
                                val selectedRole = roles.firstOrNull { it.id == sheetDesignerReferenceRoles.getOrNull(index) }
                                    ?: SheetDesignerReferenceRole.SameCharacter
                                TextButton(onClick = {
                                    onSheetDesignerReferenceRole(index, roles[(roles.indexOf(selectedRole) + 1) % roles.size].id)
                                }) { Text("Role: ${selectedRole.label} · change") }
                            }
                            TextButton(onClick = { onRemoveSheetDesignerReference(index) }) { Text("Remove") }
                        }
                    }
                }
                OutlinedButton(onClick = { referencePicker.launch("image/*") },
                    enabled = !qwen21ReferenceLoading && sheetDesignerReferencePreviews.size < 3,
                    modifier = Modifier.fillMaxWidth()) {
                    Text(if (qwen21ReferenceLoading) "Importing..." else "Add reference")
                }
            }
        }

        if (workflowMode.isQwen21PoseStudio()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val context = androidx.compose.ui.platform.LocalContext.current
                val savedPose = remember { runCatching { File(context.filesDir, "qwen21_pose_studio_state.json").readText() }.getOrDefault("") }
                InlinePoseStudio(comfyAddress, savedPose) { onOpenPoseStudio(it) }
                OutlinedButton(onClick = { onOpenPoseStudio(null) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text("Advanced pose controls")
                }
                Text(if (poseStudioReady) "Pose saved on this phone · mannequin data only" else
                    "Set the mannequin pose before generating. Your character photo is not sent to the pose editor.",
                    color = GalleryPalette.Muted, fontSize = 13.sp)
            }
        }

        AnimatedVisibility(visible = workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21StandardCharacterSheet) {
            CharacterSheetControls(
                mode = characterSheetMode,
                preset = characterSheetPreset,
                panels = characterSheetPanels,
                renderStrategy = characterSheetRenderStrategy,
                panelSize = characterSheetPanelSize,
                onMode = onCharacterSheetMode,
                onRenderStrategy = onCharacterSheetRenderStrategy,
                onPanelSize = onCharacterSheetPanelSize,
                onPreset = onCharacterSheetPreset,
                onPanel = onCharacterSheetPanel
            )
        }

        AnimatedVisibility(visible = workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21StandardPhysiqueTransfer) {
            PhysiqueTransferScopeControl(
                scope = physiqueTransferScope,
                promptOverride = physiquePromptOverride,
                useQwen21Tags = modelFamily == ModelFamily.QwenImage21,
                onScope = onPhysiqueTransferScope,
                onPromptOverride = onPhysiquePromptOverride
            )
        }

        AnimatedVisibility(visible = workflowMode.isQwenStandardHumanCreator()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = humanCreatorName,
                    onValueChange = onHumanCreatorName,
                    label = { Text("Person name") },
                    placeholder = { Text("Example: Alex") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Creates six separate full-body references: front, left and right three-quarter, left and right profile, and back. Save Pack puts all six in one device folder.",
                    color = GalleryPalette.Muted,
                    fontSize = 13.sp
                )
            }
        }

        if (workflowMode != WorkflowMode.Qwen21StandardPhysiqueTransfer) {
            OutlinedTextField(
                value = prompt,
                onValueChange = onPrompt,
            label = { Text(if (workflowMode == WorkflowMode.Qwen21CharacterReplacementFast || workflowMode.isQwenSheetDesigner() || workflowMode.isQwen21PoseStudio() || workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21StandardCharacterSheet || workflowMode.isQwenStandardReferenceTransfer() || workflowMode.isQwenStandardHumanCreator()) "Additional direction" else "Prompt") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 152.dp, max = 240.dp),
                singleLine = false,
                minLines = 4,
                maxLines = 8
            )
        }

        if (queueSize > 0 || generating) {
            Card(colors = CardDefaults.cardColors(containerColor = GalleryPalette.SurfaceAlt), shape = RoundedCornerShape(8.dp)) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (generating) "Active job" else "Queue ready", fontWeight = FontWeight.Bold)
                        Text(
                            if (queueSize > 0) "$queueSize queued locally" else "No waiting jobs",
                            color = GalleryPalette.Muted,
                            fontSize = 13.sp
                        )
                    }
                    if (generating) {
                        OutlinedButton(onClick = onAbort) { Text("Abort") }
                    } else if (queueSize > 0) {
                        Button(onClick = onRunQueue) { Text("Run Queue") }
                    }
                }
            }
        }

        if (advancedOpen) {
            ModalBottomSheet(
                onDismissRequest = { onAdvancedOpen(false) },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = GalleryPalette.White
            ) {
                Column(Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Advanced", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                            Text("LoRAs and generation controls", color = GalleryPalette.Muted, fontSize = 13.sp)
                        }
                        TextButton(onClick = { onAdvancedOpen(false) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Done") }
                    }
                        if (modelFamily == ModelFamily.QwenImage21 && workflowMode.isQwen21Turbo()) {
                            Text("${if (workflowMode.isQwen21TurboQ8()) "Q8_0" else "F16"} Turbo GGUF · W4A8 encoder · fixed 8 steps · Euler · CFG 1.0", color = GalleryPalette.Muted, fontSize = 13.sp)
                        } else if (modelFamily == ModelFamily.QwenImage21 && workflowMode.isQwen21Fast()) {
                            Text(
                                if (workflowMode.isQwenSheetDesigner() || workflowMode.isQwen21PoseStudio())
                                    "Experimental · Pruna 8-step graph; custom conditioning quality not validated"
                                else "Verified Pruna 8-step · Kitchen Attention · CFG 1.0",
                                color = GalleryPalette.Muted,
                                fontSize = 13.sp
                            )
                        } else if (modelFamily == ModelFamily.QwenImage21 && workflowMode.qwen21OriginalMode() != WorkflowMode.Qwen21Pruna8Step && !workflowMode.isQwen21Turbo()) {
                        Text("Performance profile", fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            QwenPerformanceProfile.entries.forEach { profile ->
                                val selected = qwenPerformanceProfile == profile
                                val buttonModifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                if (selected) Button(onClick = { onQwenPerformanceProfile(profile) }, modifier = buttonModifier) {
                                    Text(profile.displayLabel(modelFamily, workflowMode), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                } else OutlinedButton(onClick = { onQwenPerformanceProfile(profile) }, modifier = buttonModifier) {
                                    Text(profile.displayLabel(modelFamily, workflowMode), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        val activeSteps = qwenPerformanceProfile.effectiveSteps(modelFamily, steps)
                        Text(modelFamily.executionSummary(workflowMode, qwenPerformanceProfile, activeSteps), color = GalleryPalette.Muted, fontSize = 13.sp)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (modelFamily != ModelFamily.QwenImage21 && workflowMode.loraCapability == LoraCapability.StandardTwo) {
                            LoraSlot(
                                title = "LoRA 1",
                                enabled = lora1Enabled,
                                selectedLora = selectedLora1,
                                loraChoices = visibleLoraChoices,
                                strength = lora1Strength,
                                onEnabled = onLora1Enabled,
                                onSelectedLora = onSelectedLora1,
                                onStrength = onLora1Strength
                            )
                            LoraSlot(
                                title = "LoRA 2",
                                enabled = lora2Enabled,
                                selectedLora = selectedLora2,
                                loraChoices = visibleLoraChoices,
                                strength = lora2Strength,
                                onEnabled = onLora2Enabled,
                                onSelectedLora = onSelectedLora2,
                                onStrength = onLora2Strength
                            )
                            OutlinedButton(onClick = onRefreshLoras, modifier = Modifier.fillMaxWidth()) {
                                Text("Refresh LoRA List")
                            }
                        }
                        if (modelFamily == ModelFamily.QwenImage21 && workflowMode.qwen21OriginalMode() != WorkflowMode.Qwen21Pruna8Step) {
                            Text("Optional Qwen Image 2.1 LoRAs", fontWeight = FontWeight.Bold)
                            Text(
                                "All LoRAs installed in ComfyUI are available. Some adapters are checkpoint- or sampler-specific; incompatible combinations may be rejected by ComfyUI or change generation behavior.",
                                color = GalleryPalette.Muted,
                                fontSize = 13.sp
                            )
                            LoraSlot(
                                title = "Optional Qwen 2.1 LoRA 1",
                                enabled = qwenOptionalExtra1Enabled,
                                selectedLora = qwenOptionalSelectedExtra1,
                                loraChoices = visibleLoraChoices,
                                strength = qwenOptionalExtra1Strength,
                                onEnabled = onQwenOptionalExtra1Enabled,
                                onSelectedLora = onQwenOptionalSelectedExtra1,
                                onStrength = onQwenOptionalExtra1Strength
                            )
                            LoraSlot(
                                title = "Optional Qwen 2.1 LoRA 2",
                                enabled = qwenOptionalExtra2Enabled,
                                selectedLora = qwenOptionalSelectedExtra2,
                                loraChoices = visibleLoraChoices,
                                strength = qwenOptionalExtra2Strength,
                                onEnabled = onQwenOptionalExtra2Enabled,
                                onSelectedLora = onQwenOptionalSelectedExtra2,
                                onStrength = onQwenOptionalExtra2Strength
                            )
                            OutlinedButton(onClick = onRefreshLoras, modifier = Modifier.fillMaxWidth()) {
                                Text("Refresh LoRA List")
                            }
                        }
                            if (workflowMode == WorkflowMode.Qwen21PoseFast) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Use action-photo pose skeleton", fontWeight = FontWeight.Bold)
                                        Text("Body and hands guide pose; face details are not extracted", color = GalleryPalette.Muted, fontSize = 13.sp)
                                    }
                                    Switch(checked = qwen21PoseSkeletonEnabled, onCheckedChange = onQwen21PoseSkeletonEnabled)
                                }
                            } else if (workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21StandardPoseTransfer) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Use full reference photo", fontWeight = FontWeight.Bold)
                                        Text("For props or interactions; may copy more reference detail", color = GalleryPalette.Muted, fontSize = 13.sp)
                                    }
                                    Switch(checked = poseUseFullReferencePhoto, onCheckedChange = onPoseUseFullReferencePhoto)
                                }
                            }
                        if (workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21StandardExpressionTransfer) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Copy head direction and gaze", fontWeight = FontWeight.Bold)
                                    Text("Off keeps the person-to-edit framing and gaze", color = GalleryPalette.Muted, fontSize = 13.sp)
                                }
                                Switch(checked = expressionCopyHeadDirection, onCheckedChange = onExpressionCopyHeadDirection)
                            }
                        }
                        if (workflowMode.qwen21OriginalMode() != WorkflowMode.QwenEdit && workflowMode.qwen21OriginalMode() != WorkflowMode.Qwen21Pruna8Step) {
                            OutlinedTextField(value = negative, onValueChange = onNegative, label = { Text("Negative prompt") }, modifier = Modifier.fillMaxWidth())
                        }
                        if (workflowMode.isQwen21Turbo()) {
                            Text("Turbo GGUF ${if (workflowMode.isQwen21TurboQ8()) "Q8_0" else "F16"} · W4A8 encoder · fixed 8 steps · Euler · CFG 1.0 · optional Qwen 2.1 style/character LoRAs", color = GalleryPalette.Muted, fontSize = 13.sp)
                        } else if (workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21Pruna8Step || workflowMode.isQwen21Fast()) {
                            Text(
                                if (workflowMode.isQwen21Fast()) "Pruna 8-step · Kitchen Attention · Euler · CFG 1.0 · LoRA strength 1.0"
                                else "Pruna adapter · 8 steps · CFG 1.0 · Euler · strength 1.0",
                                color = GalleryPalette.Muted, fontSize = 13.sp
                            )
                        } else if (modelFamily == ModelFamily.QwenImage21 && qwenPerformanceProfile != QwenPerformanceProfile.Custom) {
                            Text("${qwenPerformanceProfile.effectiveSteps(modelFamily, steps)} steps and CFG 1.0 are fixed by ${qwenPerformanceProfile.label} mode.", color = GalleryPalette.Muted, fontSize = 13.sp)
                        } else if (!workflowMode.isQwen21Turbo() && (workflowMode != WorkflowMode.Qwen21StandardCharacterSheet && !workflowMode.isQwenStandardHumanCreator() || qwenPerformanceProfile == QwenPerformanceProfile.Custom)) {
                            NumberStepper("Steps", steps.toString(), { onSteps(it.toIntOrNull()?.coerceIn(1, 40) ?: 6) })
                            Text("CFG ${"%.1f".format(cfg)}")
                            Slider(value = cfg, onValueChange = onCfg, valueRange = 1f..12f)
                        }
                        if (modelFamily == ModelFamily.QwenImage21) {
                            Text("KV cache", fontWeight = FontWeight.Bold)
                            if (workflowMode.isQwen21Turbo()) {
                                Text("Auto / full precision (lossless). 6 GB GPUs may offload weights to system RAM.", color = GalleryPalette.Muted, fontSize = 12.sp)
                            } else {
                                Qwen21CacheMode.entries.chunked(2).forEach { row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                        row.forEach { mode ->
                                            if (qwen21CacheMode == mode) Button(onClick = { onQwen21CacheMode(mode) }, modifier = Modifier.weight(1f)) { Text(mode.label, fontSize = 12.sp) }
                                            else OutlinedButton(onClick = { onQwen21CacheMode(mode) }, modifier = Modifier.weight(1f)) { Text(mode.label, fontSize = 12.sp) }
                                        }
                                    }
                                }
                                Text("The cache can reduce repeated conditioning work when it fits. Auto may use system RAM or skip caching, so compare generation times; it is not guaranteed to make every run faster. Auto / Int8 remains the default.", color = GalleryPalette.Muted, fontSize = 12.sp)
                            }
                        }
                        if (!workflowMode.isQwen21Turbo() && workflowMode.qwen21OriginalMode() != WorkflowMode.Qwen21Pruna8Step && !workflowMode.isQwen21Fast() && (workflowMode.qwen21OriginalMode() == WorkflowMode.QwenEdit || workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21StandardCreate || workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21StandardCharacterSheet || workflowMode.isQwenStandardReferenceTransfer() || workflowMode.isQwenStandardHumanCreator())) {
                            Text("Denoise ${"%.2f".format(denoise)}")
                            Slider(value = denoise, onValueChange = onDenoise, valueRange = 0f..1f, steps = 19)
                        } else if (!workflowMode.isQwen21Turbo() && workflowMode.qwen21OriginalMode() != WorkflowMode.Qwen21Pruna8Step && !workflowMode.isQwen21Fast()) {
                            Text("Megapixels ${"%.2f".format(megapixels)}")
                            Slider(value = megapixels, onValueChange = onMegapixels, valueRange = 0.25f..2f, steps = 6)
                        }
                        OutlinedTextField(value = seed, onValueChange = onSeed, label = { Text("Seed, blank for random") }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        } else {
            OutlinedButton(onClick = { onAdvancedOpen(true) }, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)) {
                val profileHint = if (modelFamily == ModelFamily.QwenImage21) {
                    modelFamily.executionSummary(workflowMode, qwenPerformanceProfile, steps)
                } else "LoRAs and controls"
                Text("Advanced  ·  $profileHint")
            }
        }

        if (generating) {
            Card(colors = CardDefaults.cardColors(containerColor = GalleryPalette.SurfaceAlt), shape = RoundedCornerShape(8.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(progressText.ifBlank { "Generating..." }, fontWeight = FontWeight.Bold)
                    if (progressValue != null) {
                        LinearProgressIndicator(progress = { progressValue.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    Text("Live updates come from ComfyUI websocket node events.", color = GalleryPalette.Muted, fontSize = 12.sp)
                }
            }
        }

        error?.let { Text(it, color = GalleryPalette.Error, fontWeight = FontWeight.Bold) }

        }
        if (!imeVisible) Column(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .background(GalleryPalette.Canvas).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val canGenerate = (imageReady || (modelFamily == ModelFamily.QwenImage21 && workflowMode.isQwen21Create())) &&
                (!workflowMode.needsPoseImage || poseImageReady) &&
                (workflowMode != WorkflowMode.Qwen21PoseFast || poseFastRolesConfirmed) &&
                (!workflowMode.isQwen21MultiReference() || qwen21ReferencePreviews.isNotEmpty()) &&
                (prompt.isNotBlank() || workflowMode.isQwen21Create() || workflowMode == WorkflowMode.Qwen21CharacterReplacementFast || workflowMode.isQwenSheetDesigner() || workflowMode.isQwen21PoseStudio() || workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21StandardCharacterSheet || workflowMode.isQwenStandardReferenceTransfer() || workflowMode.isQwenStandardHumanCreator()) &&
                (!workflowMode.isQwen21PoseStudio() || poseStudioReady) &&
                !imageLoading && !poseImageLoading
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onGenerate, enabled = canGenerate, modifier = Modifier.weight(1.25f).height(52.dp)) {
                    Text(if (generating) "Add Next" else "Generate", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(onClick = onAddQueue, enabled = canGenerate, modifier = Modifier.weight(1f).height(52.dp)) {
                    Text("Add to queue", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
            BottomNav(selected = Screen.Main, onGenerate = {}, onQueue = onQueue, onHistory = onHistory)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModelWorkspaceTabs(modelFamily: ModelFamily, selected: WorkflowMode, onSelected: (WorkflowMode) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(modelFamily.label, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        val allModes = modelFamily.workflowTasks()
        val primaryModes = if (modelFamily == ModelFamily.QwenImage21)
            listOf(WorkflowMode.Qwen21StandardCreate, WorkflowMode.QwenEdit, WorkflowMode.Qwen21MultiReference)
        else allModes.take(3)
        primaryModes.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { mode ->
                    val label = if (mode == WorkflowMode.Qwen21MultiReference) "References" else modelFamily.workflowLabel(mode)
                    val buttonModifier = if (row.size == 1) Modifier.fillMaxWidth() else Modifier.weight(1f)
                    if (mode == selected) Button(onClick = { onSelected(mode) }, modifier = buttonModifier.height(48.dp)) {
                        Text(label, maxLines = 1)
                    } else OutlinedButton(onClick = { onSelected(mode) }, modifier = buttonModifier.height(48.dp)) {
                        Text(label, maxLines = 1)
                    }
                }
            }
        }
        var expanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = if (selected in primaryModes) "More workflows" else "${modelFamily.workflowLabel(selected)} - ${selected.description}",
                onValueChange = {},
                readOnly = true,
                label = { Text("Workspace tab") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState())
            ) {
        allModes.filterNot { it in primaryModes || it.isQwen21Turbo() }.forEach { mode ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(modelFamily.workflowLabel(mode), fontWeight = FontWeight.Bold)
                                Text(modelFamily.workflowDescription(mode), color = GalleryPalette.Muted, fontSize = 12.sp)
                            }
                        },
                        onClick = {
                            expanded = false
                            onSelected(mode)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorkflowChooserSheet(
    selectedFamily: ModelFamily,
    selectedMode: WorkflowMode,
    search: String,
    recentWorkflowKeys: List<String>,
    onSearch: (String) -> Unit,
    onClearRecent: () -> Unit,
    onRemoveRecent: (String) -> Unit,
    onDismiss: () -> Unit,
    onSelect: (ModelFamily, WorkflowMode) -> Unit
) {
    var turboExpanded by remember(search) {
        mutableStateOf(search.contains("turbo", true) || search.contains("q8", true) || search.contains("f16", true))
    }
    val recent = remember(recentWorkflowKeys, search) {
        recentWorkflowKeys.mapNotNull { key ->
            val family = runCatching { ModelFamily.valueOf(key.substringBefore(':')) }.getOrNull()
            val mode = runCatching { WorkflowMode.valueOf(key.substringAfter(':', "")) }.getOrNull()
            if (family != null && mode != null && mode in family.workspaceModes()) family to mode else null
        }.distinctBy { (family, mode) -> family to mode }
            .filter { (family, mode) -> family.matchesWorkflowQuery(mode, search) }
    }
    val groupedModes = remember(search) {
        ModelFamily.entries.mapNotNull { family ->
            family to family.workflowTasks().filter { family.matchesWorkflowQuery(it, search) }
        }.filter { (_, modes) -> modes.isNotEmpty() }
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.94f).padding(horizontal = 8.dp, vertical = 8.dp),
            shape = RoundedCornerShape(18.dp),
            color = GalleryPalette.Canvas
        ) {
            Column(
                Modifier.fillMaxSize().imePadding().padding(horizontal = 18.dp).padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("WORKFLOW LIBRARY", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GalleryPalette.Teal)
                    Text("Choose what to make", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = GalleryPalette.Ink, fontFamily = GalleryDisplayFont)
                }
                TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Close") }
            }
            OutlinedTextField(
                value = search,
                onValueChange = onSearch,
                singleLine = true,
                placeholder = { Text("Search models and workflows") },
                modifier = Modifier.fillMaxWidth()
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (recent.isNotEmpty()) {
                    item(key = "recent-header") {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("RECENT", color = GalleryPalette.Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            TextButton(onClick = onClearRecent) { Text("Clear") }
                        }
                    }
                    items(recent, key = { (family, mode) -> "recent:${family.name}:${mode.name}" }) { (family, mode) ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            WorkflowChoiceRow(
                                family,
                                mode,
                                family == selectedFamily && mode == selectedMode,
                                modifier = Modifier.weight(1f)
                            ) { onSelect(family, mode) }
                            TextButton(onClick = { onRemoveRecent("${family.name}:${mode.name}") }) {
                                Text("Remove")
                            }
                        }
                    }
                    item(key = "all-models-header") {
                        Text("ALL MODELS", color = GalleryPalette.Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                groupedModes.forEach { (family, modes) ->
                    val sections = if (family == ModelFamily.QwenImage21) listOf(
                        "QWEN IMAGE 2.1 · STANDARD" to modes.filterNot { it.isQwen21Fast() || it.isQwen21Turbo() },
                        "QWEN IMAGE 2.1 · PRUNA FAST" to modes.filter { it.isQwen21Fast() },
                        "QWEN IMAGE 2.1 · TURBO GGUF" to modes.filter { it.isQwen21Turbo() }
                    ) else listOf(family.label.uppercase() to modes)
                    sections.filter { it.second.isNotEmpty() }.forEachIndexed { sectionIndex, (title, sectionModes) ->
                        val isTurbo = family == ModelFamily.QwenImage21 && sectionModes.all { it.isQwen21Turbo() }
                        if (isTurbo) {
                            item(key = "family:${family.name}:turbo-toggle") {
                                Surface(
                                    onClick = { turboExpanded = !turboExpanded },
                                    shape = RoundedCornerShape(8.dp),
                                    color = GalleryPalette.SurfaceAlt,
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                                ) {
                                    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text("Turbo GGUF · Q8 / F16", color = GalleryPalette.Teal, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Text("Separate distilled 8-step models", color = GalleryPalette.Muted, fontSize = 12.sp)
                                        }
                                        Text(if (turboExpanded) "Hide" else "Show", color = GalleryPalette.Ink, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        } else {
                            item(key = "family:${family.name}:$sectionIndex") {
                                Text(title, color = GalleryPalette.Teal, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (!isTurbo || turboExpanded) {
                            items(sectionModes, key = { mode -> "model:${family.name}:${mode.name}" }) { mode ->
                                WorkflowChoiceRow(
                                    family,
                                    mode,
                                    family == selectedFamily && mode == selectedMode
                                ) { onSelect(family, mode) }
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun WorkflowChoiceRow(
    family: ModelFamily,
    mode: WorkflowMode,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (selected) GalleryPalette.SelectedSurface else GalleryPalette.White,
        modifier = modifier.fillMaxWidth().heightIn(min = 68.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(38.dp).clip(CircleShape).background(if (selected) GalleryPalette.Teal else GalleryPalette.SurfaceAlt), contentAlignment = Alignment.Center) {
                Text(family.label.first().toString(), color = if (selected) GalleryPalette.White else GalleryPalette.Ink, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f)) {
                Text(family.workflowLabel(mode), fontWeight = FontWeight.Medium, color = GalleryPalette.Ink, maxLines = 2)
                Text(family.workflowDescription(mode), color = GalleryPalette.Muted, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            if (selected) Text("Selected", color = GalleryPalette.Teal, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CharacterSheetControls(
    mode: CharacterSheetMode,
    preset: CharacterSheetPosePreset,
    panels: List<String>,
    renderStrategy: CharacterSheetRenderStrategy,
    panelSize: CharacterSheetPanelSize,
    onMode: (CharacterSheetMode) -> Unit,
    onRenderStrategy: (CharacterSheetRenderStrategy) -> Unit,
    onPanelSize: (CharacterSheetPanelSize) -> Unit,
    onPreset: (CharacterSheetPosePreset) -> Unit,
    onPanel: (Int, String) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = GalleryPalette.White), shape = RoundedCornerShape(8.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Character Sheet", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("Identity + physique + outfit preserved across all four panels", color = GalleryPalette.Muted, fontSize = 13.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CharacterSheetMode.entries.forEach { option ->
                    val active = option == mode
                    Button(
                        onClick = { onMode(option) },
                        modifier = Modifier.weight(1f),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = if (active) GalleryPalette.Coral else GalleryPalette.SurfaceAlt
                        )
                    ) { Text(option.label) }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CharacterSheetRenderStrategy.entries.forEach { option ->
                    val active = option == renderStrategy
                    Button(
                        onClick = { onRenderStrategy(option) },
                        modifier = Modifier.weight(1f),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = if (active) GalleryPalette.Coral else GalleryPalette.SurfaceAlt
                        )
                    ) { Text(option.label) }
                }
            }
            if (renderStrategy == CharacterSheetRenderStrategy.Quality) {
                Text(
                    "Four separate images for stronger identity consistency",
                    color = GalleryPalette.Ink,
                    fontSize = 13.sp
                )
                var sizeExpanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = sizeExpanded, onExpandedChange = { sizeExpanded = !sizeExpanded }) {
                    OutlinedTextField(
                        value = panelSize.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Image size per panel") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(sizeExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = sizeExpanded, onDismissRequest = { sizeExpanded = false }) {
                        CharacterSheetPanelSize.entries.forEach { option ->
                            DropdownMenuItem(text = { Text(option.label) }, onClick = {
                                sizeExpanded = false
                                onPanelSize(option)
                            })
                        }
                    }
                }
            }
            if (mode == CharacterSheetMode.Angles) {
                Text("Panels: front, three-quarter, side profile, and back", color = GalleryPalette.Ink, fontSize = 13.sp)
            } else {
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = preset.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pose set") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        CharacterSheetPosePreset.entries.forEach { option ->
                            DropdownMenuItem(text = { Text(option.label) }, onClick = {
                                expanded = false
                                onPreset(option)
                            })
                        }
                    }
                }
                panels.forEachIndexed { index, value ->
                    OutlinedTextField(
                        value = value,
                        onValueChange = { onPanel(index, it) },
                        label = { Text("Panel ${index + 1}") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 1,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

@Composable
private fun PhysiqueTransferScopeControl(
    scope: PhysiqueTransferScope,
    promptOverride: String,
    useQwen21Tags: Boolean,
    onScope: (PhysiqueTransferScope) -> Unit,
    onPromptOverride: (String) -> Unit
) {
    var editingPrompt by remember { mutableStateOf(false) }
    var promptDraft by remember(scope, promptOverride) {
        mutableStateOf(promptOverride.ifBlank { buildQwenPhysiqueTransferPrompt("", scope, useQwen21Tags = useQwen21Tags) })
    }
    Card(colors = CardDefaults.cardColors(containerColor = GalleryPalette.White), shape = RoundedCornerShape(8.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Physique transfer", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(
                "Picture 1 stays the canvas. Picture 2 supplies body build only, even when it is a different person.",
                color = GalleryPalette.Muted,
                fontSize = 13.sp
            )
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text("Transfer prompt", fontWeight = FontWeight.Bold)
                    Text(
                        if (promptOverride.isBlank()) "Guided prompt active" else "Custom prompt saved",
                        color = GalleryPalette.Muted,
                        fontSize = 13.sp
                    )
                }
                OutlinedButton(onClick = {
                    promptDraft = promptOverride.ifBlank { buildQwenPhysiqueTransferPrompt("", scope, useQwen21Tags = useQwen21Tags) }
                    editingPrompt = !editingPrompt
                }) { Text(if (editingPrompt) "Close" else "Edit") }
            }
            AnimatedVisibility(visible = editingPrompt) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = promptDraft,
                        onValueChange = { promptDraft = it },
                        label = { Text("Physique transfer prompt") },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 300.dp),
                        minLines = 7,
                        maxLines = 12
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                onPromptOverride(promptDraft.trim())
                                editingPrompt = false
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Save prompt") }
                        OutlinedButton(
                            onClick = {
                                onPromptOverride("")
                                promptDraft = buildQwenPhysiqueTransferPrompt("", scope, useQwen21Tags = useQwen21Tags)
                                editingPrompt = false
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Restore guided") }
                    }
                }
            }
            Text("Area", fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PhysiqueTransferScope.entries.forEach { option ->
                    val active = option == scope
                    Button(
                        onClick = { onScope(option) },
                        modifier = Modifier.weight(1f),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = if (active) GalleryPalette.Coral else GalleryPalette.SurfaceAlt
                        )
                    ) { Text(option.label, fontSize = 13.sp) }
                }
            }
        }
    }
}

@Composable
private fun ImagePickerTile(
    title: String,
    subtitle: String,
    preview: Bitmap?,
    overlayMaskStrokes: List<MaskStroke> = emptyList(),
    loading: Boolean,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = GalleryPalette.White),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(if (compact) 204.dp else 248.dp)
            .clickable(enabled = !loading, onClick = onClick)
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (loading) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(34.dp), strokeWidth = 3.dp)
                    Text("Importing image...", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Cloud-backed photos may take a moment", color = GalleryPalette.Muted)
                }
            } else if (preview != null) {
                Image(
                    bitmap = preview.asImageBitmap(),
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                MaskStrokeOverlay(preview, overlayMaskStrokes, Modifier.fillMaxSize())
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .background(GalleryPalette.White.copy(alpha = 0.94f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(title, fontWeight = FontWeight.Bold, maxLines = 2)
                    Text("Tap to change", color = GalleryPalette.Muted, fontSize = 12.sp)
                }
            } else {
                Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(title, fontSize = if (compact) 15.sp else 21.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(subtitle, color = GalleryPalette.Muted, fontSize = 12.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    Text("Tap to select", color = GalleryPalette.Coral, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun QueueScreen(
    comfyAddress: String,
    connected: Boolean,
    connectionMessage: String,
    checking: Boolean,
    generating: Boolean,
    progressText: String,
    progressValue: Float?,
    queueSize: Int,
    queueItems: List<QueuedGeneration>,
    qwenVideoPoster: Bitmap?, qwenVideoStage: String, qwenVideoStatus: String,
    qwenVideoProgress: Float, qwenVideoPrompt: String,
    onQwenVideoOpen: () -> Unit, onQwenVideoPause: () -> Unit,
    onQwenVideoResume: () -> Unit, onQwenVideoCancel: () -> Unit,
    onGenerate: () -> Unit,
    onRunQueue: () -> Unit,
    onRemoveQueued: (Long) -> Unit,
    onAbort: () -> Unit,
    onHistory: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onGenerate, modifier = Modifier.heightIn(min = 48.dp)) { Text("Back") }
                Column(Modifier.weight(1f)) {
                    Text("Queue", fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
                    Text(if (qwenVideoStage in listOf("preview", "render", "pausing", "reconnecting", "encoding"))
                        "1 video active · ${queueItems.size} waiting" else "${queueItems.size} waiting",
                        color = GalleryPalette.Muted, fontSize = 13.sp)
                }
            }

        ConnectionCard(
            comfyAddress = comfyAddress,
            connected = connected,
            connectionMessage = connectionMessage,
            checking = checking
        )

        if (qwenVideoStage in listOf("preview", "ready", "render", "pausing", "paused", "encoding", "reconnecting", "failed")) {
            Card(colors = CardDefaults.cardColors(containerColor = GalleryPalette.White),
                shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        qwenVideoPoster?.let { Image(it.asImageBitmap(), "Video source", contentScale = ContentScale.Crop,
                            modifier = Modifier.size(70.dp).clip(RoundedCornerShape(6.dp))) }
                        Column(Modifier.weight(1f)) {
                            Text("Qwen 2.1 Video Edit", fontWeight = FontWeight.SemiBold)
                            Text(qwenVideoPrompt.ifBlank { "Replace Person" }, maxLines = 2,
                                color = GalleryPalette.Muted, fontSize = 13.sp)
                        }
                    }
                    Text(qwenVideoStatus, color = GalleryPalette.Muted)
                    LinearProgressIndicator(progress = { qwenVideoProgress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onQwenVideoOpen, modifier = Modifier.weight(1f)) { Text("Open") }
                        if (qwenVideoStage == "render") TextButton(onClick = onQwenVideoPause) { Text("Pause") }
                        if (qwenVideoStage in listOf("paused", "encoding", "reconnecting", "failed"))
                            TextButton(onClick = onQwenVideoResume) { Text("Resume") }
                        TextButton(onClick = onQwenVideoCancel) { Text("Cancel") }
                    }
                }
            }
        }

        QueueStatusCard(
            generating = generating,
            queueSize = queueSize,
            progressText = progressText,
            progressValue = progressValue,
            onAbort = onAbort,
            onRunQueue = onRunQueue
        )

        WaitingQueueList(
            queueItems = queueItems,
            onRemoveQueued = onRemoveQueued
        )

        Card(colors = CardDefaults.cardColors(containerColor = GalleryPalette.White), shape = RoundedCornerShape(8.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Logs", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Connecting to ${ComfyApi.displayAddress(comfyAddress)}", color = GalleryPalette.Muted)
                Text(if (connected) "Connected" else "Waiting for connection", color = if (connected) GalleryPalette.Teal else GalleryPalette.Warning)
                if (progressText.isNotBlank()) Text(progressText, color = GalleryPalette.Muted)
            }
        }

        }
        BottomNav(
            selected = Screen.Queue,
            onGenerate = onGenerate,
            onQueue = {},
            onHistory = onHistory,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun QueueStatusCard(
    generating: Boolean,
    queueSize: Int,
    progressText: String,
    progressValue: Float?,
    onAbort: () -> Unit,
    onRunQueue: () -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = GalleryPalette.White), shape = RoundedCornerShape(8.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(if (generating) "Current generation" else "Queue", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(
                        if (queueSize > 0) "$queueSize waiting" else "No waiting prompts",
                        color = GalleryPalette.Muted
                    )
                }
                Text(if (generating) "Active" else "$queueSize", color = GalleryPalette.Teal, fontWeight = FontWeight.Bold)
            }
            if (generating) {
                Text(progressText.ifBlank { "Executing..." }, color = GalleryPalette.Ink)
                if (progressValue != null) {
                    LinearProgressIndicator(progress = { progressValue.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                } else {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                OutlinedButton(onClick = onAbort, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Abort Current Job") }
            } else if (queueSize > 0) {
                Button(onClick = onRunQueue, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text("Run Waiting Queue", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun WaitingQueueList(
    queueItems: List<QueuedGeneration>,
    onRemoveQueued: (Long) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = GalleryPalette.White), shape = RoundedCornerShape(8.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Waiting", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(
                        if (queueItems.isEmpty()) "Nothing waiting. Add another image from Generate." else "Tap Remove if you added one by mistake.",
                        color = GalleryPalette.Muted,
                        fontSize = 13.sp
                    )
                }
                Text("${queueItems.size}", color = GalleryPalette.Teal, fontWeight = FontWeight.Bold)
            }

            if (queueItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(88.dp)
                        .background(GalleryPalette.Canvas, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No queued prompts", color = GalleryPalette.Muted)
                }
            } else {
                queueItems.forEachIndexed { index, item ->
                    QueuedItemCard(
                        index = index + 1,
                        item = item,
                        onRemove = { onRemoveQueued(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QueuedItemCard(index: Int, item: QueuedGeneration, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(GalleryPalette.Canvas, RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            QueueThumbnail(item.thumbnail, "Queued image $index", index.toString(), if (item.secondaryThumbnail == null) 72 else 54)
            item.secondaryThumbnail?.let {
                QueueThumbnail(it, "Queued reference $index", "2", 54)
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Prompt $index", fontWeight = FontWeight.Bold)
            Text(
                item.promptPreview,
                color = GalleryPalette.Ink,
                fontSize = 13.sp,
                maxLines = 2
            )
            Text(item.detail, color = GalleryPalette.Muted, fontSize = 12.sp)
        }
        OutlinedButton(onClick = onRemove, modifier = Modifier.height(44.dp)) {
            Text("Remove")
        }
    }
}

@Composable
private fun QueueThumbnail(bitmap: Bitmap?, description: String, fallback: String, size: Int) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(GalleryPalette.SurfaceAlt),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = description,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(fallback, color = GalleryPalette.Muted, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HistoryScreen(
    historyItems: List<GenerateResult>,
    onGenerate: () -> Unit,
    onQueue: () -> Unit,
    onOpenResult: (GenerateResult) -> Unit,
    onRemoveResult: (GenerateResult) -> Unit
) {
    var pendingDelete by remember { mutableStateOf<GenerateResult?>(null) }
    var detailsResult by remember { mutableStateOf<GenerateResult?>(null) }
    detailsResult?.let { GenerationDetailsDialog(it) { detailsResult = null } }
    pendingDelete?.let { selected ->
        AlertDialog(onDismissRequest = { pendingDelete = null }, title = { Text("Remove this result?") },
            text = { Text("This removes the saved result from this phone.") },
            confirmButton = { TextButton(onClick = { onRemoveResult(selected); pendingDelete = null }) { Text("Remove") } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } })
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onGenerate, modifier = Modifier.heightIn(min = 48.dp)) { Text("Back") }
                Column(modifier = Modifier.weight(1f)) {
                    Text("History", fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
                    Text("${historyItems.size} saved generation(s)", color = GalleryPalette.Muted, fontSize = 13.sp)
                }
            }
            }

            if (historyItems.isEmpty()) {
                item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = GalleryPalette.White),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("No generations yet", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Completed images will appear here as separate history items.",
                            color = GalleryPalette.Muted
                        )
                        Button(
                            onClick = onGenerate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            Text("Start Generating", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                }
            } else {
                items(historyItems, key = { it.historyResultPath ?: "${it.id}_${it.title}" }) { item ->
                    var thumbnail by remember(item.historyResultPath) { mutableStateOf<Bitmap?>(null) }
                    LaunchedEffect(item.historyResultPath) {
                        val path = item.historyResultPath
                        if (!path.isNullOrBlank()) thumbnail = withContext(Dispatchers.IO) {
                            val file = File(path)
                            if (item.mediaType == GenerationMediaType.Video) decodeVideoPoster(file)
                            else decodePreview(file, maxSize = 320)
                        }
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = GalleryPalette.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenResult(item) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.width(100.dp).height(132.dp).clip(RoundedCornerShape(8.dp))
                                .background(GalleryPalette.SurfaceAlt), contentAlignment = Alignment.Center) {
                                thumbnail?.let { Image(it.asImageBitmap(), item.title, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize()) }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(item.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(item.createdLabel, color = GalleryPalette.Muted, fontSize = 12.sp, maxLines = 1)
                                item.modelFamily?.let { Text(it.label, color = GalleryPalette.Coral, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                if (item.packId == null) generationTimingLabel(item)?.let {
                                    Text(it, color = GalleryPalette.Muted, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(onClick = { detailsResult = item }, modifier = Modifier.heightIn(min = 48.dp)) {
                                        Text("i", color = GalleryPalette.Teal, fontWeight = FontWeight.Bold)
                                    }
                                    TextButton(onClick = { onOpenResult(item) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                        Text("Open", color = GalleryPalette.Teal, fontWeight = FontWeight.Bold)
                                    }
                                    TextButton(onClick = { pendingDelete = item }, modifier = Modifier.heightIn(min = 48.dp)) {
                                        Text("Remove", color = GalleryPalette.Coral)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        BottomNav(
            selected = Screen.History,
            onGenerate = onGenerate,
            onQueue = onQueue,
            onHistory = {},
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun ConnectionCard(
    comfyAddress: String,
    connected: Boolean,
    connectionMessage: String,
    checking: Boolean
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = if (connected) GalleryPalette.PositiveSurface else GalleryPalette.ErrorSurface),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(if (connected) GalleryPalette.Teal else GalleryPalette.Error, RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(if (connected) "Connected" else "Not connected", fontWeight = FontWeight.Bold, color = if (connected) GalleryPalette.Teal else GalleryPalette.Error)
                Text(
                    text = if (checking) "Checking ${ComfyApi.displayAddress(comfyAddress)}" else ComfyApi.displayAddress(comfyAddress),
                    color = GalleryPalette.Ink,
                    fontSize = 13.sp
                )
                if (!connected && !checking) {
                    Text(connectionMessage, color = GalleryPalette.Error, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun BottomNav(
    selected: Screen,
    onGenerate: () -> Unit,
    onQueue: () -> Unit,
    onHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(GalleryPalette.White, RoundedCornerShape(12.dp))
            .padding(4.dp)
            .height(56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavItem("Generate", selected == Screen.Main, onGenerate)
        NavItem("Queue", selected == Screen.Queue, onQueue)
        NavItem("History", selected == Screen.History || selected == Screen.Result, onHistory)
    }
}

@Composable
private fun RowScope.NavItem(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) GalleryPalette.SelectedSurface else Color.Transparent)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) GalleryPalette.Teal else GalleryPalette.Muted,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun LoraSlot(
    title: String,
    enabled: Boolean,
    selectedLora: String,
    loraChoices: List<String>,
    strength: Float,
    onEnabled: (Boolean) -> Unit,
    onSelectedLora: (String) -> Unit,
    onStrength: (Float) -> Unit
) {
    val available = loraChoices.isNotEmpty()
    Card(colors = CardDefaults.cardColors(containerColor = GalleryPalette.SurfaceAlt), shape = RoundedCornerShape(8.dp)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontWeight = FontWeight.Bold)
                    Text(if (!available) "No compatible LoRAs installed" else if (enabled) "Enabled" else "Bypassed", color = GalleryPalette.Muted, fontSize = 13.sp)
                }
                Switch(checked = enabled && available, onCheckedChange = { if (available) onEnabled(it) }, enabled = available)
            }
            LoraDropdown(
                selectedLora = selectedLora,
                loraChoices = loraChoices,
                enabled = enabled && available,
                onSelectedLora = onSelectedLora
            )
            Text("$title strength ${"%.2f".format(strength)}")
            Slider(value = strength.coerceIn(0f, 1f), onValueChange = { onStrength(it.coerceIn(0f, 1f)) }, valueRange = 0f..1f, enabled = enabled && available)
        }
    }
}

internal fun filterLoraChoices(choices: List<String>, query: String): List<String> {
    val normalizedQuery = query.trim()
    return if (normalizedQuery.isEmpty()) choices
    else choices.filter { it.contains(normalizedQuery, ignoreCase = true) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoraDropdown(
    selectedLora: String,
    loraChoices: List<String>,
    enabled: Boolean,
    onSelectedLora: (String) -> Unit
) {
    var pickerOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val filteredChoices = remember(loraChoices, query) { filterLoraChoices(loraChoices, query) }

    OutlinedButton(
        onClick = { if (enabled) { query = ""; pickerOpen = true } },
        enabled = enabled,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(selectedLora.ifBlank { "Choose LoRA" }, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }

    if (pickerOpen) {
        AlertDialog(
            onDismissRequest = { pickerOpen = false },
            title = { Text("Choose LoRA") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text("Search installed LoRAs") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("${filteredChoices.size} of ${loraChoices.size} LoRAs", color = GalleryPalette.Muted, fontSize = 12.sp)
                    LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                        items(filteredChoices, key = { it }) { lora ->
                            DropdownMenuItem(
                                text = { Text(lora, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                                onClick = {
                                    onSelectedLora(lora)
                                    pickerOpen = false
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickerOpen = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun NumberStepper(label: String, value: String, onValue: (String) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = value, onValueChange = onValue, label = { Text(label) }, modifier = Modifier.weight(1f))
        OutlinedButton(onClick = { onValue(((value.toIntOrNull() ?: 6) - 1).coerceAtLeast(1).toString()) }) { Text("-") }
        OutlinedButton(onClick = { onValue(((value.toIntOrNull() ?: 6) + 1).coerceAtMost(40).toString()) }) { Text("+") }
    }
}

@Composable
private fun SettingsScreen(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    comfyAddress: String,
    controllerAddress: String,
    onControllerAddress: (String) -> Unit,
    controllerToken: String,
    onControllerToken: (String) -> Unit,
    controllerStatus: String,
    controllerComfyState: String,
    controllerBusy: Boolean,
    onControllerAction: (String) -> Unit,
    onUseTailscale: () -> Unit,
    customFilterEnabled: Boolean,
    customFilterPhrases: String,
    discovering: Boolean,
    onComfyAddress: (String) -> Unit,
    onCustomFilterEnabled: (Boolean) -> Unit,
    onCustomFilterPhrases: (String) -> Unit,
    onDiscover: () -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 10.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) { Text("Back") }
            Text("Settings", fontSize = 23.sp, fontWeight = FontWeight.SemiBold, fontFamily = GalleryDisplayFont)
        }
        Card(colors = CardDefaults.cardColors(containerColor = GalleryPalette.White), shape = RoundedCornerShape(8.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Appearance", fontWeight = FontWeight.Bold, color = GalleryPalette.Ink)
                Text("Choose the app theme", color = GalleryPalette.Muted, fontSize = 13.sp)
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(GalleryPalette.SurfaceAlt).padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(false, true).forEach { useDark ->
                        val selected = darkTheme == useDark
                        Surface(
                            onClick = { onDarkThemeChange(useDark) },
                            color = if (selected) GalleryPalette.Coral else Color.Transparent,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    if (useDark) "Dark" else "Light",
                                    color = if (selected) GalleryPalette.OnPrimary else GalleryPalette.Ink,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
        OutlinedTextField(
            value = comfyAddress,
            onValueChange = onComfyAddress,
            label = { Text("ComfyUI address") },
            placeholder = { Text("Wi-Fi IP:8188 or https://laptop.tailnet.ts.net:10000") },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            "Remote uses Tailscale HTTPS on port 10000. Keep Tailscale connected on both devices. Local Wi-Fi continues to use port 8188, including offline hotspots.",
            color = GalleryPalette.Muted,
            fontSize = 13.sp
        )
        OutlinedButton(onClick = onUseTailscale, modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)) {
            Text("Use laptop over Tailscale")
        }
        Card(colors = CardDefaults.cardColors(containerColor = GalleryPalette.White), shape = RoundedCornerShape(8.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Remote ComfyUI control", fontWeight = FontWeight.Bold, color = GalleryPalette.Ink)
                Text(
                    "First time on a laptop: run scripts/link_comfyui.bat and select the ComfyUI folder containing main.py. Then run scripts/start_comfyui_control.vbs. Copy the controller link from comfyapp-controller-url.txt and token from comfyui-control-token.txt in the app folder. Enter them here and tap Link & check; the app verifies and remembers ComfyUI automatically. Start can launch that linked runtime when stopped. Android cannot directly open a Windows .exe.",
                    color = GalleryPalette.Muted,
                    fontSize = 13.sp
                )
                OutlinedTextField(
                    value = controllerAddress,
                    onValueChange = onControllerAddress,
                    label = { Text("Laptop controller link") },
                    placeholder = { Text("http://laptop.tailnet.ts.net:8768") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = controllerToken,
                    onValueChange = onControllerToken,
                    label = { Text("Pairing token from laptop") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(controllerStatus, color = if (controllerComfyState == "running") GalleryPalette.Teal else GalleryPalette.Muted)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onControllerAction("status") },
                        enabled = !controllerBusy,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text(if (controllerBusy) "Linking..." else "Link & check") }
                    Button(
                        onClick = { onControllerAction("start") },
                        enabled = !controllerBusy && controllerComfyState != "running",
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("Start") }
                    OutlinedButton(
                        onClick = { onControllerAction("stop") },
                        enabled = !controllerBusy && controllerComfyState in setOf("running", "starting"),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("Stop") }
                }
                if (controllerBusy) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                Text("The token is encrypted in app storage and saved automatically after the laptop controller responds.", color = GalleryPalette.Muted, fontSize = 12.sp)
            }
        }
        Button(
            onClick = onDiscover,
            enabled = !discovering,
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) {
            if (discovering) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
            }
            Text(if (discovering) "Searching Wi-Fi..." else "Find ComfyUI on Wi-Fi")
        }
        Text("Use the Tailscale button for remote access. For local Wi-Fi, use the laptop's Wi-Fi IP.", color = GalleryPalette.Muted)
        Card(colors = CardDefaults.cardColors(containerColor = GalleryPalette.White), shape = RoundedCornerShape(8.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("My Filter", fontWeight = FontWeight.Bold)
                        Text("Optional phrases you choose to block", color = GalleryPalette.Muted, fontSize = 13.sp)
                    }
                    Switch(checked = customFilterEnabled, onCheckedChange = onCustomFilterEnabled)
                }
                OutlinedTextField(
                    value = customFilterPhrases,
                    onValueChange = onCustomFilterPhrases,
                    label = { Text("Blocked phrases, one per line") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 130.dp),
                    minLines = 4
                )
            }
        }
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text("Save", fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun GenerationDetailsDialog(result: GenerateResult, onDismiss: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(result.title, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                result.workflowLabel?.let { Text("Workflow: $it", fontWeight = FontWeight.SemiBold) }
                result.modelFamily?.let { Text("Model family: ${it.label}") }
                result.modelDetails?.let { Text(it, color = GalleryPalette.Muted) }
                generationTimingLabel(result)?.let { Text("Time: $it", color = GalleryPalette.Muted) }
                result.engine?.let { Text("Video engine: ${it.label}") }
                Text("Prompt / direction", fontWeight = FontWeight.SemiBold)
                val prompt = result.promptText?.takeIf { it.isNotBlank() }
                if (prompt == null) {
                    Text("Prompt details are not available for this older saved result.", color = GalleryPalette.Muted)
                } else {
                    SelectionContainer {
                        Text(prompt, color = GalleryPalette.Ink)
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = { result.promptText?.let { clipboard.setText(AnnotatedString(it)) } },
                    enabled = !result.promptText.isNullOrBlank()
                ) { Text("Copy prompt") }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GenerationFavoritesSheet(
    favorites: List<GenerationFavorite>,
    onDismiss: () -> Unit,
    onApply: (GenerationFavorite) -> Unit,
    onDelete: (GenerationFavorite) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Saved combinations", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Apply a named model, prompt, and LoRA setup. Your image stays in the editor draft.",
                color = GalleryPalette.Muted, fontSize = 13.sp)
            if (favorites.isEmpty()) {
                Text("No saved combinations yet. Save one from a result.", color = GalleryPalette.Muted,
                    modifier = Modifier.padding(vertical = 18.dp))
            } else {
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 520.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(favorites, key = { it.id }) { favorite ->
                        val request = remember(favorite.snapshot) {
                            runCatching { decodeQueuedRequest(JSONObject(favorite.snapshot)) }.getOrNull()
                        }
                        Card(shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = GalleryPalette.SurfaceAlt)) {
                            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(favorite.name, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                Text(
                                    request?.let { "${it.modelFamily.label} · ${it.modelFamily.workflowLabel(it.workflowMode)}" }
                                        ?: "Saved generation setup",
                                    color = GalleryPalette.Muted, fontSize = 12.sp
                                )
                                val activeLoras = request?.let {
                                    buildList {
                                        if (it.modelFamily.usesQwenOptionalLoras(it.workflowMode)) {
                                            if (it.qwenOptionalExtra1Enabled) add(it.qwenOptionalSelectedExtra1)
                                            if (it.qwenOptionalExtra2Enabled) add(it.qwenOptionalSelectedExtra2)
                                        } else {
                                            if (it.lora1Enabled) add(it.selectedLora1)
                                            if (it.lora2Enabled) add(it.selectedLora2)
                                        }
                                    }
                                }.orEmpty()
                                if (activeLoras.isNotEmpty()) Text("LoRA: ${activeLoras.joinToString()}", color = GalleryPalette.Muted, fontSize = 12.sp)
                                Text(favoritePromptSummary(favorite.snapshot), color = GalleryPalette.Muted, fontSize = 12.sp, maxLines = 2)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { onApply(favorite) }, modifier = Modifier.weight(1f).heightIn(min = 44.dp)) { Text("Use") }
                                    TextButton(onClick = { onDelete(favorite) }, modifier = Modifier.heightIn(min = 44.dp)) { Text("Delete") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun favoritePromptSummary(snapshot: String): String = runCatching {
    JSONObject(snapshot).optString("prompt").trim().ifBlank { "No prompt" }
}.getOrDefault("Saved prompt")

@Composable
private fun ResultScreen(
    result: GenerateResult?,
    message: String?,
    packItems: List<GenerateResult>,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onAgain: () -> Unit,
    onBack: () -> Unit,
    onGenerate: () -> Unit,
    onQueue: () -> Unit
) {
    val context = LocalContext.current
    val favoritesStore = remember {
        GenerationFavoritesStore(context.getSharedPreferences("comfyapp", Context.MODE_PRIVATE))
    }
    var comparePosition by remember { mutableFloatStateOf(0.5f) }
    var comparing by remember(result?.id) { mutableStateOf(false) }
    var showingDetails by remember(result?.id) { mutableStateOf(false) }
    var showFavoriteNameDialog by remember(result?.id) { mutableStateOf(false) }
    var favoriteName by remember(result?.id) { mutableStateOf(result?.workflowLabel.orEmpty()) }
    var favoriteStatus by remember(result?.id) { mutableStateOf<String?>(null) }
    if (showingDetails) result?.let { GenerationDetailsDialog(it) { showingDetails = false } }
    if (showFavoriteNameDialog) AlertDialog(
        onDismissRequest = { showFavoriteNameDialog = false },
        title = { Text("Save combination") },
        text = {
            OutlinedTextField(
                value = favoriteName,
                onValueChange = { favoriteName = it.take(48) },
                label = { Text("Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val snapshot = result?.generationSnapshot
                favoriteStatus = if (snapshot != null && favoritesStore.save(favoriteName, snapshot)) {
                    showFavoriteNameDialog = false
                    "Saved as ${favoriteName.trim()}"
                } else "Could not save this combination."
            }, enabled = favoriteName.isNotBlank() && !result?.generationSnapshot.isNullOrBlank()) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = { showFavoriteNameDialog = false }) { Text("Cancel") } }
    )
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
                .padding(top = 8.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            message?.let { Text(it, color = GalleryPalette.Error, fontSize = 14.sp) }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) { Text("Back") }
            Text("Result", fontSize = 23.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            TextButton(onClick = { showingDetails = true }, enabled = result != null, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("i", color = GalleryPalette.Teal, fontWeight = FontWeight.Bold)
            }
            Text("Completed", color = GalleryPalette.Teal, fontWeight = FontWeight.Bold)
        }
        if (packItems.isNotEmpty()) {
            Text(result?.packName ?: "Human Creator Pack", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("${packItems.size} separate reference images", color = GalleryPalette.Muted, fontSize = 13.sp)
            result?.let { generationTimingLabel(it) }?.let { Text(it, color = GalleryPalette.Muted, fontSize = 13.sp) }
            packItems.chunked(2).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    rowItems.forEach { item ->
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Image(
                                bitmap = item.bitmap.asImageBitmap(),
                                contentDescription = item.title,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(185.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(GalleryPalette.SurfaceAlt)
                            )
                            Text(item.panelName ?: item.title, fontSize = 12.sp, color = GalleryPalette.Muted, maxLines = 2)
                        }
                    }
                    if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            Text("Save Pack exports every view to Pictures/ComfyApp/${result?.packName?.toDeviceFolderName() ?: "Human Creator"}", color = GalleryPalette.Muted, fontSize = 13.sp)
        } else if (result?.mediaType == GenerationMediaType.Video) {
            Media3ResultPlayer(result)
            Text("${result.engine?.label ?: "Video"} · ${"%.1f".format(result.durationMs / 1000f)} s", color = GalleryPalette.Muted, fontSize = 13.sp)
            generationTimingLabel(result)?.let { Text(it, color = GalleryPalette.Muted, fontSize = 13.sp) }
        } else if (result != null) {
            generationTimingLabel(result)?.let { Text(it, color = GalleryPalette.Muted, fontSize = 13.sp) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxWidth()
                    .heightIn(min = 280.dp, max = 500.dp)
                    .aspectRatio((result.bitmap.width.toFloat() / result.bitmap.height.coerceAtLeast(1)).coerceIn(0.72f, 1.45f))
                    .clip(RoundedCornerShape(8.dp))
                    .background(GalleryPalette.SurfaceAlt)
            ) {
                if (comparing) {
                    BeforeAfterCanvas(
                        result = result,
                        comparePosition = comparePosition,
                        modifier = Modifier.fillMaxSize().pointerInput(result.id) {
                            detectDragGestures(
                                onDragStart = { point ->
                                    if (size.width > 0) comparePosition = (point.x / size.width).coerceIn(0f, 1f)
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    if (size.width > 0) comparePosition = (change.position.x / size.width).coerceIn(0f, 1f)
                                }
                            )
                        }
                    )
                } else Image(result.bitmap.asImageBitmap(), result.title,
                    contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                if (comparing) Text(
                    "Before",
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .background(GalleryPalette.White.copy(alpha = 0.94f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    fontWeight = FontWeight.Bold
                )
                if (comparing) Text(
                    "After",
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .background(GalleryPalette.White.copy(alpha = 0.94f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    fontWeight = FontWeight.Bold
                )
            }
            if (comparing) {
                Text("Drag the image handle or move this control to compare", color = GalleryPalette.Muted, fontSize = 12.sp)
                Slider(value = comparePosition, onValueChange = { comparePosition = it.coerceIn(0f, 1f) }, valueRange = 0f..1f)
            }
        }
        }
            Column(Modifier.fillMaxWidth().background(GalleryPalette.Canvas).padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (result?.mediaType == GenerationMediaType.Image && packItems.isEmpty()) {
                OutlinedButton(onClick = { comparing = !comparing }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text(if (comparing) "Show result" else "Compare original")
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onSave, enabled = result != null, modifier = Modifier.weight(1f).height(50.dp)) {
                    Text(if (packItems.isNotEmpty()) "Save Pack" else "Save", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(onClick = onShare, enabled = result != null, modifier = Modifier.weight(1f).height(50.dp)) {
                    Text("Share", fontSize = 16.sp)
                }
            }
            if (result?.generationSnapshot != null) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        onAgain()
                    }, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("Recreate · change images", fontSize = 14.sp)
                    }
                    OutlinedButton(onClick = { showFavoriteNameDialog = true }, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("Save combo", fontSize = 15.sp)
                    }
                }
            }
            favoriteStatus?.let { Text(it, color = GalleryPalette.Muted, fontSize = 12.sp) }
            if (result?.generationSnapshot == null) {
                OutlinedButton(onClick = onAgain, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text("Back to editor", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
            }
            BottomNav(selected = Screen.Result, onGenerate = onGenerate, onQueue = onQueue, onHistory = {}, modifier = Modifier)
        }
    }
}

@Composable
@androidx.annotation.OptIn(UnstableApi::class)
private fun Media3ResultPlayer(result: GenerateResult) {
    val context = LocalContext.current
    val player = remember(result.id) { ExoPlayer.Builder(context).build().apply { repeatMode = Player.REPEAT_MODE_ONE } }
    var showingOriginal by remember(result.id) { mutableStateOf(false) }
    var playing by remember(result.id) { mutableStateOf(true) }
    var muted by remember(result.id) { mutableStateOf(false) }
    var position by remember(result.id) { mutableFloatStateOf(0f) }
    val duration = result.durationMs.coerceAtLeast(1L)
    LaunchedEffect(result.id, showingOriginal) {
        val path = if (showingOriginal) result.originalVideoPath else result.videoPath
        if (path != null && File(path).isFile) {
            val previous = position.toLong().coerceIn(0L, duration)
            val item = MediaItem.Builder().setUri(Uri.fromFile(File(path))).apply {
                if (showingOriginal) setClippingConfiguration(MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(result.videoTrimStartMs)
                    .setEndPositionMs(result.videoTrimStartMs + duration).build())
            }.build()
            player.setMediaItem(item)
            player.prepare()
            player.seekTo(previous)
            player.playWhenReady = playing
        }
    }
    LaunchedEffect(player) {
        while (true) {
            position = player.currentPosition.coerceAtLeast(0L).toFloat().coerceAtMost(duration.toFloat())
            delay(100)
        }
    }
    DisposableEffect(player) { onDispose { player.release() } }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AndroidView(factory = { PlayerView(it).apply {
            useController = false
            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
            this.player = player
        } }, update = { it.player = player }, modifier = Modifier.fillMaxWidth().height(430.dp)
            .clip(RoundedCornerShape(8.dp)).background(Color.Black))
        Slider(position / duration.toFloat(), onValueChange = {
            position = it * duration
            player.seekTo(position.toLong())
        })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { playing = !playing; player.playWhenReady = playing }, modifier = Modifier.weight(1f)) {
                Text(if (playing) "Pause" else "Play")
            }
            OutlinedButton(onClick = { muted = !muted; player.volume = if (muted) 0f else 1f }, modifier = Modifier.weight(1f)) {
                Text(if (muted) "Unmute" else "Mute")
            }
            if (result.originalVideoPath != null) OutlinedButton(onClick = { showingOriginal = !showingOriginal }, modifier = Modifier.weight(1f)) {
                Text(if (showingOriginal) "Edited" else "Original")
            }
        }
    }
}

@Composable
private fun BeforeAfterCanvas(
    result: GenerateResult,
    comparePosition: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return@Canvas

        fun fit(bitmap: Bitmap): RectF {
            val scale = minOf(width / bitmap.width.toFloat(), height / bitmap.height.toFloat())
            val drawWidth = bitmap.width * scale
            val drawHeight = bitmap.height * scale
            val left = (width - drawWidth) / 2f
            val top = (height - drawHeight) / 2f
            return RectF(left, top, left + drawWidth, top + drawHeight)
        }
        val editedDst = fit(result.bitmap)
        val originalDst = editedDst
        val split = (comparePosition.coerceIn(0f, 1f) * width).coerceIn(0f, width)

        drawRect(GalleryPalette.SurfaceAlt)
        drawContext.canvas.nativeCanvas.drawBitmap(result.bitmap, null, editedDst, null)
        clipRect(left = 0f, top = 0f, right = split, bottom = height) {
            drawContext.canvas.nativeCanvas.drawBitmap(result.originalBitmap,
                centerCropSource(result.originalBitmap, result.bitmap.width.toFloat() / result.bitmap.height), originalDst, null)
        }
        drawRect(
            color = GalleryPalette.Ink,
            topLeft = androidx.compose.ui.geometry.Offset(split - 1.5f, 0f),
            size = androidx.compose.ui.geometry.Size(3f, height)
        )
        val center = androidx.compose.ui.geometry.Offset(split, height / 2f)
        val radius = 22.dp.toPx()
        drawCircle(color = GalleryPalette.White, radius = radius, center = center)
        drawCircle(
            color = GalleryPalette.Ink,
            radius = radius,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
        )
        val arrow = 6.dp.toPx()
        val halfGap = 3.dp.toPx()
        listOf(-1f, 1f).forEach { direction ->
            val tipX = split + direction * halfGap
            val wingX = split + direction * (halfGap + arrow)
            drawLine(GalleryPalette.Ink, androidx.compose.ui.geometry.Offset(wingX, center.y - arrow), androidx.compose.ui.geometry.Offset(tipX, center.y), strokeWidth = 2.dp.toPx())
            drawLine(GalleryPalette.Ink, androidx.compose.ui.geometry.Offset(wingX, center.y + arrow), androidx.compose.ui.geometry.Offset(tipX, center.y), strokeWidth = 2.dp.toPx())
        }
    }
}

private fun centerCropSource(bitmap: Bitmap, targetAspect: Float): Rect {
    val sourceWidth = bitmap.width
    val sourceHeight = bitmap.height
    if (sourceWidth <= 0 || sourceHeight <= 0 || targetAspect <= 0f) {
        return Rect(0, 0, sourceWidth.coerceAtLeast(1), sourceHeight.coerceAtLeast(1))
    }

    val sourceAspect = sourceWidth.toFloat() / sourceHeight.toFloat()
    return if (sourceAspect > targetAspect) {
        val cropWidth = (sourceHeight * targetAspect).toInt().coerceIn(1, sourceWidth)
        val left = (sourceWidth - cropWidth) / 2
        Rect(left, 0, left + cropWidth, sourceHeight)
    } else {
        val cropHeight = (sourceWidth / targetAspect).toInt().coerceIn(1, sourceHeight)
        val top = (sourceHeight - cropHeight) / 2
        Rect(0, top, sourceWidth, top + cropHeight)
    }
}

internal fun characterSheetFinalModelNode(extraEnabled: Boolean): String = if (extraEnabled) "15" else "14"

internal fun characterSheetFinalModelNode(
    extraEnabled: Boolean,
    angleControlEnabled: Boolean
): String = when {
    extraEnabled -> "15"
    angleControlEnabled -> "16"
    else -> "14"
}

internal fun referenceTransferSecondImageNode(
    mode: WorkflowMode,
    useFullPoseReferencePhoto: Boolean
): String = if (mode == WorkflowMode.Qwen21StandardPoseTransfer && !useFullPoseReferencePhoto) "19" else "18"

private fun additionalDirectionClause(additionalDirection: String): String =
    additionalDirection.trim().takeIf { it.isNotBlank() }
        ?.let { "Additional direction: $it" }
        ?: "No additional direction."

internal fun buildCanvasEditPrompt(userPrompt: String): String =
    "${userPrompt.trim()} Keep the subject, pose, framing, background, lighting, clothing, and accessories unchanged except for the specific edits requested."

private fun qwenReference(index: Int, useQwen21Tags: Boolean): String =
    if (useQwen21Tags) "<image$index>" else "Picture $index"

internal fun configureQwen21MultiReferenceGraph(
    graph: JSONObject,
    promptNode: String,
    referenceImageNames: List<String>,
    referenceRoles: List<String>,
    prompt: String
): JSONObject {
    require(referenceImageNames.isNotEmpty()) { "Add at least one reference image." }
    require(referenceImageNames.size <= 9) { "Qwen Image 2.1 supports at most nine additional references in this workflow." }
    val promptInputs = graph.getJSONObject(promptNode).getJSONObject("inputs")
    referenceImageNames.forEachIndexed { index, name ->
        val loadId = (20 + index * 2).toString()
        val joinId = (21 + index * 2).toString()
        require(!graph.has(loadId) && !graph.has(joinId)) { "Multi-reference graph node IDs are already in use." }
        graph.put(loadId, JSONObject().put("class_type", "LoadImage").put("inputs", JSONObject().put("image", name)))
        graph.put(joinId, JSONObject().put("class_type", "JoinImageWithAlpha").put("inputs", JSONObject()
            .put("image", JSONArray().put(loadId).put(0)).put("alpha", JSONArray().put(loadId).put(1))))
        promptInputs.put("images.image_${index + 2}", JSONArray().put(joinId).put(0))
    }
    val roleLines = referenceImageNames.indices.joinToString("\n") { index ->
        val role = referenceRoles.getOrNull(index)?.trim()?.takeIf { it.isNotEmpty() } ?: "reference ${index + 1}"
        "${qwenReference(index + 2, true)}: $role."
    }
    promptInputs.put("prompt", "<image1> is the canvas.\n$roleLines\n$prompt")
    return graph
}

internal fun buildQwenPoseTransferPrompt(
    additionalDirection: String,
    useFullReferencePhoto: Boolean,
    useQwen21Tags: Boolean = false
): String {
    val canvas = qwenReference(1, useQwen21Tags)
    val reference = qwenReference(2, useQwen21Tags)
    val referenceRole = if (useFullReferencePhoto) {
        "$reference supplies only the target body pose and any necessary prop interaction. Do not copy that person's face, body, clothing, or scene."
    } else {
        "$reference is a pose keypoint map and supplies only the target body pose. The drawing is a guide; do not render its lines, stick figure, or background."
    }
    return "Replace the entire original body pose in $canvas with one clean rendering of the same person performing the pose shown by $reference. $canvas supplies the person's identity, outfit, and scene. $referenceRole " +
        "Show exactly one person and one coherent body. Remove the original pose completely; do not retain, duplicate, ghost, outline, blend, or overlay the old body. Match torso direction and the position and bend of each arm and leg, hands, and head. Keep anatomical left and right consistent; do not mirror the pose. " +
        "Preserve the person's identity, body proportions, exact outfit and accessories, plus the background and lighting from $canvas. Let the body and garment folds move naturally into the requested pose, keeping the person inside the frame. " +
        additionalDirectionClause(additionalDirection)
}

internal fun buildQwen21PrunaPoseReplacementPrompt(additionalDirection: String, skeletonEnabled: Boolean): String {
    val poseGuide = if (skeletonEnabled) {
        " Match the original actor's pose, limb positions, head direction, and expression, guided by <image3>."
    } else {
        " Match the original actor's pose, limb positions, head direction, and expression from <image1>."
    }
    val extra = additionalDirection.trim().takeIf(String::isNotBlank)
        ?.let { " Additional direction: $it" }.orEmpty()
    return "Replace the person in <image1> with the person from <image2>, including their appearance and clothing.$poseGuide " +
        "Preserve the scene, framing, camera, and lighting of <image1>. Produce one replacement person, not an overlay or an additional person.$extra"
}

internal fun buildQwen21CharacterReplacementPrompt(additionalDirection: String): String =
    "body_swap: Use <image1> as the scene canvas. Replace the entire visible person in <image1> with the person from <image2>. Transfer <image2>'s face, hair, body shape, proportions, clothing and accessories. Recreate the exact pose, limb and hand positions, head direction, gaze and expression from <image1>. Keep <image1>'s framing, camera perspective, lighting, background and every scene detail outside the replaced person unchanged. Show one replacement person in the original position; do not retain the original person's visible body, or add a second person, cutout, duplicate, ghost or overlay. " +
        additionalDirectionClause(additionalDirection)

internal fun configureQwen21PrunaPoseReplacementGraph(
    workflow: JSONObject,
    actionImageName: String,
    replacementImageName: String,
    skeletonEnabled: Boolean
) {
    workflow.getJSONObject("1").getJSONObject("inputs").put("image", actionImageName)
    workflow.getJSONObject("2").getJSONObject("inputs").put("image", replacementImageName)
    workflow.put("13", JSONObject().put("class_type", "JoinImageWithAlpha").put("inputs", JSONObject()
        .put("image", JSONArray().put("2").put(0)).put("alpha", JSONArray().put("2").put(1))))
    val conditioning = workflow.getJSONObject("8").getJSONObject("inputs")
    conditioning.put("images.image_2", JSONArray().put("13").put(0))
    if (skeletonEnabled) {
        workflow.put("3", JSONObject().put("class_type", "DWPreprocessor").put("inputs", JSONObject()
            .put("image", JSONArray().put("1").put(0))
            .put("detect_body", "enable").put("detect_hand", "enable").put("detect_face", "disable")
            .put("resolution", 768).put("bbox_detector", "yolox_l.onnx")
            .put("pose_estimator", "dw-ll_ucoco_384.onnx").put("scale_stick_for_xinsr_cn", "disable")))
        conditioning.put("images.image_3", JSONArray().put("3").put(0))
        conditioning.put("resolution", 0)
    } else {
        workflow.remove("3")
        conditioning.remove("images.image_3")
    }
}

internal fun configureQwen21CharacterReplacementGraph(
    workflow: JSONObject,
    sourceImageName: String,
    replacementImageName: String
) {
    workflow.getJSONObject("1").getJSONObject("inputs").put("image", sourceImageName)
    workflow.getJSONObject("2").getJSONObject("inputs").put("image", replacementImageName)
    workflow.put("13", JSONObject().put("class_type", "JoinImageWithAlpha").put("inputs", JSONObject()
        .put("image", JSONArray().put("2").put(0)).put("alpha", JSONArray().put("2").put(1))))
    workflow.put("14", JSONObject().put("class_type", "ImageScaleToTotalPixels").put("inputs", JSONObject()
        .put("image", JSONArray().put("4").put(0)).put("upscale_method", "lanczos")
        .put("megapixels", 1.0).put("resolution_steps", 1)))
    workflow.put("15", JSONObject().put("class_type", "ImageScaleToTotalPixels").put("inputs", JSONObject()
        .put("image", JSONArray().put("13").put(0)).put("upscale_method", "lanczos")
        .put("megapixels", 0.59).put("resolution_steps", 1)))
    workflow.getJSONObject("8").getJSONObject("inputs").put("images.image_1", JSONArray().put("14").put(0))
    workflow.getJSONObject("8").getJSONObject("inputs").put("images.image_2", JSONArray().put("15").put(0))
    workflow.getJSONObject("8").getJSONObject("inputs").put("resolution", 0)
    workflow.remove("3")
}

internal fun applyQwen21BodySwapLora(graph: JSONObject): JSONObject {
    val attention = graph.keys().asSequence().mapNotNull { id ->
        graph.optJSONObject(id)?.takeIf { it.optString("class_type") == "ModelAttentionBackend" }?.let { id to it }
    }.singleOrNull()?.second ?: error("Qwen 2.1 Character Replacement needs one attention backend node.")
    val modelInput = attention.getJSONObject("inputs").getJSONArray("model")
    val id = (graph.keys().asSequence().mapNotNull(String::toIntOrNull).maxOrNull()?.plus(1) ?: 46).toString()
    graph.put(id, JSONObject().put("class_type", "LoraLoaderModelOnly").put("inputs", JSONObject()
        .put("model", JSONArray().put(modelInput.getString(0)).put(modelInput.getInt(1)))
        .put("lora_name", QWEN21_BODY_SWAP_LORA).put("strength_model", 1.0)))
    attention.getJSONObject("inputs").put("model", JSONArray().put(id).put(0))
    return graph
}

internal fun configureQwen21PoseReference(workflow: JSONObject, useFullPhoto: Boolean) {
    val inputs = workflow.getJSONObject("8").getJSONObject("inputs")
    if (useFullPhoto) {
        workflow.remove("3")
        workflow.put("13", JSONObject().put("class_type", "JoinImageWithAlpha").put("inputs", JSONObject()
            .put("image", JSONArray().put("2").put(0)).put("alpha", JSONArray().put("2").put(1))))
        inputs.put("images.image_2", JSONArray().put("13").put(0))
    } else {
        workflow.remove("13")
        workflow.put("3", JSONObject().put("class_type", "DWPreprocessor").put("inputs", JSONObject()
            .put("image", JSONArray().put("2").put(0))
            .put("detect_body", "enable").put("detect_hand", "enable").put("detect_face", "disable")
            .put("resolution", 768).put("bbox_detector", "yolox_l.onnx")
            .put("pose_estimator", "dw-ll_ucoco_384.onnx").put("scale_stick_for_xinsr_cn", "disable")))
        inputs.put("images.image_2", JSONArray().put("3").put(0))
    }
}

internal fun humanCreatorUsesBackCanvas(panel: String): Boolean =
    panel.trim().startsWith("Back", ignoreCase = true) || panel.trim().startsWith("Rear", ignoreCase = true)

internal fun buildQwenExpressionTransferPrompt(
    additionalDirection: String,
    copyHeadDirection: Boolean,
    useQwen21Tags: Boolean = false
): String {
    val canvas = qwenReference(1, useQwen21Tags)
    val reference = qwenReference(2, useQwen21Tags)
    val headDirection = if (copyHeadDirection) {
        "Copy the head direction and gaze from $reference while keeping the face from $canvas."
    } else {
        "Keep the head direction and gaze from $canvas."
    }
    return "$canvas is the image to edit and the source for the person's identity and scene. $reference supplies only the facial expression and its intensity. " +
        "Apply that expression to the person in $canvas. Keep their facial structure, age, skin, hair, clothing, accessories, background, framing, and lighting from $canvas. Do not copy the reference person's identity or appearance. $headDirection " +
        additionalDirectionClause(additionalDirection)
}

internal fun buildQwenPhysiqueTransferPrompt(
    additionalDirection: String,
    scope: PhysiqueTransferScope,
    promptOverride: String = "",
    useQwen21Tags: Boolean = false
): String {
    promptOverride.trim().takeIf { it.isNotEmpty() }?.let { return it }
    val canvas = qwenReference(1, useQwen21Tags)
    val reference = qwenReference(2, useQwen21Tags)
    val transferredArea = if (scope == PhysiqueTransferScope.UpperTorso) "upper body" else "visible body"
    return "Edit $canvas. Remove the upper-body garment and show the person's $transferredArea physique using the body build and visible body details in $reference. " +
        "Use $reference only for physique, proportions, muscle definition, body hair, tattoos, scars, and other visible body marks. It may show a different person. " +
        "Keep the face, hair, pose, lower clothing, accessories, camera framing, background, and lighting from $canvas. Fit the referenced physique naturally to the existing pose and perspective. Keep its actual proportions; do not exaggerate or redesign the body. " +
        "The requested change is the upper garment removal and physique transfer. " +
        additionalDirectionClause(additionalDirection)
}

private fun qualityAngleInstruction(panel: String): String = when {
    panel.contains("front-left", ignoreCase = true) ->
        "<sks> front-left quarter view eye-level shot wide shot"
    panel.contains("left side", ignoreCase = true) || panel.contains("left profile", ignoreCase = true) ->
        "<sks> left side view eye-level shot wide shot"
    panel.contains("front-right", ignoreCase = true) ->
        "<sks> front-right quarter view eye-level shot wide shot"
    panel.contains("right side", ignoreCase = true) || panel.contains("right profile", ignoreCase = true) ->
        "<sks> right side view eye-level shot wide shot"
    panel.contains("three-quarter", ignoreCase = true) || panel.contains("quarter", ignoreCase = true) ->
        "<sks> front-right quarter view eye-level shot wide shot"
    panel.contains("side", ignoreCase = true) || panel.contains("profile", ignoreCase = true) ->
        "<sks> right side view eye-level shot wide shot"
    panel.contains("back", ignoreCase = true) ->
        "<sks> back view eye-level shot wide shot"
    else -> "<sks> front view eye-level shot wide shot"
}

internal fun buildHumanCreatorPanelPrompt(
    personName: String,
    panel: String,
    additionalDirection: String,
    useQwen21Tags: Boolean = false
): String {
    val name = personName.trim().ifBlank { "the person" }
    val rear = humanCreatorUsesBackCanvas(panel)
    val front = qwenReference(if (rear) 2 else 1, useQwen21Tags)
    val back = qwenReference(if (rear) 1 else 2, useQwen21Tags)
    val rearInstruction = if (rear) "Use $back as the canvas and rear-appearance source. Show the back of the head, torso, and outfit; the person faces away from the camera without looking back."
        else "Use $front for identity and front appearance, and $back for the visible rear surfaces of the same person and outfit."
    val cameraInstruction = if (useQwen21Tags) "Requested camera view: $panel." else qualityAngleInstruction(panel)
    return "Create one full-body $panel photograph of $name. $front is the front-view identity reference for $name. $back is the back-view reference of the same person. $rearInstruction " +
        "Keep the same identity, body proportions, hairstyle, outfit, footwear, accessories, and visible markings from the references. Keep the existing garments exactly unchanged, including their front and rear designs. " +
        "$cameraInstruction Use neutral lighting and include the entire person. Return one view of one person, without a collage or inset. " +
        additionalDirectionClause(additionalDirection)
}

internal fun buildQualityCharacterPanelPrompt(
    mode: CharacterSheetMode,
    panel: String,
    additionalDirection: String,
    hasBodyReference: Boolean
): String {
    val secondReference = if (hasBodyReference) {
        "Picture 2 shows the same adult person and supplies only physique, body proportions, outfit, accessories, and details not visible in Picture 1."
    } else {
        "No second reference is provided; infer unseen body and outfit details conservatively from Picture 1."
    }
    val requestedInstruction = if (mode == CharacterSheetMode.Angles) qualityAngleInstruction(panel) else panel.trim()
    return "Picture 1 is the only facial identity reference. $secondReference " +
        "Create one full-body image of the exact same adult person. Preserve ethnicity, apparent age, skin tone, facial structure, eye shape, nose, lips, jawline, hairline, hairstyle, physique, proportions, clothing, materials, accessories, and defining marks. " +
        "Keep Picture 1's existing garments exactly unchanged: retain garment count, layering, fit, color, fabric, pattern, visible logos, footwear, jewelry, and accessories. Do not replace, remove, add, restyle, recolor, or blend garments between references. " +
        "Do not redesign, beautify, average, or blend the face. Use consistent lighting, color treatment, background, and photographic style. " +
        "Change only the requested ${if (mode == CharacterSheetMode.Angles) "camera viewpoint" else "body pose"}. Requested view or pose: $requestedInstruction. Return one image only, without a collage, duplicated person, inset, labels, or text. " +
        additionalDirectionClause(additionalDirection)
}

internal fun buildCharacterSheetPrompt(
    mode: CharacterSheetMode,
    panels: List<String>,
    additionalDirection: String,
    hasBodyReference: Boolean,
    useQwen21Tags: Boolean = false
): String {
    require(panels.size == 4) { "Character Sheet requires exactly four panels." }
    val primary = qwenReference(1, useQwen21Tags)
    val body = qwenReference(2, useQwen21Tags)
    val referenceInstruction = if (hasBodyReference) {
        "$primary is the primary identity reference. $body is the same person's full-body reference for physique, proportions, outfit, accessories, and details not visible in $primary."
    } else {
        "$primary is the primary identity reference. Infer unseen details conservatively from it."
    }
    val panelText = panels.mapIndexed { index, panel -> "Panel ${index + 1}: $panel." }.joinToString(" ")
    val modeText = if (mode == CharacterSheetMode.Angles) "Change only camera viewpoint between panels." else "Change only the requested body pose between panels."
    return "Create one clean 2x2 landscape character contact sheet of the same adult person. $referenceInstruction " +
        "Preserve facial identity, age, skin tone, facial geometry, physique, body proportions, hairstyle, hairline, outfit, materials, accessories, and defining marks across every panel. " +
        "Keep Picture 1's existing garments exactly unchanged across every panel: retain garment count, layering, fit, color, fabric, pattern, visible logos, footwear, jewelry, and accessories. Do not replace, remove, add, restyle, recolor, or blend garments between references. " +
        "Keep the same person, scale, lighting, background, and image style in every panel. Use full-body framing whenever the requested pose needs it. $modeText $panelText " +
        additionalDirectionClause(additionalDirection)
}

private const val SECURE_PRIMARY_PLACEHOLDER = "__comfyapp_secure_primary__"
private const val SECURE_POSE_PLACEHOLDER = "__comfyapp_secure_pose__"
private const val SECURE_UPLOAD_PATH = "/comfyapp_secure/upload"
private const val SECURE_RESULT_PATH = "/comfyapp_secure/result"
private const val SECURE_REQUEST_PATH = "/comfyapp_secure/request"
private const val SECURE_STATUS_PATH = "/comfyapp_secure/status"
private const val SECURE_KEY_HEADER = "X-ComfyApp-Key"

private data class SecureGeneration(
    val requestId: String = UUID.randomUUID().toString(),
    val key: ByteArray = ByteArray(32).also { SecureRandom().nextBytes(it) }
)

private class SecureTransportUnavailableException(message: String) : IOException(message)
internal class ComfyExecutionFailedException(message: String) : IOException(message)
private class RemoteGenerationPendingException(message: String, cause: Throwable) : IOException(message, cause)

internal data class SecureNodeTransform(
    val classType: String,
    val slot: String?,
    val requestId: String?
)

internal fun secureNodeTransform(
    classType: String,
    imageValue: String?,
    requestId: String,
    imageSlots: Map<String, String>
): SecureNodeTransform = when (classType) {
    "LoadImage" -> SecureNodeTransform(
        classType = "ComfyAppSecureLoadImage",
        slot = imageSlots[imageValue]
            ?: throw IllegalArgumentException("No secure slot mapping for LoadImage image value $imageValue"),
        requestId = requestId
    )
    "PreviewImage", "SaveImage" -> SecureNodeTransform("ComfyAppSecurePreviewImage", null, requestId)
    else -> SecureNodeTransform(classType, null, null)
}

internal fun transformWorkflowForSecureTransport(
    workflow: JSONObject,
    requestId: String,
    imageSlots: Map<String, String>
): JSONObject {
    val transformed = workflow
    val keys = transformed.keys()
    while (keys.hasNext()) {
        val nodeId = keys.next()
        val node = transformed.optJSONObject(nodeId) ?: continue
        val originalClassType = node.optString("class_type")
        val nodeTransform = secureNodeTransform(
            classType = originalClassType,
            imageValue = node.optJSONObject("inputs")?.optString("image", ""),
            requestId = requestId,
            imageSlots = imageSlots
        )
        when (originalClassType) {
            "LoadImage" -> {
                val inputs = node.optJSONObject("inputs")
                    ?: throw IllegalArgumentException("LoadImage node $nodeId has no inputs")
                node.put("class_type", nodeTransform.classType)
                inputs.remove("image")
                inputs.put("request_id", requestId)
                inputs.put("slot", checkNotNull(nodeTransform.slot))
            }
            "PreviewImage", "SaveImage" -> {
                val inputs = node.optJSONObject("inputs") ?: JSONObject()
                node.put("class_type", nodeTransform.classType)
                inputs.remove("filename_prefix")
                inputs.put("request_id", requestId)
                node.put("inputs", inputs)
            }
        }
    }
    return transformed
}

internal fun encryptAesGcm(plaintext: ByteArray, key: ByteArray): ByteArray {
    require(key.size == 32) { "ComfyApp transport key must be 32 bytes." }
    val nonce = ByteArray(12).also { SecureRandom().nextBytes(it) }
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, nonce))
    return nonce + cipher.doFinal(plaintext)
}

internal fun decryptAesGcm(encrypted: ByteArray, key: ByteArray): ByteArray {
    require(key.size == 32) { "ComfyApp transport key must be 32 bytes." }
    require(encrypted.size > 12 + 16) { "Encrypted payload is too short." }
    val nonce = encrypted.copyOfRange(0, 12)
    val ciphertext = encrypted.copyOfRange(12, encrypted.size)
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, nonce))
    return cipher.doFinal(ciphertext)
}

private object TransportKeyProtection {
    private const val KEYSTORE = "AndroidKeyStore"
    private const val ALIAS = "ComfyAppTransportKey"

    private fun key() = (KeyStore.getInstance(KEYSTORE).apply { load(null) }
        .getKey(ALIAS, null) as? javax.crypto.SecretKey ?: run {
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            ).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        generator.generateKey()
    })

    fun protect(rawKey: ByteArray): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        // Android Keystore requires the provider to generate encryption IVs for this key.
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val nonce = cipher.iv ?: throw IllegalStateException("Android Keystore did not create an AES-GCM IV.")
        return Base64.encodeToString(nonce + cipher.doFinal(rawKey), Base64.NO_WRAP)
    }

    fun unprotect(encoded: String): ByteArray {
        val encrypted = Base64.decode(encoded, Base64.NO_WRAP)
        require(encrypted.size > 28) { "Stored transport key is invalid." }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val parameters = GCMParameterSpec(128, encrypted.copyOfRange(0, 12))
        cipher.init(Cipher.DECRYPT_MODE, key(), parameters)
        return cipher.doFinal(encrypted.copyOfRange(12, encrypted.size))
    }
}

private data class ComfyControllerStatus(
    val comfyUi: String,
    val managed: Boolean,
    val message: String,
    val comfyUiAddress: String?
)

private fun persistComfyControllerSettings(
    prefs: android.content.SharedPreferences,
    address: String,
    token: String
) {
    val editor = prefs.edit().putString("comfy_controller_address", address.trim())
    if (token.isBlank()) {
        editor.remove("comfy_controller_token")
    } else {
        val tokenBytes = token.trim().toByteArray(Charsets.UTF_8)
        try {
            editor.putString("comfy_controller_token", TransportKeyProtection.protect(tokenBytes))
        } finally {
            tokenBytes.fill(0)
        }
    }
    editor.apply()
}

private fun loadComfyControllerToken(prefs: android.content.SharedPreferences): String {
    val protected = prefs.getString("comfy_controller_token", null) ?: return ""
    val bytes = runCatching { TransportKeyProtection.unprotect(protected) }.getOrNull() ?: return ""
    return try {
        bytes.toString(Charsets.UTF_8)
    } finally {
        bytes.fill(0)
    }
}

private object ComfyRemoteController {
    suspend fun request(
        client: OkHttpClient,
        address: String,
        token: String,
        action: String
    ): ComfyControllerStatus = withContext(Dispatchers.IO) {
        require(action in setOf("status", "start", "stop")) { "Unsupported controller action." }
        require(address.startsWith("https://", ignoreCase = true) || address.startsWith("http://", ignoreCase = true)) {
            "Enter the laptop's Tailscale controller URL."
        }
        require(token.isNotBlank()) { "Enter the laptop controller token first." }
        val base = address.trim().trimEnd('/')
        val request = Request.Builder()
            .url("$base/$action")
            .header("Authorization", "Bearer ${token.trim()}")
            .header("Accept", "application/json")
            .apply {
                if (action != "status") post(ByteArray(0).toRequestBody(null))
                else get()
            }
            .build()
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            val json = runCatching { JSONObject(body) }.getOrNull()
            if (!response.isSuccessful) {
                throw IOException(json?.optString("error")?.takeIf { it.isNotBlank() }
                    ?: "Controller request failed: HTTP ${response.code}.")
            }
            ComfyControllerStatus(
                comfyUi = json?.optString("comfyui", "unknown") ?: "unknown",
                managed = json?.optBoolean("managed", false) ?: false,
                comfyUiAddress = json?.optString("comfyui_address")
                    ?.takeIf { it.startsWith("http://") || it.startsWith("https://") },
                message = json?.optString("message")?.takeIf { it.isNotBlank() }
                    ?: when (json?.optString("comfyui")) {
                        "running" -> "ComfyUI is running."
                        "starting" -> "ComfyUI is starting."
                        else -> "ComfyUI is stopped."
                    }
            )
        }
    }
}

private object ComfyApi {
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    private val nodeLabels = mapOf(
        "76" to "Loading source image",
        "75:80" to "Resizing input",
        "75:81" to "Reading image size",
        "75:70" to "Loading Flux model",
        "75:100" to "Applying LoRA 1",
        "75:104" to "Applying LoRA 2",
        "75:71" to "Loading text encoder",
        "75:74" to "Encoding prompt",
        "75:67" to "Encoding negative prompt",
        "75:72" to "Loading VAE",
        "75:79:78" to "Encoding reference image",
        "75:79:77" to "Preparing positive reference",
        "75:79:76" to "Preparing negative reference",
        "75:66" to "Creating latent",
        "75:61" to "Selecting sampler",
        "75:62" to "Scheduling steps",
        "75:63" to "Guiding with CFG",
        "75:73" to "Preparing noise",
        "75:64" to "Sampling",
        "75:65" to "Decoding result",
        "9" to "Preparing preview",
        "250:185" to "Preparing character reference",
        "260:208" to "Preparing target pose",
        "272:64" to "Transferring pose",
        "272:65" to "Decoding pose transfer",
        "5" to "Qwen sampling",
        "7" to "Decoding Qwen result",
        "8" to "Preparing Qwen preview",
        "104" to "Preparing pose preview"
    )
    private val qwen21StandardNodeLabels = mapOf(
        "2" to "Loading Qwen Image 2.1 model",
        "3" to "Loading Qwen Image 2.1 VAE",
        "4" to "Loading Qwen3-VL text encoder",
        "6" to "Preparing Qwen Image 2.1 conditioning",
        "7" to "Encoding Qwen Image 2.1 prompt",
        "8" to "Encoding negative prompt",
        "9" to "Encoding input image",
        "10" to "Sampling Qwen Image 2.1",
        "11" to "Decoding Qwen Image 2.1 result",
        "12" to "Preparing Qwen Image 2.1 preview",
        "13" to "Loading source image",
        "18" to "Loading reference image",
        "19" to "Extracting pose keypoints"
    )
    private val qwen21PrunaNodeLabels = mapOf(
        "1" to "Loading secure source image",
        "3" to "Loading Qwen Image 2.1 model",
        "4" to "Loading Qwen3-VL text encoder",
        "5" to "Loading Qwen Image 2.1 VAE",
        "6" to "Encoding prompt and image",
        "11" to "Applying Pruna 8-step adapter",
        "7" to "Preparing Qwen Image 2.1 cache",
        "12" to "Selecting Euler sampler",
        "13" to "Preparing Pruna sigma schedule",
        "8" to "Sampling Qwen Image 2.1 · 8 steps",
        "9" to "Decoding Pruna result",
        "10" to "Encrypting output preview"
    )

    private fun nodeLabel(mode: WorkflowMode, nodeId: String): String? =
        when {
            mode == WorkflowMode.Qwen21Pruna8Step -> qwen21PrunaNodeLabels[nodeId] ?: nodeLabels[nodeId]
            mode == WorkflowMode.Qwen21StandardCreate || mode.isQwenStandardReferenceTransfer() || mode == WorkflowMode.Qwen21StandardCharacterSheet || mode.isQwenStandardHumanCreator() -> qwen21StandardNodeLabels[nodeId] ?: nodeLabels[nodeId]
            else -> nodeLabels[nodeId]
        }

    fun displayAddress(address: String): String = normalizeBase(address)

    internal fun isTailscaleAddress(address: String): Boolean {
        val candidate = address.trim().let { if ("://" in it) it else "http://$it" }
        val host = runCatching { URI(candidate).host }.getOrNull()
            ?.trimEnd('.')?.lowercase() ?: return false
        if (host.endsWith(".ts.net")) return true
        val octets = host.split('.')
        if (octets.size != 4) return false
        val values = octets.map { it.toIntOrNull() ?: return false }
        return values[0] == 100 && values[1] in 64..127 && values.all { it in 0..255 }
    }

    fun clientForAddress(context: Context, client: OkHttpClient, address: String): OkHttpClient =
        if (isTailscaleAddress(address)) {
            client.newBuilder()
                .socketFactory(SocketFactory.getDefault())
                .connectionPool(ConnectionPool(0, 1, TimeUnit.MILLISECONDS))
                .build()
        } else {
            preferWifi(context, client)
        }

    private fun normalizeBase(address: String): String {
        val trimmed = address.trim().removeSuffix("/")
        val scheme = if (trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("wss://", ignoreCase = true)) "https" else "http"
        val withoutScheme = trimmed
            .removePrefix("http://")
            .removePrefix("https://")
            .removePrefix("ws://")
            .removePrefix("wss://")
        val withPort = if (withoutScheme.contains(":")) withoutScheme else "$withoutScheme:8188"
        return "$scheme://$withPort"
    }

    private fun normalizeWs(address: String): String {
        val base = normalizeBase(address)
        return if (base.startsWith("https://")) base.replaceFirst("https://", "wss://")
        else base.replaceFirst("http://", "ws://")
    }

    fun preferWifi(context: Context, client: OkHttpClient): OkHttpClient {
        val connectivity = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return client
        val activeWifi = connectivity.activeNetwork?.takeIf { network ->
            connectivity.getNetworkCapabilities(network)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        }
        val wifi = activeWifi ?: connectivity.allNetworks.firstOrNull { network ->
            val capabilities = connectivity.getNetworkCapabilities(network)
            capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_SUSPENDED)
        } ?: return client
        // Use the active Wi-Fi network even when Android marks the hotspot as having no internet.
        // A fresh pool prevents connections from a previous mobile/Wi-Fi network being reused.
        return client.newBuilder()
            .socketFactory(wifi.socketFactory)
            .connectionPool(ConnectionPool(0, 1, TimeUnit.MILLISECONDS))
            .build()
    }

    data class HealthResult(val connected: Boolean, val message: String)

    suspend fun discover(context: Context): String? = withContext(Dispatchers.IO) {
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            ?: return@withContext null
        val dhcp = wifiManager.dhcpInfo ?: return@withContext null
        val phoneIp = dhcp.ipAddress
        if (phoneIp == 0) return@withContext null

        // DhcpInfo stores IPv4 values little-endian; convert before subnet math.
        val phoneAddress = Integer.reverseBytes(phoneIp)
        val subnetMask = Integer.reverseBytes(dhcp.netmask.takeIf { it != 0 } ?: 0x00FFFFFF)
        val prefix = Integer.bitCount(subnetMask)
        val network = if (prefix in 22..30) {
            phoneAddress and subnetMask
        } else {
            phoneAddress and 0xFFFFFF00.toInt()
        }
        val firstHost = network + 1
        val lastHost = if (prefix in 22..30) {
            network + (1 shl (32 - prefix)) - 2
        } else {
            network + 254
        }
        val probeClient = preferWifi(context, OkHttpClient.Builder()
            .connectTimeout(600, TimeUnit.MILLISECONDS)
            .readTimeout(600, TimeUnit.MILLISECONDS)
            .callTimeout(1, TimeUnit.SECONDS)
            .build())
        try {
            for (hosts in (firstHost..lastHost).chunked(16)) {
                val found = coroutineScope {
                    hosts.map { host ->
                        async {
                            val address = ipv4Address(host)
                            runCatching {
                                val request = Request.Builder()
                                    .url("http://$address:8188$SECURE_STATUS_PATH")
                                    .header("Cache-Control", "no-cache")
                                    .get()
                                    .build()
                                probeClient.newCall(request).execute().use { response ->
                                    if (!response.isSuccessful) return@use null
                                    val status = JSONObject(response.body?.string() ?: "{}")
                                    if (status.optBoolean("comfyapp_secure", false) &&
                                        status.optString("protocol") == "aes-256-gcm-nonce12-ciphertext-tag16"
                                    ) address else null
                                }
                            }.getOrNull()
                        }
                    }.awaitAll().firstOrNull { it != null }
                }
                if (found != null) return@withContext found
            }
            null
        } finally {
            probeClient.dispatcher.executorService.shutdown()
            probeClient.connectionPool.evictAll()
        }
    }

    private fun ipv4Address(value: Int): String = listOf(
        value ushr 24 and 0xFF,
        value ushr 16 and 0xFF,
        value ushr 8 and 0xFF,
        value and 0xFF
    ).joinToString(".")

    suspend fun health(client: OkHttpClient, address: String): HealthResult = withContext(Dispatchers.IO) {
        fun check(candidate: OkHttpClient): HealthResult {
            val base = normalizeBase(address)
            val healthClient = candidate.newBuilder()
                .connectTimeout(4, TimeUnit.SECONDS)
                .readTimeout(8, TimeUnit.SECONDS)
                .callTimeout(10, TimeUnit.SECONDS)
                .build()
            healthClient.newCall(Request.Builder().url("$base/system_stats").get().build()).execute().use { response ->
                if (!response.isSuccessful) {
                    return HealthResult(false, "ComfyUI returned HTTP ${response.code}.")
                }
            }
            healthClient.newCall(Request.Builder().url("$base$SECURE_STATUS_PATH").get().build()).execute().use { response ->
                if (!response.isSuccessful) {
                    return HealthResult(
                        false,
                        "ComfyUI is reachable, but $SECURE_STATUS_PATH is unavailable. No plaintext fallback is allowed."
                    )
                }
                val status = JSONObject(response.body?.string() ?: "{}")
                val capabilities = status.optJSONArray("capabilities")
                val canRegisterResultChannel = capabilities?.let { values ->
                    (0 until values.length()).any { values.optString(it) == "request_registration" }
                } == true
                if (!status.optBoolean("comfyapp_secure", false) ||
                    status.optString("protocol") != "aes-256-gcm-nonce12-ciphertext-tag16" ||
                    !canRegisterResultChannel
                ) {
                    return HealthResult(false, "ComfyUI secure extension is outdated. Restart ComfyUI after updating ComfyAppSecure.")
                }
            }
            return HealthResult(true, "Secure ComfyUI transport available.")
        }

        val preferredResult = runCatching { check(client) }.getOrElse { throwable ->
            HealthResult(false, throwable.message ?: "connection failed")
        }
        if (preferredResult.connected) return@withContext preferredResult

        // Direct IP HTTP does not require internet, DNS, or a validated hotspot. Retry with a
        // fresh unbound client in case Android declined the Wi-Fi socket factory for this LAN.
        val directLanClient = OkHttpClient.Builder()
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .callTimeout(10, TimeUnit.SECONDS)
            .connectionPool(ConnectionPool(0, 1, TimeUnit.MILLISECONDS))
            .build()
        val directResult = runCatching { check(directLanClient) }.getOrElse { throwable ->
            HealthResult(false, throwable.message ?: "connection failed")
        }
        if (directResult.connected) directResult else HealthResult(
            false,
            "Could not reach secure ComfyUI transport on the local network: ${directResult.message.ifBlank { preferredResult.message }}"
        )
    }

    suspend fun fetchLoras(client: OkHttpClient, address: String): List<String> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder().url("${normalizeBase(address)}/object_info/LoraLoaderModelOnly").get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext emptyList()
                val json = JSONObject(response.body?.string() ?: "{}")
                val choices = json
                    .getJSONObject("LoraLoaderModelOnly")
                    .getJSONObject("input")
                    .getJSONObject("required")
                    .getJSONArray("lora_name")
                    .getJSONArray(0)
                List(choices.length()) { choices.getString(it) }
            }
        }.getOrDefault(emptyList())
    }

    /** Offline-only readiness probe. It uses the connected ComfyUI's object_info endpoints. */
    suspend fun modelReadiness(client: OkHttpClient, address: String, family: ModelFamily): String = withContext(Dispatchers.IO) {
        val classes = when (family) {
            ModelFamily.QwenImage21 -> listOf(
                "UNETLoader", "CLIPLoader", "VAELoader", "TextEncodeQwenImage21",
                "QwenImage21Cache", "EmptyLatentImage",
                "ComfyAppSecureLoadImage", "ComfyAppSecurePreviewImage"
            )
            ModelFamily.Flux2Klein9B -> listOf("UNETLoader", "CLIPLoader", "VAELoader")
            ModelFamily.WanVideo -> listOf("UNETLoader", "VAELoader")
            ModelFamily.LegacyQwen -> listOf("UNETLoader", "VAELoader")
        }
        val missing = classes.filter { nodeClass ->
            runCatching {
                val request = Request.Builder().url("${normalizeBase(address)}/object_info/$nodeClass").get().build()
                client.newCall(request).execute().use { !it.isSuccessful }
            }.getOrDefault(true)
        }
        when {
            missing.isNotEmpty() -> "Incompatible: missing ${missing.joinToString()}"
            family == ModelFamily.QwenImage21 -> {
                val requiredModels = mapOf(
                    "UNETLoader" to "qwen_image_2.1_int8_convrot.safetensors",
                    "CLIPLoader" to "qwen3vl_8b_w4a8.safetensors",
                    "VAELoader" to "qwen_image_2.1_vae_bf16.safetensors"
                )
                val absent = requiredModels.filter { (nodeClass, filename) ->
                    runCatching {
                        val request = Request.Builder().url("${normalizeBase(address)}/object_info/$nodeClass").get().build()
                        client.newCall(request).execute().use { response ->
                            !response.isSuccessful || !response.body?.string().orEmpty().contains(filename, ignoreCase = true)
                        }
                    }.getOrDefault(true)
                }.values
                if (absent.isEmpty()) "Ready" else "Missing model: ${absent.joinToString()}"
            }
            else -> "Ready"
        }
    }

    suspend fun interrupt(client: OkHttpClient, address: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("${normalizeBase(address)}/interrupt")
                .post(ByteArray(0).toRequestBody("application/octet-stream".toMediaType()))
                .build()
            client.newCall(request).execute().use { response -> response.isSuccessful }
        }.getOrDefault(false)
    }

    suspend fun cancelSpecificPrompt(client: OkHttpClient, address: String, promptId: String) =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url("${normalizeBase(address)}/api/jobs/$promptId/cancel")
                .post(ByteArray(0).toRequestBody("application/octet-stream".toMediaType()))
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("Could not cancel video frame: HTTP ${response.code}")
            }
        }

    suspend fun promptIsQueued(client: OkHttpClient, address: String, promptId: String): Boolean =
        withContext(Dispatchers.IO) {
            val request = Request.Builder().url("${normalizeBase(address)}/queue").get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("Could not confirm video frame stopped: HTTP ${response.code}")
                val queue = JSONObject(response.body?.string() ?: "{}")
                listOf("queue_running", "queue_pending").any { key ->
                    val entries = queue.optJSONArray(key) ?: return@any false
                    (0 until entries.length()).any { index ->
                        entries.optJSONArray(index)?.optString(1) == promptId
                    }
                }
            }
        }

    suspend fun generateQwenVideoFrame(
        context: Context,
        client: OkHttpClient,
        address: String,
        source: ByteArray,
        references: List<ByteArray>,
        roles: List<String>,
        prompt: String,
        seed: String,
        promptId: String,
        onPromptId: (String, String, ByteArray) -> Unit,
        shouldAbort: () -> Boolean,
        onProgress: (String, Float?) -> Unit,
        poseGuidedGrid: Boolean = false,
        fastSteps: Boolean = true
    ): GenerateResult = generate(
        client = client, address = address, imageBytes = source, poseImageBytes = null,
        referenceImageBytes = references, qwen21ReferenceRoles = roles,
        workflowMode = when {
            fastSteps && references.isEmpty() -> WorkflowMode.Qwen21EditFast
            fastSteps -> WorkflowMode.Qwen21MultiReferenceFast
            references.isEmpty() -> WorkflowMode.QwenEdit
            else -> WorkflowMode.Qwen21MultiReference
        },
        modelFamily = ModelFamily.QwenImage21,
        poseWorkflowTemplate = "", qwenWorkflowTemplate = "",
        qwen21EditTemplate = context.loadWorkflowAsset("qwen_21_edit_api.json"),
        prompt = prompt, negative = "", steps = if (fastSteps) 8 else 25, cfg = 1f, megapixels = 0.41f,
        denoise = 1f, seed = seed,
        lora1Enabled = false, selectedLora1 = "", lora1Strength = 0f,
        lora2Enabled = false, selectedLora2 = "", lora2Strength = 0f,
        qwen21CacheMode = Qwen21CacheMode.AutoInt8,
        qwenOptionalExtra1Enabled = false, qwenOptionalSelectedExtra1 = "", qwenOptionalExtra1Strength = 0f,
        qwenOptionalExtra2Enabled = false, qwenOptionalSelectedExtra2 = "", qwenOptionalExtra2Strength = 0f,
        characterSheetMode = CharacterSheetMode.Angles, characterSheetPanels = ANGLE_PANELS,
        customFilterEnabled = false, customFilterPhrases = "", qwen21FrameResolution = 0,
        onPromptId = onPromptId, shouldAbort = shouldAbort, onProgress = onProgress,
        requestedPromptId = promptId, onSecurePrepared = onPromptId, repeatableResult = true,
        qwen21VideoPoseGuide = poseGuidedGrid
    )

    suspend fun generateVideo(
        client: OkHttpClient,
        address: String,
        referenceImageBytes: ByteArray,
        silentVideoBytes: ByteArray,
        request: GenerationRequest,
        onPromptId: (String, String, ByteArray) -> Unit,
        shouldAbort: () -> Boolean,
        onProgress: (String, Float?) -> Unit
    ): GenerateResult = withContext(Dispatchers.IO) {
        val startedAtMs = System.currentTimeMillis()
        val base = normalizeBase(address)
        val secureGeneration = SecureGeneration()
        var submitted = false
        var complete = false
        var preserveRequest = false
        try {
            onProgress("Encrypting reference image...", 0.02f)
            secureUpload(client, base, secureGeneration, "primary", referenceImageBytes)
            onProgress("Encrypting silent video clip...", 0.06f)
            secureUpload(client, base, secureGeneration, "video", silentVideoBytes)
            val workflow = buildVideoWorkflow(secureGeneration.requestId, request)
            onProgress("Submitting ${request.videoEngine.label} video workflow...", 0.1f)
            val promptId = postPrompt(client, base, UUID.randomUUID().toString(), workflow)
            submitted = true
            preserveRequest = true
            onPromptId(promptId, secureGeneration.requestId, secureGeneration.key.copyOf())
            val output = waitForResult(client, base, promptId, shouldAbort) { stage, progress ->
                onProgress(stage, progress)
            }
            onProgress("Downloading encrypted video...", 0.96f)
            val bytes = downloadSecureResult(client, base, output.info, secureGeneration)
            val poster = decodeVideoPoster(bytes) ?: throw IOException("ComfyUI returned an unreadable video result.")
            val original = decodePreview(referenceImageBytes) ?: throw IOException("Could not read the reference image.")
            val id = System.currentTimeMillis()
            complete = true
            GenerateResult(
                id = id,
                title = "Video Person Replace",
                createdLabel = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(id)),
                bytes = bytes,
                bitmap = poster,
                originalBitmap = original,
                mediaType = GenerationMediaType.Video,
                durationMs = 2750L,
                engine = request.videoEngine,
                comfyExecutionMs = output.executionMs,
                totalElapsedMs = (System.currentTimeMillis() - startedAtMs).coerceAtLeast(0L)
            )
        } catch (error: ComfyExecutionFailedException) {
            preserveRequest = false
            throw error
        } catch (error: IOException) {
            if (submitted && !shouldAbort() && error !is SecureTransportUnavailableException) {
                preserveRequest = true
                throw RemoteGenerationPendingException("Connection to ComfyUI was interrupted after the video job was queued.", error)
            }
            throw error
        } finally {
            if (!complete && !preserveRequest) runCatching { deleteSecureRequest(client, base, secureGeneration) }
            secureGeneration.key.fill(0)
        }
    }

    private fun buildVideoWorkflow(requestId: String, request: GenerationRequest): JSONObject {
        fun link(node: String, output: Int = 0) = JSONArray().put(node).put(output)
        fun node(type: String, inputs: JSONObject) = JSONObject().put("class_type", type).put("inputs", inputs)
        val portrait = request.videoPortrait
        val width = if (portrait) 352 else 640
        val height = if (portrait) 640 else 352
        val modelName = if (request.videoEngine == VideoEngine.Fast) {
            "wan2.1-vace-1.3b-q4_k_m.gguf"
        } else {
            "Wan2.2-Animate-14B-Q3_K_M.gguf"
        }
        val workflow = JSONObject()
        workflow.put("1", node("ComfyAppSecureLoadVideo", JSONObject()
            .put("request_id", requestId).put("slot", "video")
            .put("start_seconds", request.videoTrimStartMs / 1000.0).put("fps", 12.0).put("frame_count", 33)))
        workflow.put("2", node("ComfyAppSecureLoadImage", JSONObject().put("request_id", requestId).put("slot", "primary")))
        workflow.put("3", node("CLIPLoader", JSONObject()
            .put("clip_name", "umt5_xxl_fp8_e4m3fn_scaled.safetensors").put("type", "wan").put("device", "cpu")))
        workflow.put("4", node("CLIPTextEncode", JSONObject().put("text", request.prompt).put("clip", link("3"))))
        workflow.put("5", node("CLIPTextEncode", JSONObject().put("text", "").put("clip", link("3"))))
        workflow.put("6", node("VAELoader", JSONObject().put("vae_name", "wan_2.1_vae.safetensors")))
        workflow.put("7", node("UnetLoaderGGUF", JSONObject().put("unet_name", modelName)))
        if (request.videoEngine == VideoEngine.Fast) {
            workflow.put("8", node("WanVaceToVideo", JSONObject()
                .put("positive", link("4")).put("negative", link("5")).put("vae", link("6"))
                .put("width", width).put("height", height).put("length", 33).put("batch_size", 1).put("strength", 1.0)
                .put("control_video", link("1")).put("reference_image", link("2"))))
            workflow.put("9", node("KSampler", JSONObject()
                .put("model", link("7")).put("positive", link("8")).put("negative", link("8", 1)).put("latent_image", link("8", 2))
                .put("seed", request.seed.toLongOrNull() ?: System.currentTimeMillis()).put("steps", 6).put("cfg", 1.0)
                .put("sampler_name", "euler").put("scheduler", "simple").put("denoise", 1.0)))
            workflow.put("10", node("TrimVideoLatent", JSONObject().put("samples", link("9")).put("trim_amount", link("8", 3))))
            workflow.put("11", node("VAEDecode", JSONObject().put("samples", link("10")).put("vae", link("6"))))
        } else {
            workflow.put("8", node("WanAnimateToVideo", JSONObject()
                .put("positive", link("4")).put("negative", link("5")).put("vae", link("6"))
                .put("width", width).put("height", height).put("length", 33).put("batch_size", 1)
                .put("reference_image", link("2")).put("face_video", link("1")).put("pose_video", link("1"))
                .put("background_video", link("1")).put("continue_motion_max_frames", 5).put("video_frame_offset", 0)))
            workflow.put("9", node("KSampler", JSONObject()
                .put("model", link("7")).put("positive", link("8")).put("negative", link("8", 1)).put("latent_image", link("8", 2))
                .put("seed", request.seed.toLongOrNull() ?: System.currentTimeMillis()).put("steps", 6).put("cfg", 1.0)
                .put("sampler_name", "euler").put("scheduler", "simple").put("denoise", 1.0)))
            workflow.put("10", node("TrimVideoLatent", JSONObject().put("samples", link("9")).put("trim_amount", link("8", 3))))
            workflow.put("11", node("VAEDecode", JSONObject().put("samples", link("10")).put("vae", link("6"))))
        }
        workflow.put("12", node("ComfyAppSecurePreviewVideo", JSONObject().put("images", link("11")).put("request_id", requestId).put("fps", 12.0)))
        return workflow
    }

    suspend fun generate(
        client: OkHttpClient,
        address: String,
        imageBytes: ByteArray,
        poseImageBytes: ByteArray?,
        maskImageBytes: ByteArray? = null,
        referenceImageBytes: List<ByteArray> = emptyList(),
        qwen21ReferenceRoles: List<String> = emptyList(),
        qwen21Transparent: Boolean = false,
        qwen21Aspect: Qwen21Aspect = Qwen21Aspect.Square,
        workflowMode: WorkflowMode,
        modelFamily: ModelFamily,
        poseWorkflowTemplate: String,
        qwenWorkflowTemplate: String,
        referenceTransferWorkflowTemplate: String = "",
        qwen21CreateTemplate: String = "",
        qwen21EditTemplate: String = "",
        prompt: String,
        negative: String,
        steps: Int,
        cfg: Float,
        megapixels: Float,
        denoise: Float,
        seed: String,
        lora1Enabled: Boolean,
        selectedLora1: String,
        lora1Strength: Float,
        lora2Enabled: Boolean,
        selectedLora2: String,
        lora2Strength: Float,
        qwenPerformanceProfile: QwenPerformanceProfile = QwenPerformanceProfile.Custom,
        qwen21CacheMode: Qwen21CacheMode = Qwen21CacheMode.AutoInt8,
        qwenOptionalExtra1Enabled: Boolean,
        qwenOptionalSelectedExtra1: String,
        qwenOptionalExtra1Strength: Float,
        qwenOptionalExtra2Enabled: Boolean,
        qwenOptionalSelectedExtra2: String,
        qwenOptionalExtra2Strength: Float,
        characterSheetMode: CharacterSheetMode,
        characterSheetPanels: List<String>,
        poseUseFullReferencePhoto: Boolean = false,
        qwen21PoseSkeletonEnabled: Boolean = true,
        expressionCopyHeadDirection: Boolean = false,
        physiqueTransferScope: PhysiqueTransferScope = PhysiqueTransferScope.UpperTorso,
        physiquePromptOverride: String = "",
        characterSheetQualityPanel: String? = null,
        characterSheetPanelSize: CharacterSheetPanelSize = CharacterSheetPanelSize.Balanced,
        customFilterEnabled: Boolean,
        customFilterPhrases: String,
        qwen21FrameResolution: Int? = null,
        onPromptId: (String, String, ByteArray) -> Unit,
        shouldAbort: () -> Boolean,
        onProgress: (String, Float?) -> Unit,
        requestedPromptId: String? = null,
        onSecurePrepared: ((String, String, ByteArray) -> Unit)? = null,
        repeatableResult: Boolean = false,
        qwen21VideoPoseGuide: Boolean = false,
        sheetDesignerState: String = "",
        poseStudioState: String = ""
    ): GenerateResult = withContext(Dispatchers.IO) {
        val startedAtMs = System.currentTimeMillis()
        val blockedReason = blockedPrompt(prompt, customFilterEnabled, customFilterPhrases)
        if (blockedReason != null) throw IllegalArgumentException(blockedReason)
        val base = normalizeBase(address)
        val clientId = UUID.randomUUID().toString()
        val secureGeneration = SecureGeneration()
        var completed = false
        var promptSubmitted = false
        var preserveSecureRequest = false
        var progressSocket: WebSocket? = null
        progressSocket = client.newWebSocket(
            Request.Builder().url("${normalizeWs(address)}/ws?clientId=$clientId").build(),
            object : WebSocketListener() {
                override fun onMessage(webSocket: WebSocket, text: String) {
                    val json = runCatching { JSONObject(text) }.getOrNull() ?: return
                    when (json.optString("type")) {
                        "progress" -> {
                            val data = json.optJSONObject("data") ?: return
                            val value = data.optDouble("value", 0.0).toFloat()
                            val max = data.optDouble("max", 0.0).toFloat()
                            val node = data.optString("node", "")
                            val label = nodeLabel(workflowMode, node) ?: "Working"
                            if (max > 0f) onProgress("$label: step ${value.toInt()} / ${max.toInt()}", value / max)
                        }
                        "progress_state" -> {
                            val data = json.optJSONObject("data") ?: return
                            val node = data.optString("node", "")
                            val label = nodeLabel(workflowMode, node) ?: "Workflow progress"
                            val value = data.optDouble("value", -1.0).toFloat()
                            val max = data.optDouble("max", -1.0).toFloat()
                            if (value >= 0f && max > 0f) onProgress("$label: ${value.toInt()} / ${max.toInt()}", value / max)
                            else onProgress(label, null)
                        }
                        "executing" -> {
                            val data = json.optJSONObject("data")
                            val node = data?.optString("node", "").orEmpty()
                            val promptId = data?.optString("prompt_id", "").orEmpty()
                            val label = if (node.isBlank() || node == "null") "Finishing workflow" else nodeLabel(workflowMode, node) ?: "Running node $node"
                            onProgress(if (promptId.isBlank()) label else "$label ($promptId)", null)
                        }
                        "execution_start" -> onProgress("Execution started", 0.12f)
                        "execution_cached" -> onProgress("Using cached nodes", null)
                        "executed" -> {
                            val data = json.optJSONObject("data")
                            val node = data?.optString("node", "").orEmpty()
                            if (node.isNotBlank()) onProgress("Done: ${nodeLabel(workflowMode, node) ?: node}", null)
                        }
                        "status" -> {
                            // Queue heartbeat messages arrive frequently. Keep the visible
                            // progress focused on the latest executing/progress event.
                        }
                    }
                }
            }
        )

        try {
            onProgress("Preparing encrypted result channel...", 0.01f)
            registerSecureRequest(client, base, secureGeneration)
            if (imageBytes.isNotEmpty()) {
                onProgress("Encrypting and uploading source image...", 0.03f)
                secureUpload(client, base, secureGeneration, "primary", imageBytes)
            }
            poseImageBytes?.let {
                onProgress("Encrypting and uploading pose image...", 0.07f)
                secureUpload(client, base, secureGeneration, "pose", it)
            }
            maskImageBytes?.let {
                require(supportsTargetMask(modelFamily, workflowMode)) { "This workflow does not support selected-area editing." }
                onProgress("Encrypting selected area...", 0.075f)
                secureUpload(client, base, secureGeneration, "mask", it)
            }
            referenceImageBytes.forEachIndexed { index, bytes ->
                onProgress("Encrypting reference ${index + 1} of ${referenceImageBytes.size}...", 0.08f)
                secureUpload(client, base, secureGeneration, "reference_${index + 1}", bytes)
            }
            onProgress("Submitting workflow...", 0.1f)
            val workflow = buildWorkflow(
                workflowMode = workflowMode,
                modelFamily = modelFamily,
                imageName = SECURE_PRIMARY_PLACEHOLDER,
                poseImageName = poseImageBytes?.let { SECURE_POSE_PLACEHOLDER },
                qwen21ReferenceNames = referenceImageBytes.indices.map { "__comfyapp_secure_reference_${it + 1}__" },
                qwen21ReferenceRoles = qwen21ReferenceRoles,
                qwen21Transparent = qwen21Transparent,
                qwen21Aspect = qwen21Aspect,
            poseWorkflowTemplate = poseWorkflowTemplate,
            qwenWorkflowTemplate = qwenWorkflowTemplate,
            referenceTransferWorkflowTemplate = referenceTransferWorkflowTemplate,
            qwen21CreateTemplate = qwen21CreateTemplate,
            qwen21EditTemplate = qwen21EditTemplate,
                prompt = prompt,
                negative = negative,
                steps = steps,
                cfg = cfg,
                megapixels = megapixels,
                denoise = denoise,
                seed = seed,
                lora1Enabled = lora1Enabled,
                selectedLora1 = selectedLora1,
                lora1Strength = lora1Strength,
                lora2Enabled = lora2Enabled,
                selectedLora2 = selectedLora2,
                lora2Strength = lora2Strength,
                qwenPerformanceProfile = qwenPerformanceProfile,
                qwen21CacheMode = qwen21CacheMode,
                qwenOptionalExtra1Enabled = qwenOptionalExtra1Enabled,
                qwenOptionalSelectedExtra1 = qwenOptionalSelectedExtra1,
                qwenOptionalExtra1Strength = qwenOptionalExtra1Strength,
            qwenOptionalExtra2Enabled = qwenOptionalExtra2Enabled,
            qwenOptionalSelectedExtra2 = qwenOptionalSelectedExtra2,
            qwenOptionalExtra2Strength = qwenOptionalExtra2Strength,
            characterSheetMode = characterSheetMode,
            characterSheetPanels = characterSheetPanels,
            characterSheetQualityPanel = characterSheetQualityPanel,
            characterSheetPanelSize = characterSheetPanelSize,
            poseUseFullReferencePhoto = poseUseFullReferencePhoto,
            qwen21PoseSkeletonEnabled = qwen21PoseSkeletonEnabled,
                expressionCopyHeadDirection = expressionCopyHeadDirection,
                physiqueTransferScope = physiqueTransferScope,
                physiquePromptOverride = physiquePromptOverride,
                qwen21VideoPoseGuide = qwen21VideoPoseGuide,
                sheetDesignerState = sheetDesignerState,
                poseStudioState = poseStudioState
            )
            if (qwen21FrameResolution != null) {
                require(modelFamily == ModelFamily.QwenImage21 &&
                    workflowMode in setOf(WorkflowMode.QwenEdit, WorkflowMode.Qwen21MultiReference,
                        WorkflowMode.Qwen21EditFast, WorkflowMode.Qwen21MultiReferenceFast))
                workflow.getJSONObject("6").getJSONObject("inputs")
                    .put("resolution", if (qwen21FrameResolution == 0) 0 else qwen21FrameResolution.coerceIn(256, 992))
            }
            if (maskImageBytes != null) configureMaskedEditGraph(workflow, modelFamily, workflowMode)
            val secureWorkflow = transformWorkflowForSecureTransport(
                workflow = workflow,
                requestId = secureGeneration.requestId,
                imageSlots = buildMap {
                    if (imageBytes.isNotEmpty()) put(SECURE_PRIMARY_PLACEHOLDER, "primary")
                    if (poseImageBytes != null) put(SECURE_POSE_PLACEHOLDER, "pose")
                    if (maskImageBytes != null) put(SECURE_MASK_PLACEHOLDER, "mask")
                    referenceImageBytes.indices.forEach { put("__comfyapp_secure_reference_${it + 1}__", "reference_${it + 1}") }
                }
            )
            if (shouldAbort()) throw IOException("Generation aborted before submission.")
            if (requestedPromptId != null) {
                onSecurePrepared?.invoke(requestedPromptId, secureGeneration.requestId, secureGeneration.key.copyOf())
                promptSubmitted = true
                preserveSecureRequest = true
            }
            val promptId = postPrompt(client, base, clientId, secureWorkflow, requestedPromptId)
            promptSubmitted = true
            // Once ComfyUI accepts the graph, only explicit Abort may delete encrypted
            // request state. Compose can cancel this coroutine while the app is backgrounded.
            preserveSecureRequest = true
            onPromptId(promptId, secureGeneration.requestId, secureGeneration.key.copyOf())
            onProgress("Queued. Waiting for ComfyUI to start...", null)
            val output = waitForResult(client, base, promptId, shouldAbort)
            onProgress("Downloading result...", 0.95f)
            val resultBytes = downloadSecureResult(client, base, output.info, secureGeneration, repeatableResult)
            val bitmap = decodePreview(resultBytes)
                ?: throw IllegalStateException("Could not decode result image.")
            val originalBitmap = decodePreview(imageBytes.takeIf { it.isNotEmpty() } ?: resultBytes) ?: bitmap
            val id = System.currentTimeMillis()
            val label = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(id))
            completed = true
            GenerateResult(
                id, "Generation", label, resultBytes, bitmap, originalBitmap,
                comfyExecutionMs = output.executionMs,
                totalElapsedMs = (System.currentTimeMillis() - startedAtMs).coerceAtLeast(0L),
                secureToken = if (repeatableResult) output.info.optString("token").ifBlank { output.info.optString("filename") } else null
            )
        } catch (e: ComfyExecutionFailedException) {
            preserveSecureRequest = false
            throw e
        } catch (e: IOException) {
            if (promptSubmitted && shouldAbort()) preserveSecureRequest = true
            if (shouldRetainAcceptedGeneration(promptSubmitted, shouldAbort(), e)) {
                preserveSecureRequest = true
                throw RemoteGenerationPendingException(
                    "Connection to ComfyUI was interrupted after the job was queued.",
                    e
                )
            }
            throw e
        } finally {
            if (!completed && !preserveSecureRequest) {
                runCatching { deleteSecureRequest(client, base, secureGeneration) }
            }
            progressSocket.close(1000, "done")
            secureGeneration.key.fill(0)
        }
    }

    suspend fun recoverResult(
        client: OkHttpClient,
        address: String,
        promptId: String,
        requestId: String,
        transportKey: ByteArray,
        imageBytes: ByteArray,
        startedAtMs: Long? = null,
        repeatableResult: Boolean = false,
        shouldAbort: () -> Boolean = { false },
        onProgress: (String, Float?) -> Unit
    ): GenerateResult = withContext(Dispatchers.IO) {
        val base = normalizeBase(address)
        val secureGeneration = SecureGeneration(requestId, transportKey)
        var completed = false
        var preserveSecureRequest = false
        onProgress("Recovering ComfyUI prompt $promptId", null)
        try {
            val output = waitForResult(client, base, promptId, shouldAbort = shouldAbort)
            onProgress("Downloading recovered result...", 0.95f)
            val resultBytes = downloadSecureResult(client, base, output.info, secureGeneration, repeatableResult)
            val bitmap = decodePreview(resultBytes)
                ?: throw IllegalStateException("Could not decode recovered result.")
            val originalBitmap = decodePreview(imageBytes) ?: bitmap
            val id = System.currentTimeMillis()
            val label = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(id))
            completed = true
            GenerateResult(
                id, "Generation", label, resultBytes, bitmap, originalBitmap,
                comfyExecutionMs = output.executionMs,
                totalElapsedMs = startedAtMs?.let { (System.currentTimeMillis() - it).coerceAtLeast(0L) },
                secureToken = if (repeatableResult) output.info.optString("token").ifBlank { output.info.optString("filename") } else null
            )
        } catch (e: ComfyExecutionFailedException) {
            preserveSecureRequest = false
            throw e
        } catch (e: IOException) {
            preserveSecureRequest = true
            throw RemoteGenerationPendingException(
                "Connection to ComfyUI was interrupted while recovering the queued job.",
                e
            )
        } finally {
            if (!completed && !preserveSecureRequest) {
                runCatching { deleteSecureRequest(client, base, secureGeneration) }
            }
            secureGeneration.key.fill(0)
        }
    }

    suspend fun generateQualityCharacterSheet(
        client: OkHttpClient,
        address: String,
        imageBytes: ByteArray,
        poseImageBytes: ByteArray?,
        qwen21EditTemplate: String,
        qwen21PoseTemplate: String,
        request: GenerationRequest,
        customFilterEnabled: Boolean,
        customFilterPhrases: String,
        onPromptId: (String, String, ByteArray) -> Unit,
        shouldAbort: () -> Boolean,
        onProgress: (String, Float?) -> Unit
    ): List<GenerateResult> {
        require(request.workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21StandardCharacterSheet) {
            "Quality character sheets require a Character Sheet workflow."
        }
        val sharedSeed = request.seed.toLongOrNull()?.toString()
            ?: (System.currentTimeMillis() % 999999999999999L).toString()
        val panels = if (request.characterSheetMode == CharacterSheetMode.Angles) ANGLE_PANELS else request.characterSheetPanels
        require(panels.size == 4) { "Character Sheet requires exactly four panels." }
        val results = ArrayList<GenerateResult>(4)
        panels.forEachIndexed { index, panel ->
            if (shouldAbort()) throw IOException("Generation aborted.")
            val panelNumber = index + 1
            val generated = generate(
                client = client,
                address = address,
                imageBytes = imageBytes,
                poseImageBytes = poseImageBytes,
                workflowMode = request.workflowMode,
                modelFamily = request.modelFamily,
                poseWorkflowTemplate = "",
                qwenWorkflowTemplate = "",
                referenceTransferWorkflowTemplate = qwen21PoseTemplate,
                qwen21EditTemplate = qwen21EditTemplate,
                prompt = request.prompt,
                negative = request.negative,
                steps = request.steps,
                cfg = request.cfg,
                megapixels = request.megapixels,
                denoise = request.denoise,
                seed = sharedSeed,
                lora1Enabled = false,
                selectedLora1 = "",
                lora1Strength = 0f,
                lora2Enabled = false,
                selectedLora2 = "",
                lora2Strength = 0f,
                qwenPerformanceProfile = request.qwenPerformanceProfile,
                qwen21CacheMode = request.qwen21CacheMode,
                qwenOptionalExtra1Enabled = request.qwenOptionalExtra1Enabled,
                qwenOptionalSelectedExtra1 = request.qwenOptionalSelectedExtra1,
                qwenOptionalExtra1Strength = request.qwenOptionalExtra1Strength,
                qwenOptionalExtra2Enabled = request.qwenOptionalExtra2Enabled,
                qwenOptionalSelectedExtra2 = request.qwenOptionalSelectedExtra2,
                qwenOptionalExtra2Strength = request.qwenOptionalExtra2Strength,
                characterSheetMode = request.characterSheetMode,
                characterSheetPanels = panels,
                characterSheetQualityPanel = panel,
                characterSheetPanelSize = request.characterSheetPanelSize,
                customFilterEnabled = customFilterEnabled,
                customFilterPhrases = customFilterPhrases,
                onPromptId = onPromptId,
                shouldAbort = shouldAbort,
                onProgress = { text, progress ->
                    val overall = progress?.let { (index + it.coerceIn(0f, 1f)) / 4f } ?: index / 4f
                    onProgress("Panel $panelNumber of 4 - $text", overall)
                }
            )
            results += generated
        }
        onProgress("All four images complete", 1f)
        return results.mapIndexed { index, generated ->
            generated.copy(
                id = System.currentTimeMillis() + index,
                title = "Character Sheet - ${request.characterSheetMode.label} ${index + 1} of 4"
            )
        }
    }

    suspend fun generateHumanCreatorPack(
        client: OkHttpClient,
        address: String,
        imageBytes: ByteArray,
        backImageBytes: ByteArray,
        qwen21EditTemplate: String,
        qwen21PoseTemplate: String,
        request: GenerationRequest,
        customFilterEnabled: Boolean,
        customFilterPhrases: String,
        onPromptId: (String, String, ByteArray) -> Unit,
        shouldAbort: () -> Boolean,
        onProgress: (String, Float?) -> Unit
    ): List<GenerateResult> {
        require(request.workflowMode.isQwenStandardHumanCreator()) {
            "Human Creator Pack requires the Human Creator workflow."
        }
        val sharedSeed = request.seed.toLongOrNull()?.toString()
            ?: (System.currentTimeMillis() % 999999999999999L).toString()
        val packId = UUID.randomUUID().toString()
        val packName = request.humanCreatorName.trim().ifBlank { "Human Creator" }
        val results = ArrayList<GenerateResult>(HUMAN_CREATOR_VIEW_PANELS.size)
        HUMAN_CREATOR_VIEW_PANELS.forEachIndexed { index, panel ->
            if (shouldAbort()) throw IOException("Generation aborted.")
            val viewNumber = index + 1
            val useBackCanvas = humanCreatorUsesBackCanvas(panel)
            val generated = generate(
                client = client,
                address = address,
                imageBytes = if (useBackCanvas) backImageBytes else imageBytes,
                poseImageBytes = if (useBackCanvas) imageBytes else backImageBytes,
                workflowMode = request.workflowMode,
                modelFamily = request.modelFamily,
                poseWorkflowTemplate = "",
                qwenWorkflowTemplate = "",
                referenceTransferWorkflowTemplate = qwen21PoseTemplate,
                qwen21EditTemplate = qwen21EditTemplate,
                prompt = buildHumanCreatorPanelPrompt(
                    request.humanCreatorName,
                    panel,
                    request.prompt,
                    useQwen21Tags = request.modelFamily == ModelFamily.QwenImage21
                ),
                negative = request.negative,
                steps = request.steps,
                cfg = request.cfg,
                megapixels = request.megapixels,
                denoise = request.denoise,
                seed = sharedSeed,
                lora1Enabled = false,
                selectedLora1 = "",
                lora1Strength = 0f,
                lora2Enabled = false,
                selectedLora2 = "",
                lora2Strength = 0f,
                qwenPerformanceProfile = request.qwenPerformanceProfile,
                qwen21CacheMode = request.qwen21CacheMode,
                qwenOptionalExtra1Enabled = false,
                qwenOptionalSelectedExtra1 = "",
                qwenOptionalExtra1Strength = 0f,
                qwenOptionalExtra2Enabled = false,
                qwenOptionalSelectedExtra2 = "",
                qwenOptionalExtra2Strength = 0f,
                characterSheetMode = CharacterSheetMode.Angles,
                characterSheetPanels = HUMAN_CREATOR_VIEW_PANELS,
                characterSheetQualityPanel = panel,
                characterSheetPanelSize = CharacterSheetPanelSize.LowVram,
                customFilterEnabled = customFilterEnabled,
                customFilterPhrases = customFilterPhrases,
                onPromptId = onPromptId,
                shouldAbort = shouldAbort,
                onProgress = { text, progress ->
                    val overall = progress?.let { (index + it.coerceIn(0f, 1f)) / HUMAN_CREATOR_VIEW_PANELS.size } 
                        ?: index.toFloat() / HUMAN_CREATOR_VIEW_PANELS.size
                    onProgress("View $viewNumber of ${HUMAN_CREATOR_VIEW_PANELS.size} - $text", overall)
                }
            )
            results += generated.copy(
                id = System.currentTimeMillis() + index,
                title = "$packName - $panel",
                packId = packId,
                packName = packName,
                panelName = panel
            )
        }
        onProgress("All ${HUMAN_CREATOR_VIEW_PANELS.size} reference views complete", 1f)
        return results
    }

    fun findActivePromptId(client: OkHttpClient, address: String): String? {
        val base = normalizeBase(address)
        val request = Request.Builder().url("$base/queue").get().build()
        return runCatching {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val text = response.body?.string().orEmpty()
                Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")
                    .find(text)
                    ?.value
            }
        }.getOrNull()
    }

    fun promptKnown(client: OkHttpClient, address: String, promptId: String): Boolean {
        val base = normalizeBase(address)
        val history = Request.Builder().url("$base/history/$promptId").get().build()
        client.newCall(history).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Could not inspect ComfyUI history: HTTP ${response.code}")
            if (JSONObject(response.body?.string() ?: "{}").has(promptId)) return true
        }
        val queue = Request.Builder().url("$base/queue").get().build()
        client.newCall(queue).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Could not inspect ComfyUI queue: HTTP ${response.code}")
            val body = JSONObject(response.body?.string() ?: "{}")
            return listOf("queue_running", "queue_pending").any { name ->
                val entries = body.optJSONArray(name) ?: return@any false
                (0 until entries.length()).any { index -> entries.optJSONArray(index)?.optString(1) == promptId }
            }
        }
    }

    private fun secureUpload(
        client: OkHttpClient,
        base: String,
        generation: SecureGeneration,
        slot: String,
        imageBytes: ByteArray
    ) {
        val encrypted = encryptAesGcm(imageBytes, generation.key)
        val request = Request.Builder()
            .url("$base$SECURE_UPLOAD_PATH")
            .header("X-ComfyApp-Request", generation.requestId)
            .header("X-ComfyApp-Slot", slot)
            .header(SECURE_KEY_HEADER, Base64.encodeToString(generation.key, Base64.NO_WRAP))
            .post(encrypted.toRequestBody("application/octet-stream".toMediaType()))
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                val detail = response.body?.string()?.takeIf { it.isNotBlank() }?.let { " $it" }.orEmpty()
                val message = if (response.code == 404) {
                    "Secure upload endpoint unavailable at $SECURE_UPLOAD_PATH (HTTP 404). Restart the ComfyUI instance configured in the app; plaintext upload is disabled.$detail"
                } else {
                    "Secure image upload failed at $SECURE_UPLOAD_PATH: HTTP ${response.code}.$detail"
                }
                throw SecureTransportUnavailableException(message)
            }
        }
    }

    private fun registerSecureRequest(
        client: OkHttpClient,
        base: String,
        generation: SecureGeneration
    ) {
        val request = Request.Builder()
            .url("$base$SECURE_REQUEST_PATH")
            .header("X-ComfyApp-Request", generation.requestId)
            .header(SECURE_KEY_HEADER, Base64.encodeToString(generation.key, Base64.NO_WRAP))
            .post(ByteArray(0).toRequestBody(null))
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                val detail = response.body?.string()?.takeIf { it.isNotBlank() }?.let { " $it" }.orEmpty()
                throw SecureTransportUnavailableException(
                    "Secure request registration failed at $SECURE_REQUEST_PATH: HTTP ${response.code}.$detail"
                )
            }
        }
    }

    private fun postPrompt(client: OkHttpClient, base: String, clientId: String, workflow: JSONObject, requestedPromptId: String? = null): String {
        val payload = JSONObject().put("client_id", clientId).put("prompt", workflow)
        if (requestedPromptId != null) payload.put("prompt_id", requestedPromptId)
        val request = Request.Builder().url("$base/prompt").post(payload.toString().toRequestBody(jsonMedia)).build()
        client.newCall(request).execute().use { response ->
            val text = response.body?.string() ?: ""
            if (!response.isSuccessful) throw IOException("Prompt submission failed at /prompt: HTTP ${response.code} $text")
            val promptId = JSONObject(text).optString("prompt_id")
            if (promptId.isBlank()) throw IOException("ComfyUI rejected the workflow: $text")
            return promptId
        }
    }

    private fun waitForResult(
        client: OkHttpClient,
        base: String,
        promptId: String,
        shouldAbort: () -> Boolean,
        onProgress: (String, Float?) -> Unit = { _, _ -> }
    ): ComfyOutput {
        val started = System.currentTimeMillis()
        while (System.currentTimeMillis() - started < MAX_GENERATION_WAIT_MS) {
            if (shouldAbort()) throw IOException("Generation aborted.")
            val request = Request.Builder().url("$base/history/$promptId").get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("History failed: HTTP ${response.code}")
                val history = JSONObject(response.body?.string() ?: "{}")
                val item = history.optJSONObject(promptId)
                if (item?.optJSONObject("status")?.optString("status_str") == "error") {
                    throw ComfyExecutionFailedException("ComfyUI stopped this generation. Check the ComfyUI console for the node error.")
                }
                val executionMs = historyExecutionDuration(item?.optJSONObject("status"))
                val outputs = item?.optJSONObject("outputs")
                if (outputs != null) {
                    for (key in outputs.keys()) {
                        val images = outputs.getJSONObject(key).optJSONArray("images")
                        if (images != null && images.length() > 0) return ComfyOutput(images.getJSONObject(0), executionMs)
                        val videos = outputs.getJSONObject(key).optJSONArray("videos")
                        if (videos != null && videos.length() > 0) return ComfyOutput(videos.getJSONObject(0), executionMs)
                    }
                }
            }
            onProgress("Waiting for ComfyUI output...", null)
            Thread.sleep(1500)
        }
        throw IOException("Timed out waiting for ComfyUI.")
    }

    private fun downloadSecureResult(
        client: OkHttpClient,
        base: String,
        info: JSONObject,
        generation: SecureGeneration,
        repeatable: Boolean = false
    ): ByteArray {
        if (info.optString("type") != "comfyapp_secure") {
            throw SecureTransportUnavailableException(
                "ComfyUI returned a non-secure result. The app refuses plaintext /view output."
            )
        }
        val resultRequestId = info.optString("request_id", generation.requestId)
        val token = info.optString("token").ifBlank { info.optString("filename") }
        if (resultRequestId != generation.requestId || token.isBlank()) {
            throw IOException("Secure result metadata is incomplete or belongs to another request.")
        }
        val route = if (repeatable) "$SECURE_RESULT_PATH/peek" else SECURE_RESULT_PATH
        val url = "$base$route?request_id=${Uri.encode(resultRequestId)}&token=${Uri.encode(token)}"
        val request = Request.Builder()
            .url(url)
            .header("X-ComfyApp-Request", generation.requestId)
            .header(SECURE_KEY_HEADER, Base64.encodeToString(generation.key, Base64.NO_WRAP))
            .get()
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                val detail = response.body?.string()?.takeIf { it.isNotBlank() }?.let { " $it" }.orEmpty()
                throw IOException("Secure result download failed at $SECURE_RESULT_PATH: HTTP ${response.code}.$detail")
            }
            val encrypted = response.body?.bytes() ?: throw IOException("Empty secure image response.")
            return decryptAesGcm(encrypted, generation.key)
        }
    }

    private fun deleteSecureRequest(client: OkHttpClient, base: String, generation: SecureGeneration) {
        val request = Request.Builder()
            .url("$base$SECURE_REQUEST_PATH/${Uri.encode(generation.requestId)}")
            .header("X-ComfyApp-Request", generation.requestId)
            .header(SECURE_KEY_HEADER, Base64.encodeToString(generation.key, Base64.NO_WRAP))
            .delete()
            .build()
        client.newCall(request).execute().use { }
    }

    suspend fun discardSecureVideoChild(client: OkHttpClient, address: String, requestId: String, key: ByteArray) =
        withContext(Dispatchers.IO) {
            deleteSecureRequest(client, normalizeBase(address), SecureGeneration(requestId, key))
        }

    suspend fun acknowledgeSecureVideoFrame(client: OkHttpClient, address: String, requestId: String, token: String, key: ByteArray) =
        withContext(Dispatchers.IO) {
            val url = "${normalizeBase(address)}$SECURE_RESULT_PATH/ack?request_id=${Uri.encode(requestId)}&token=${Uri.encode(token)}"
            val request = Request.Builder().url(url)
                .header("X-ComfyApp-Request", requestId)
                .header(SECURE_KEY_HEADER, Base64.encodeToString(key, Base64.NO_WRAP))
                .post(ByteArray(0).toRequestBody(null)).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("Could not acknowledge video frame: HTTP ${response.code}")
            }
        }

    private fun buildWorkflow(
        workflowMode: WorkflowMode,
        modelFamily: ModelFamily,
        imageName: String,
        poseImageName: String?,
        poseWorkflowTemplate: String,
        qwenWorkflowTemplate: String,
        referenceTransferWorkflowTemplate: String,
        qwen21CreateTemplate: String,
        qwen21EditTemplate: String,
        qwen21ReferenceNames: List<String>,
        qwen21ReferenceRoles: List<String>,
        qwen21Transparent: Boolean,
        qwen21Aspect: Qwen21Aspect,
        prompt: String,
        negative: String,
        steps: Int,
        cfg: Float,
        megapixels: Float,
        denoise: Float,
        seed: String,
        lora1Enabled: Boolean,
        selectedLora1: String,
        lora1Strength: Float,
        lora2Enabled: Boolean,
        selectedLora2: String,
        lora2Strength: Float,
        qwenPerformanceProfile: QwenPerformanceProfile,
        qwen21CacheMode: Qwen21CacheMode,
        qwenOptionalExtra1Enabled: Boolean,
        qwenOptionalSelectedExtra1: String,
        qwenOptionalExtra1Strength: Float,
        qwenOptionalExtra2Enabled: Boolean,
        qwenOptionalSelectedExtra2: String,
        qwenOptionalExtra2Strength: Float,
        characterSheetMode: CharacterSheetMode,
        characterSheetPanels: List<String>,
        characterSheetQualityPanel: String?,
        characterSheetPanelSize: CharacterSheetPanelSize,
        poseUseFullReferencePhoto: Boolean,
        qwen21PoseSkeletonEnabled: Boolean,
        expressionCopyHeadDirection: Boolean,
        physiqueTransferScope: PhysiqueTransferScope,
        physiquePromptOverride: String,
        qwen21VideoPoseGuide: Boolean,
        sheetDesignerState: String,
        poseStudioState: String
    ): JSONObject {
        if (modelFamily == ModelFamily.QwenImage21) {
            if (workflowMode.isQwenSheetDesigner()) {
                require(sheetDesignerState.isNotBlank()) { "Character sheet settings are missing." }
                val graph = buildQwenSheetDesignerGraph(
                    stateJson = sheetDesignerState,
                    referenceCount = qwen21ReferenceNames.size,
                    seed = seed.toLongOrNull() ?: System.currentTimeMillis(),
                    unetName = "qwen_image_2.1_int8_convrot.safetensors",
                    encoderName = "qwen3vl_8b_w4a8.safetensors",
                    steps = if (workflowMode.isQwen21Fast()) 8 else qwenPerformanceProfile.effectiveSteps(modelFamily, steps),
                    cfg = qwenPerformanceProfile.effectiveCfg(cfg).toDouble(),
                    cacheDevice = qwen21CacheMode.device,
                    cacheDtype = qwen21CacheMode.dtype,
                    legacyV12 = workflowMode.qwen21OriginalMode() == WorkflowMode.Qwen21SheetDesignerV12
                )
                applyQwen21OptionalLoras(graph, qwenOptionalExtra1Enabled, qwenOptionalSelectedExtra1,
                    qwenOptionalExtra1Strength, qwenOptionalExtra2Enabled, qwenOptionalSelectedExtra2,
                    qwenOptionalExtra2Strength)
                applyQwenSheetDesignerPruna(graph, enabled = workflowMode.isQwen21Fast() || qwenPerformanceProfile == QwenPerformanceProfile.Fast)
                validateQwen21OptionalLoraSelection(graph, qwenOptionalExtra1Enabled, qwenOptionalExtra2Enabled)
                validateQwen21GraphModel(graph)
                return graph
            }
            if (workflowMode.isQwen21PoseStudio()) {
                val graph = buildQwenPoseStudioGraph(
                    poseJson = poseStudioState,
                    steps = if (workflowMode.isQwen21Fast()) 8 else qwenPerformanceProfile.effectiveSteps(modelFamily, steps),
                    cfg = qwenPerformanceProfile.effectiveCfg(cfg).toDouble(),
                    seed = seed.toLongOrNull() ?: System.currentTimeMillis(),
                    width = qwen21Aspect.width,
                    height = qwen21Aspect.height,
                    extraPrompt = prompt,
                    cacheDevice = qwen21CacheMode.device,
                    cacheDtype = qwen21CacheMode.dtype
                )
                applyQwen21OptionalLoras(graph, qwenOptionalExtra1Enabled, qwenOptionalSelectedExtra1,
                    qwenOptionalExtra1Strength, qwenOptionalExtra2Enabled, qwenOptionalSelectedExtra2,
                    qwenOptionalExtra2Strength)
                applyQwenPoseStudioPruna(graph, enabled = workflowMode.isQwen21Fast() || qwenPerformanceProfile == QwenPerformanceProfile.Fast)
                validateQwen21OptionalLoraSelection(graph, qwenOptionalExtra1Enabled, qwenOptionalExtra2Enabled)
                validateQwen21GraphModel(graph)
                return graph
            }
            val qwenMode = workflowMode.qwen21OriginalMode()
            val qwenGraphMode = workflowMode.qwen21GraphMode()
            val graph = buildQwen21Workflow(
                 template = when (qwenGraphMode) {
                    WorkflowMode.Qwen21StandardCreate, WorkflowMode.Qwen21TurboCreate, WorkflowMode.Qwen21TurboQ8Create -> qwen21CreateTemplate
                    WorkflowMode.QwenEdit, WorkflowMode.Qwen21MultiReference,
                    WorkflowMode.Qwen21TurboEdit, WorkflowMode.Qwen21TurboQ8Edit,
                    WorkflowMode.Qwen21TurboMultiReference, WorkflowMode.Qwen21TurboQ8MultiReference,
                    WorkflowMode.Qwen21StandardCharacterSheet, WorkflowMode.Qwen21StandardHumanCreator,
                    WorkflowMode.Qwen21Pruna8Step -> qwen21EditTemplate
                    else -> referenceTransferWorkflowTemplate
                },
                mode = qwenGraphMode,
                imageName = imageName,
                referenceImageName = poseImageName,
                prompt = when {
                    workflowMode == WorkflowMode.Qwen21PoseFast -> buildQwen21PrunaPoseReplacementPrompt(prompt, qwen21PoseSkeletonEnabled)
                    workflowMode == WorkflowMode.Qwen21CharacterReplacementFast -> buildQwen21CharacterReplacementPrompt(prompt)
                    qwenMode == WorkflowMode.Qwen21StandardPoseTransfer -> buildQwenPoseTransferPrompt(prompt, poseUseFullReferencePhoto, useQwen21Tags = true)
                    qwenMode == WorkflowMode.Qwen21StandardExpressionTransfer -> buildQwenExpressionTransferPrompt(prompt, expressionCopyHeadDirection, useQwen21Tags = true)
                    qwenMode == WorkflowMode.Qwen21StandardPhysiqueTransfer -> buildQwenPhysiqueTransferPrompt(prompt, physiqueTransferScope, physiquePromptOverride, useQwen21Tags = true)
                    qwenMode == WorkflowMode.Qwen21StandardHumanCreator -> prompt
                    qwenMode == WorkflowMode.Qwen21StandardCharacterSheet -> buildCharacterSheetPrompt(characterSheetMode, characterSheetPanels, prompt, poseImageName != null, useQwen21Tags = true)
                    qwenMode == WorkflowMode.QwenEdit || qwenMode == WorkflowMode.Qwen21TurboEdit -> buildCanvasEditPrompt(prompt)
                    else -> prompt
                },
                negative = negative,
                seed = seed,
                referenceImageNames = qwen21ReferenceNames,
                referenceRoles = qwen21ReferenceRoles,
                videoPoseGuide = qwen21VideoPoseGuide,
                poseUseFullReferencePhoto = poseUseFullReferencePhoto,
                prunaPoseReplacement = workflowMode == WorkflowMode.Qwen21PoseFast,
                poseSkeletonEnabled = qwen21PoseSkeletonEnabled,
                transparent = qwen21Transparent && qwenMode == WorkflowMode.Qwen21StandardCreate,
                aspect = qwen21Aspect,
                steps = if (workflowMode.isQwen21Fast() || workflowMode.isQwen21Turbo()) 8 else qwenPerformanceProfile.effectiveSteps(modelFamily, steps),
                cfg = if (workflowMode.isQwen21Turbo()) 1f else qwenPerformanceProfile.effectiveCfg(cfg),
                cacheMode = qwen21CacheMode,
                extra1Enabled = qwenOptionalExtra1Enabled,
                selectedExtra1 = qwenOptionalSelectedExtra1,
                extra1Strength = qwenOptionalExtra1Strength,
                extra2Enabled = qwenOptionalExtra2Enabled,
                selectedExtra2 = qwenOptionalSelectedExtra2,
                extra2Strength = qwenOptionalExtra2Strength
            )
            val submittedGraph = when {
                workflowMode.isQwen21Fast() -> applyQwen21FastAcceleration(graph, alreadyPruna = qwenMode == WorkflowMode.Qwen21Pruna8Step)
                workflowMode.isQwen21Turbo() -> applyQwen21TurboGguf(
                    graph,
                    if (workflowMode.isQwen21TurboQ8()) QWEN21_TURBO_Q8_GGUF else QWEN21_TURBO_GGUF,
                    firstEnabled = qwenOptionalExtra1Enabled,
                    firstName = qwenOptionalSelectedExtra1,
                    firstStrength = qwenOptionalExtra1Strength,
                    secondEnabled = qwenOptionalExtra2Enabled,
                    secondName = qwenOptionalSelectedExtra2,
                    secondStrength = qwenOptionalExtra2Strength
                )
                else -> graph
            }
            if (workflowMode == WorkflowMode.Qwen21CharacterReplacementFast) {
                applyQwen21BodySwapLora(submittedGraph)
            }
            validateQwen21OptionalLoraSelection(submittedGraph, qwenOptionalExtra1Enabled, qwenOptionalExtra2Enabled)
            if (workflowMode.isQwen21Turbo()) validateQwen21TurboGraph(
                submittedGraph,
                if (workflowMode.isQwen21TurboQ8()) QWEN21_TURBO_Q8_GGUF else QWEN21_TURBO_GGUF
            )
            else validateQwen21GraphModel(submittedGraph)
            return submittedGraph
        }
        return when (workflowMode) {
            WorkflowMode.FluxEdit -> buildFluxEditWorkflow(
                imageName,
                prompt,
                negative,
                steps,
                cfg,
                megapixels,
                seed,
                lora1Enabled,
                selectedLora1,
                lora1Strength,
                lora2Enabled,
                selectedLora2,
                lora2Strength
            )
            WorkflowMode.PoseTransfer -> buildPoseTransferWorkflow(
                template = poseWorkflowTemplate,
                characterImageName = imageName,
                poseImageName = poseImageName ?: throw IllegalArgumentException("Choose a target pose image."),
                prompt = prompt,
                negative = negative,
                steps = steps,
                cfg = cfg,
                megapixels = megapixels,
                seed = seed,
                lora1Enabled = lora1Enabled,
                selectedLora1 = selectedLora1,
                lora1Strength = lora1Strength,
                lora2Enabled = lora2Enabled,
                selectedLora2 = selectedLora2,
                lora2Strength = lora2Strength
            )
            WorkflowMode.QwenEdit -> buildQwenEditWorkflow(
                template = qwenWorkflowTemplate,
                imageName = imageName,
                prompt = prompt,
                steps = steps,
                cfg = cfg,
                denoise = denoise,
                seed = seed
            )
            WorkflowMode.Qwen21StandardCreate,
            WorkflowMode.Qwen21StandardCharacterSheet,
            WorkflowMode.Qwen21StandardHumanCreator,
            WorkflowMode.Qwen21StandardPoseTransfer,
            WorkflowMode.Qwen21StandardExpressionTransfer,
            WorkflowMode.Qwen21StandardPhysiqueTransfer ->
                throw IllegalArgumentException("Qwen Image 2.1 workflows require the Qwen Image 2.1 model family.")
            WorkflowMode.VideoPersonReplace -> throw IllegalArgumentException("Video workflows use the encrypted video graph.")
            WorkflowMode.Qwen21VideoEdit -> throw IllegalArgumentException("Qwen video frames use the Qwen 2.1 Fast edit graph.")
            WorkflowMode.Qwen21MultiReference -> throw IllegalArgumentException("Qwen 2.1 Multi-reference requires the Qwen Image 2.1 model family.")
            WorkflowMode.Qwen21Pruna8Step -> throw IllegalArgumentException("Qwen 2.1 Pruna requires the Qwen Image 2.1 model family.")
            WorkflowMode.Qwen21TurboCreate, WorkflowMode.Qwen21TurboEdit, WorkflowMode.Qwen21TurboMultiReference,
            WorkflowMode.Qwen21TurboQ8Create, WorkflowMode.Qwen21TurboQ8Edit, WorkflowMode.Qwen21TurboQ8MultiReference,
            WorkflowMode.Qwen21CreateFast, WorkflowMode.Qwen21EditFast, WorkflowMode.Qwen21PoseFast,
            WorkflowMode.Qwen21CharacterReplacementFast, WorkflowMode.Qwen21MultiReferenceFast, WorkflowMode.Qwen21CharacterSheetFast,
            WorkflowMode.Qwen21ExpressionFast, WorkflowMode.Qwen21PhysiqueFast,
            WorkflowMode.Qwen21HumanCreatorFast, WorkflowMode.Qwen21Pruna8StepFast ->
                throw IllegalArgumentException("Qwen Image 2.1 Fast workflows require the Qwen Image 2.1 model family.")
            WorkflowMode.Qwen21SheetDesignerV13, WorkflowMode.Qwen21SheetDesignerV12, WorkflowMode.Qwen21PoseStudio ->
                throw IllegalArgumentException("Qwen Image 2.1 designer and pose workflows require the Qwen Image 2.1 model family.")
            WorkflowMode.Qwen21SheetDesignerV13Fast, WorkflowMode.Qwen21SheetDesignerV12Fast, WorkflowMode.Qwen21PoseStudioFast ->
                throw IllegalArgumentException("Qwen Image 2.1 Fast designer and pose workflows require the Qwen Image 2.1 model family.")
        }
    }

    private fun buildQwen21Workflow(
        template: String,
        mode: WorkflowMode,
        imageName: String,
        referenceImageName: String?,
        prompt: String,
        negative: String,
        seed: String,
        referenceImageNames: List<String>,
        referenceRoles: List<String>,
        videoPoseGuide: Boolean,
        poseUseFullReferencePhoto: Boolean,
        prunaPoseReplacement: Boolean,
        poseSkeletonEnabled: Boolean,
        transparent: Boolean,
        aspect: Qwen21Aspect,
        steps: Int,
        cfg: Float,
        cacheMode: Qwen21CacheMode,
        extra1Enabled: Boolean,
        selectedExtra1: String,
        extra1Strength: Float,
        extra2Enabled: Boolean,
        selectedExtra2: String,
        extra2Strength: Float
    ): JSONObject {
        require(template.isNotBlank()) { "Qwen Image 2.1 workflow asset is missing." }
        if (mode == WorkflowMode.Qwen21Pruna8Step) {
            return buildQwen21PrunaWorkflow(template, imageName, prompt, seed, cacheMode)
        }
        val workflow = JSONObject(template)
        val isCreate = mode.isQwen21Create()
        val usesEditGraph = mode == WorkflowMode.QwenEdit || mode.isQwen21MultiReference() ||
            mode == WorkflowMode.Qwen21TurboEdit || mode == WorkflowMode.Qwen21StandardCharacterSheet || mode == WorkflowMode.Qwen21StandardHumanCreator
        val promptNode = if (isCreate) "4" else if (usesEditGraph) "6" else "8"
        val samplerNode = if (isCreate) "7" else if (usesEditGraph) "8" else "10"
        if (!isCreate) workflow.getJSONObject("1").getJSONObject("inputs").put("image", imageName)
        workflow.getJSONObject(samplerNode).getJSONObject("inputs").apply {
            put("seed", seed.toLongOrNull() ?: (System.currentTimeMillis() % 999999999999999L))
            put("steps", steps.coerceIn(1, 40))
            put("cfg", cfg.coerceIn(1f, 12f).toDouble())
            put("sampler_name", "euler")
            put("scheduler", "simple")
        }
        val finalPrompt = buildString {
            append(prompt)
            if (transparent && isCreate) append("\nReturn the subject on a genuinely transparent background with a clean alpha channel.")
        }
        workflow.getJSONObject(promptNode).getJSONObject("inputs").apply {
            put("prompt", finalPrompt)
            put("negative_prompt", negative)
            put("resolution", maxOf(aspect.width, aspect.height))
        }
        if (isCreate) {
            workflow.getJSONObject("6").getJSONObject("inputs").put("width", aspect.width).put("height", aspect.height)
        } else if (mode.isQwen21MultiReference()) {
            configureQwen21MultiReferenceGraph(workflow, promptNode, referenceImageNames, referenceRoles, finalPrompt)
            if (videoPoseGuide) {
                require(referenceImageNames.size == 1) { "Video pose guidance requires one character reference." }
                val poseNode = "90"
                workflow.put(poseNode, JSONObject().put("class_type", "DWPreprocessor").put("inputs", JSONObject()
                    .put("image", JSONArray().put("1").put(0))
                    .put("detect_hand", "enable").put("detect_body", "enable").put("detect_face", "disable")
                    .put("resolution", 512).put("bbox_detector", "yolox_l.onnx")
                    .put("pose_estimator", "dw-ll_ucoco_384.onnx").put("scale_stick_for_xinsr_cn", "disable")))
                workflow.getJSONObject(promptNode).getJSONObject("inputs")
                    .put("images.image_3", JSONArray().put(poseNode).put(0))
                workflow.getJSONObject(promptNode).getJSONObject("inputs").put("resolution", 0)
            }
        } else if (mode != WorkflowMode.QwenEdit && mode != WorkflowMode.Qwen21TurboEdit) {
            val reference = referenceImageName
            if (reference == null && mode != WorkflowMode.Qwen21StandardCharacterSheet) {
                throw IllegalArgumentException(mode.missingSecondaryImageMessage())
            }
            if (reference != null && usesEditGraph) {
                workflow.put("12", JSONObject().put("class_type", "LoadImage").put("inputs", JSONObject().put("image", reference)))
                workflow.put("13", JSONObject().put("class_type", "JoinImageWithAlpha").put("inputs", JSONObject()
                    .put("image", JSONArray().put("12").put(0)).put("alpha", JSONArray().put("12").put(1))))
                workflow.getJSONObject(promptNode).getJSONObject("inputs").put("images.image_2", JSONArray().put("13").put(0))
            } else if (reference != null) {
                if (prunaPoseReplacement) {
                    configureQwen21PrunaPoseReplacementGraph(workflow, imageName, reference, poseSkeletonEnabled)
                } else if (mode == WorkflowMode.Qwen21CharacterReplacementFast) {
                    configureQwen21CharacterReplacementGraph(workflow, imageName, reference)
                } else {
                    workflow.getJSONObject("2").getJSONObject("inputs").put("image", reference)
                }
                if (!prunaPoseReplacement && mode != WorkflowMode.Qwen21CharacterReplacementFast) {
                    if (mode == WorkflowMode.Qwen21StandardPoseTransfer) {
                        configureQwen21PoseReference(workflow, poseUseFullReferencePhoto)
                    } else {
                        workflow.put("13", JSONObject().put("class_type", "JoinImageWithAlpha").put("inputs", JSONObject()
                            .put("image", JSONArray().put("2").put(0)).put("alpha", JSONArray().put("2").put(1))))
                        workflow.getJSONObject(promptNode).getJSONObject("inputs").put("images.image_2", JSONArray().put("13").put(0))
                        workflow.remove("3")
                    }
                }
            }
        }
        val cacheNodes = mutableListOf<JSONObject>()
        val nodeIds = workflow.keys()
        while (nodeIds.hasNext()) {
            val node = workflow.optJSONObject(nodeIds.next()) ?: continue
            if (node.optString("class_type") == "QwenImage21Cache") {
                node.getJSONObject("inputs").apply {
                    put("device", cacheMode.device)
                    put("dtype", cacheMode.dtype)
                }
                cacheNodes += node
            }
        }
        require(cacheNodes.size == 1) { "Qwen Image 2.1 workflow must contain one native cache node." }
        if (!mode.isQwen21Turbo()) {
            applyQwen21OptionalLoras(workflow, extra1Enabled, selectedExtra1, extra1Strength,
                extra2Enabled, selectedExtra2, extra2Strength)
        }
        return workflow
    }

    private fun buildQwen21PrunaWorkflow(
        template: String,
        imageName: String,
        prompt: String,
        seed: String,
        cacheMode: Qwen21CacheMode
    ): JSONObject {
        val workflow = JSONObject(template)
        workflow.getJSONObject("1").getJSONObject("inputs").put("image", imageName)
        workflow.getJSONObject("6").getJSONObject("inputs").apply {
            put("prompt", prompt)
            put("negative_prompt", "")
            put("resolution", 992)
        }
        workflow.getJSONObject("11").getJSONObject("inputs").apply {
            put("lora_name", QWEN21_PRUNA_8STEP_LORA)
            put("strength_model", 1.0)
        }
        workflow.getJSONObject("7").getJSONObject("inputs").apply {
            put("device", cacheMode.device)
            put("dtype", cacheMode.dtype)
        }
        workflow.getJSONObject("12").getJSONObject("inputs").put("sampler_name", "euler")
        workflow.getJSONObject("13").getJSONObject("inputs").put("sigmas", QWEN21_PRUNA_8STEP_SIGMAS)
        workflow.getJSONObject("8").getJSONObject("inputs").apply {
            put("noise_seed", seed.toLongOrNull() ?: (System.currentTimeMillis() % 999999999999999L))
            put("cfg", 1.0)
        }
        return workflow
    }

    private fun buildFluxEditWorkflow(
        imageName: String,
        prompt: String,
        negative: String,
        steps: Int,
        cfg: Float,
        megapixels: Float,
        seed: String,
        lora1Enabled: Boolean,
        selectedLora1: String,
        lora1Strength: Float,
        lora2Enabled: Boolean,
        selectedLora2: String,
        lora2Strength: Float
    ): JSONObject {
        val workflow = JSONObject(WORKFLOW_TEMPLATE)
        workflow.getJSONObject("9").put("class_type", "PreviewImage")
        workflow.getJSONObject("9").getJSONObject("inputs").remove("filename_prefix")
        workflow.getJSONObject("76").getJSONObject("inputs").put("image", imageName)
        workflow.getJSONObject("75:74").getJSONObject("inputs").put("text", prompt)
        workflow.getJSONObject("75:67").getJSONObject("inputs").put("text", negative)
        workflow.getJSONObject("75:62").getJSONObject("inputs").put("steps", steps.coerceIn(1, 40))
        workflow.getJSONObject("75:63").getJSONObject("inputs").put("cfg", cfg.coerceIn(1f, 12f).toDouble())
        workflow.getJSONObject("75:80").getJSONObject("inputs").put("megapixels", megapixels.coerceIn(0.25f, 2f).toDouble())
        val seedValue = seed.toLongOrNull() ?: (System.currentTimeMillis() % 999999999999999L)
        workflow.getJSONObject("75:73").getJSONObject("inputs").put("noise_seed", seedValue)
        workflow.getJSONObject("75:100").getJSONObject("inputs").put("lora_name", selectedLora1)
        workflow.getJSONObject("75:100").getJSONObject("inputs").put("strength_model", lora1Strength.coerceIn(0f, 1f).toDouble())
        workflow.getJSONObject("75:100").getJSONObject("inputs").put("model", org.json.JSONArray().put("75:70").put(0))

        workflow.getJSONObject("75:104").getJSONObject("inputs").put("lora_name", selectedLora2)
        workflow.getJSONObject("75:104").getJSONObject("inputs").put("strength_model", lora2Strength.coerceIn(0f, 1f).toDouble())
        workflow.getJSONObject("75:104").getJSONObject("inputs").put("model", org.json.JSONArray().put(if (lora1Enabled) "75:100" else "75:70").put(0))

        val finalModelNode = when {
            lora1Enabled && lora2Enabled -> "75:104"
            lora1Enabled -> "75:100"
            lora2Enabled -> "75:104"
            else -> "75:70"
        }
        workflow.getJSONObject("75:63").getJSONObject("inputs").put("model", org.json.JSONArray().put(finalModelNode).put(0))
        return workflow
    }

    private fun buildPoseTransferWorkflow(
        template: String,
        characterImageName: String,
        poseImageName: String,
        prompt: String,
        negative: String,
        steps: Int,
        cfg: Float,
        megapixels: Float,
        seed: String,
        lora1Enabled: Boolean,
        selectedLora1: String,
        lora1Strength: Float,
        lora2Enabled: Boolean,
        selectedLora2: String,
        lora2Strength: Float
    ): JSONObject {
        val workflow = JSONObject(template)
        workflow.getJSONObject("105").getJSONObject("inputs").put("image", characterImageName)
        workflow.getJSONObject("76").getJSONObject("inputs").put("image", poseImageName)
        workflow.getJSONObject("272:74").getJSONObject("inputs").put("text", prompt)
        workflow.getJSONObject("272:87").getJSONObject("inputs").put("text", negative)

        listOf("250:192", "260:201", "272:165").forEach { id ->
            workflow.getJSONObject(id).getJSONObject("inputs").put("steps", steps.coerceIn(1, 40))
        }
        listOf("250:191", "260:156", "272:63").forEach { id ->
            workflow.getJSONObject(id).getJSONObject("inputs").put("cfg", cfg.coerceIn(1f, 12f).toDouble())
        }
        listOf("250:195", "260:204", "272:80", "272:85").forEach { id ->
            workflow.getJSONObject(id).getJSONObject("inputs").put("megapixels", megapixels.coerceIn(0.25f, 2f).toDouble())
        }

        val baseSeed = seed.toLongOrNull() ?: (System.currentTimeMillis() % 999999999999999L)
        listOf("250:187", "260:199", "272:73").forEachIndexed { index, id ->
            workflow.getJSONObject(id).getJSONObject("inputs").put("noise_seed", baseSeed + index)
        }
        listOf("243", "266", "269").forEach { id ->
            configureEasyLoraStack(
                workflow.getJSONObject(id).getJSONObject("inputs"),
                lora1Enabled,
                selectedLora1,
                lora1Strength,
                lora2Enabled,
                selectedLora2,
                lora2Strength
            )
        }
        return workflow
    }

    private fun configureEasyLoraStack(
        inputs: JSONObject,
        lora1Enabled: Boolean,
        selectedLora1: String,
        lora1Strength: Float,
        lora2Enabled: Boolean,
        selectedLora2: String,
        lora2Strength: Float
    ) {
        val enabledCount = listOf(lora1Enabled, lora2Enabled).count { it }
        inputs.put("toggle", enabledCount > 0)
        inputs.put("num_loras", enabledCount.coerceAtLeast(1))
        inputs.put("lora_1_name", if (lora1Enabled) selectedLora1 else if (lora2Enabled) selectedLora2 else "None")
        inputs.put("lora_1_strength", if (lora1Enabled) lora1Strength.toDouble() else if (lora2Enabled) lora2Strength.toDouble() else 0.0)
        inputs.put("lora_1_model_strength", 1.0)
        inputs.put("lora_1_clip_strength", 1.0)
        inputs.put("lora_2_name", if (lora1Enabled && lora2Enabled) selectedLora2 else "None")
        inputs.put("lora_2_strength", if (lora1Enabled && lora2Enabled) lora2Strength.toDouble() else 0.0)
        inputs.put("lora_2_model_strength", 1.0)
        inputs.put("lora_2_clip_strength", 1.0)
    }

    private fun buildQwenEditWorkflow(
        template: String,
        imageName: String,
        prompt: String,
        steps: Int,
        cfg: Float,
        denoise: Float,
        seed: String
    ): JSONObject {
        val workflow = JSONObject(template)
        workflow.getJSONObject("1").getJSONObject("inputs").put("image", imageName)
        workflow.getJSONObject("9").getJSONObject("inputs").put("prompt", buildCanvasEditPrompt(prompt))
        workflow.getJSONObject("5").getJSONObject("inputs").apply {
            put("seed", seed.toLongOrNull() ?: (System.currentTimeMillis() % 999999999999999L))
            put("steps", steps.coerceIn(1, 40))
            put("cfg", cfg.coerceIn(1f, 12f).toDouble())
            put("denoise", denoise.coerceIn(0f, 1f).toDouble())
        }
        return workflow
    }

    private fun buildQwen21StandardCharacterSheetWorkflow(
        template: String,
        imageName: String,
        bodyReferenceImageName: String?,
        additionalDirection: String,
        negative: String,
        sheetMode: CharacterSheetMode,
        panels: List<String>,
        seed: String,
        denoise: Float,
        steps: Int,
        cfg: Float,
        performanceProfile: QwenPerformanceProfile,
        qualityPanel: String?,
        qualityPanelSize: CharacterSheetPanelSize,
        extra1Enabled: Boolean,
        selectedExtra1: String,
        extra1Strength: Float,
        extra2Enabled: Boolean,
        selectedExtra2: String,
        extra2Strength: Float
    ): JSONObject {
        val workflow = JSONObject(template)
        workflow.getJSONObject("13").getJSONObject("inputs").put("image", imageName)
        val conditioningInputs = workflow.getJSONObject("7").getJSONObject("inputs")
        val negativeInputs = workflow.getJSONObject("8").getJSONObject("inputs")
        if (bodyReferenceImageName != null) {
            workflow.getJSONObject("18").getJSONObject("inputs").put("image", bodyReferenceImageName)
            conditioningInputs.put("image2", org.json.JSONArray().put("18").put(0))
            negativeInputs.put("image2", org.json.JSONArray().put("18").put(0))
        } else {
            workflow.remove("18")
            conditioningInputs.remove("image2")
            negativeInputs.remove("image2")
        }
        val qualityMode = qualityPanel != null
        conditioningInputs.put(
            "prompt",
            if (qualityMode) {
                buildQualityCharacterPanelPrompt(sheetMode, qualityPanel.orEmpty(), additionalDirection, bodyReferenceImageName != null)
            } else {
                buildCharacterSheetPrompt(sheetMode, panels, additionalDirection, bodyReferenceImageName != null)
            }
        )
        negativeInputs.put("prompt", negative)
        workflow.getJSONObject("10").getJSONObject("inputs").apply {
            put("seed", seed.toLongOrNull() ?: (System.currentTimeMillis() % 999999999999999L))
            put("steps", performanceProfile.effectiveSteps(ModelFamily.QwenImage21, steps))
            put("cfg", performanceProfile.effectiveCfg(cfg).toDouble())
            put("sampler_name", "euler")
            put("scheduler", "simple")
            put("denoise", denoise.coerceIn(0f, 1f).toDouble())
            put("latent_image", org.json.JSONArray().put("17").put(0))
        }
        workflow.getJSONObject("5").getJSONObject("inputs").put("shift", 3.0)
        workflow.getJSONObject("6").getJSONObject("inputs").put("strength", 1.0)
        workflow.remove("14")
        if (qualityMode) {
            workflow.getJSONObject("17").getJSONObject("inputs").apply {
                put("width", qualityPanelSize.width)
                put("height", qualityPanelSize.height)
            }
        }
        workflow.remove("16")
        workflow.remove("15")
        var finalModelNode = "2"
        listOf(
            Triple(extra1Enabled, selectedExtra1, extra1Strength),
            Triple(extra2Enabled, selectedExtra2, extra2Strength)
        ).forEachIndexed { index, (enabled, name, strength) ->
            val nodeId = (19 + index).toString()
            if (!enabled) {
                workflow.remove(nodeId)
                return@forEachIndexed
            }
            workflow.put(nodeId, JSONObject().apply {
                put("class_type", "LoraLoaderModelOnly")
                put("inputs", JSONObject().apply {
                    put("model", org.json.JSONArray().put(finalModelNode).put(0))
                    put("lora_name", name)
                    put("strength_model", strength.coerceIn(0f, 1f).toDouble())
                })
                put("_meta", JSONObject().put("title", "Optional LoRA ${index + 1}"))
            })
            finalModelNode = nodeId
        }
        workflow.getJSONObject("5").getJSONObject("inputs").put("model", org.json.JSONArray().put(finalModelNode).put(0))
        workflow.getJSONObject("6").getJSONObject("inputs").put("model", org.json.JSONArray().put("5").put(0))
        workflow.getJSONObject("10").getJSONObject("inputs").put("model", org.json.JSONArray().put("6").put(0))
        return workflow
    }

    private fun buildHumanCreatorPackWorkflow(
        template: String,
        imageName: String,
        backReferenceImageName: String,
        additionalDirection: String,
        negative: String,
        seed: String,
        denoise: Float,
        steps: Int,
        cfg: Float,
        performanceProfile: QwenPerformanceProfile,
        panel: String,
        panelSize: CharacterSheetPanelSize,
        extra1Enabled: Boolean,
        selectedExtra1: String,
        extra1Strength: Float,
        extra2Enabled: Boolean,
        selectedExtra2: String,
        extra2Strength: Float
    ): JSONObject {
        val workflow = buildQwen21StandardCharacterSheetWorkflow(
            template = template,
            imageName = imageName,
            bodyReferenceImageName = backReferenceImageName,
            additionalDirection = additionalDirection,
            negative = negative,
            sheetMode = CharacterSheetMode.Angles,
            panels = listOf(panel),
            seed = seed,
            denoise = denoise,
            steps = steps,
            cfg = cfg,
            performanceProfile = performanceProfile,
            qualityPanel = panel,
            qualityPanelSize = panelSize,
            extra1Enabled = extra1Enabled,
            selectedExtra1 = selectedExtra1,
            extra1Strength = extra1Strength,
            extra2Enabled = extra2Enabled,
            selectedExtra2 = selectedExtra2,
            extra2Strength = extra2Strength
        )
        workflow.getJSONObject("7").getJSONObject("inputs").put(
            "prompt",
            additionalDirection
        )
        return workflow
    }

    private fun blockedPrompt(text: String, customFilterEnabled: Boolean, customFilterPhrases: String): String? {
        val lowered = text.lowercase()
        if (customFilterEnabled) {
            val customPhrases = customFilterPhrases
                .lineSequence()
                .map { it.trim().lowercase() }
                .filter { it.isNotBlank() }
                .toList()
            val matched = customPhrases.firstOrNull { lowered.contains(it) }
            if (matched != null) return "Blocked by your filter: $matched"
        }
        return null
    }
}

private data class ImportedImage(val file: File, val preview: Bitmap?)

private fun clearQwenVideoChild(prefs: android.content.SharedPreferences) {
    prefs.edit().remove("qwen_video_child_index").remove("qwen_video_child_prompt")
        .remove("qwen_video_child_request").remove("qwen_video_child_key").commit()
}

internal fun qwenVideoFramePrompt(
    mode: QwenVideoMode, direction: String, hasReference: Boolean, hasAnchor: Boolean,
    hasPrevious: Boolean = false, hasMotionReference: Boolean = false
): String = buildString {
    append("Picture 1 is the current source-video frame and controls pose, expression, outfit, framing, lighting, and background. ")
    if (hasReference) append(if (mode == QwenVideoMode.ReplacePerson)
        "Picture 2 supplies the replacement person's complete appearance, including face, hair, body, and clothing. Replace the person in Picture 1 while preserving the source frame's pose and scene. "
    else "Picture 2 supplies only the appearance requested by the edit. ")
    if (hasAnchor) {
        val first = if (hasReference) 3 else 2
        append("Picture $first is the approved first edited frame and fixes the edited appearance. ")
        if (hasPrevious) append("The final reference is the immediately previous edited frame for appearance continuity. ")
        if (hasMotionReference) append("The final reference is the motion-aligned previous edit; use only as a continuity cue. ")
        append("Do not copy the anchor or temporal reference's pose, gaze, framing, or background. ")
    }
    if (mode == QwenVideoMode.EditAnything) append("Apply this edit clearly: $direction. ")
    else if (direction.isNotBlank()) append("Additional direction: $direction. ")
    append("Keep all unrequested details of Picture 1 unchanged. Return one edited frame, not a collage.")
}

internal fun qwenVideoPoseGridPrompt(mode: QwenVideoMode, direction: String, hasReference: Boolean): String = buildString {
    append("Edit a 2 by 2 grid of four chronological video frames. Keep the exact panel order: top-left, top-right, bottom-left, bottom-right. Do not merge panels or create a new layout. ")
    append("<image1> is the source-frame grid. In each panel, preserve that frame's body pose, limb placement, head direction, expression, camera view, scene, lighting, and timing. ")
    if (hasReference && mode == QwenVideoMode.ReplacePerson) {
        append("<image2> is the replacement character reference. Replace the visible person in every panel with this character, including their complete visible appearance, face, hair, body, and clothing. ")
        append("<image3> is the pose guide extracted from the corresponding source panels. Follow its matching skeleton and limb positions; the source frames remain authoritative for pose and scene. ")
        append("Do not paste a static cutout, copy the reference photo's standing pose, or leave the original person unchanged. ")
    } else if (hasReference) {
        append("<image2> is an appearance reference for the requested edit only. ")
    }
    if (mode == QwenVideoMode.EditAnything && direction.isNotBlank()) append("Apply this edit to each panel: $direction. ")
    if (mode == QwenVideoMode.ReplacePerson && direction.isNotBlank()) append("Additional direction: $direction. ")
    append("Retain the source grid's panel boundaries and original backgrounds. Return exactly one image with the same dimensions and four distinct edited panels.")
}

private fun validQwenVideoGrid(bytes: ByteArray, width: Int, height: Int): Boolean {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth != width || bounds.outHeight != height) return false
    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, null) ?: return false
    return try { bitmap.width == width && bitmap.height == height } finally { bitmap.recycle() }
}

private fun validQwenVideoGrid(file: File, width: Int, height: Int): Boolean = file.isFile && runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth != width || bounds.outHeight != height) return@runCatching false
    val bitmap = BitmapFactory.decodeFile(file.absolutePath) ?: return@runCatching false
    try { bitmap.width == width && bitmap.height == height } finally { bitmap.recycle() }
}.getOrDefault(false)

private fun decodeQwenVideoGrid(bytes: ByteArray, width: Int, height: Int): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth != width || bounds.outHeight != height) return null
    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, null) ?: return null
    if (bitmap.width == width && bitmap.height == height) return bitmap
    bitmap.recycle()
    return null
}

private fun bitmapPng(bitmap: Bitmap): ByteArray = ByteArrayOutputStream().use { output ->
    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) { "Could not encode video frame." }
    output.toByteArray()
}

private fun validQwenVideoFrame(bytes: ByteArray): Boolean {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth != 640 || bounds.outHeight != 640) return false
    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, null) ?: return false
    val valid = bitmap.width == 640 && bitmap.height == 640 && !bitmap.isRecycled
    bitmap.recycle()
    return valid
}

private fun validQwenVideoFrame(file: File): Boolean = file.isFile && runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth != 640 || bounds.outHeight != 640) return@runCatching false
    val bitmap = BitmapFactory.decodeFile(file.absolutePath) ?: return@runCatching false
    val valid = bitmap.width == 640 && bitmap.height == 640
    bitmap.recycle()
    valid
}.getOrDefault(false)

private fun writeAtomicVideoFrame(target: File, bytes: ByteArray) {
    val atomic = android.util.AtomicFile(target)
    val output = atomic.startWrite()
    try {
        output.write(bytes)
        output.fd.sync()
        atomic.finishWrite(output)
    } catch (error: Throwable) {
        atomic.failWrite(output)
        throw error
    }
}

internal fun qwenVideoContentSize(width: Int, height: Int): Pair<Int, Int> {
    require(width > 0 && height > 0)
    val longSide = maxOf(width, height).toFloat()
    val scale = minOf(1f, 640f / longSide)
    val scaledWidth = ((width * scale).toInt() / 32 * 32).coerceIn(32, 640)
    val scaledHeight = ((height * scale).toInt() / 32 * 32).coerceIn(32, 640)
    return scaledWidth to scaledHeight
}

private fun extractQwenVideoFrame(retriever: MediaMetadataRetriever, startMs: Long, index: Int): Bitmap {
    val timestampUs = (startMs * 1000L) + index * 1_000_000L / 12L
    var original = retriever.getFrameAtTime(timestampUs, MediaMetadataRetriever.OPTION_CLOSEST)
        ?: throw IOException("Could not decode video frame ${index + 1}.")
    val rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
    val metadataWidth = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: original.width
    val metadataHeight = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: original.height
    val expectedWidth = if (rotation % 180 != 0) metadataHeight else metadataWidth
    val expectedHeight = if (rotation % 180 != 0) metadataWidth else metadataHeight
    if (rotation % 180 != 0 && kotlin.math.abs(original.width.toFloat() / original.height -
            expectedWidth.toFloat() / expectedHeight) > 0.02f) {
        val matrix = android.graphics.Matrix().apply { postRotate(rotation.toFloat()) }
        val rotated = Bitmap.createBitmap(original, 0, 0, original.width, original.height, matrix, true)
        original.recycle()
        original = rotated
    }
    val (contentWidth, contentHeight) = qwenVideoContentSize(original.width, original.height)
    val scaled = if (original.width != contentWidth || original.height != contentHeight)
        Bitmap.createScaledBitmap(original, contentWidth, contentHeight, true) else original
    val canvasBitmap = Bitmap.createBitmap(640, 640, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(canvasBitmap)
    canvas.drawColor(android.graphics.Color.BLACK)
    val rect = Rect((640 - contentWidth) / 2, (640 - contentHeight) / 2,
        (640 + contentWidth) / 2, (640 + contentHeight) / 2)
    canvas.drawBitmap(scaled, null, rect, android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG))
    if (scaled !== original) scaled.recycle()
    original.recycle()
    return canvasBitmap
}

private fun qwenVideoSceneCut(before: Bitmap, after: Bitmap): Boolean {
    var largeChanges = 0
    var total = 0
    for (y in 4 until 640 step 24) for (x in 4 until 640 step 24) {
        val a = before.getPixel(x, y)
        val b = after.getPixel(x, y)
        val diff = (kotlin.math.abs(android.graphics.Color.red(a) - android.graphics.Color.red(b)) +
            kotlin.math.abs(android.graphics.Color.green(a) - android.graphics.Color.green(b)) +
            kotlin.math.abs(android.graphics.Color.blue(a) - android.graphics.Color.blue(b))) / 3
        if (diff > 100) largeChanges++
        total++
    }
    return largeChanges > total * 0.65f
}

private data class ImportedVideo(val file: File, val poster: Bitmap?, val durationMs: Long)

private fun Context.loadWorkflowAsset(name: String): String {
    return assets.open(name).bufferedReader(Charsets.UTF_8).use { it.readText() }
}

private fun Context.importGalleryImage(uri: Uri): ImportedImage {
    val importDir = File(filesDir, "comfy_imports").apply { mkdirs() }
    val file = File(importDir, "selected_${System.currentTimeMillis()}.img")
    contentResolver.openInputStream(uri)?.use { input ->
        file.outputStream().use { output ->
            input.copyTo(output)
        }
    } ?: throw IOException("Android could not open that gallery item.")
    if (file.length() <= 0L) {
        file.delete()
        throw IOException("The selected image was empty.")
    }
    return ImportedImage(file = file, preview = decodePreview(file))
}

private fun Context.importGalleryVideo(uri: Uri): ImportedVideo {
    val importDir = File(filesDir, "comfy_videos").apply { mkdirs() }
    val file = File(importDir, "source_${System.currentTimeMillis()}.mp4")
    contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use(input::copyTo) }
        ?: throw IOException("Android could not open that video.")
    val duration = readVideoDurationMs(file)
    if (file.length() <= 0L || duration <= 0L) {
        file.delete()
        throw IOException("The selected video could not be read.")
    }
    return ImportedVideo(file, decodeVideoPoster(file), duration)
}

private fun readVideoDurationMs(file: File): Long = runCatching {
    val retriever = MediaMetadataRetriever()
    try {
        retriever.setDataSource(file.absolutePath)
        retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
    } finally {
        retriever.release()
    }
}.getOrDefault(0L)

private fun decodeVideoPoster(file: File): Bitmap? = runCatching {
    val retriever = MediaMetadataRetriever()
    try {
        retriever.setDataSource(file.absolutePath)
        retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
    } finally {
        retriever.release()
    }
}.getOrNull()

private fun mediaCodecFlags(sampleFlags: Int): Int =
    if (sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC != 0) MediaCodec.BUFFER_FLAG_KEY_FRAME else 0

private fun decodeVideoPoster(bytes: ByteArray): Bitmap? = runCatching {
    val file = File.createTempFile("comfy_video_", ".mp4")
    try {
        file.outputStream().use { it.write(bytes) }
        decodeVideoPoster(file)
    } finally {
        file.delete()
    }
}.getOrNull()

private fun Context.createSilentVideoClip(source: File, startMs: Long, durationMs: Long): File {
    val output = File(cacheDir, "comfy_video_${System.nanoTime()}.mp4")
    val extractor = MediaExtractor()
    var muxer: MediaMuxer? = null
    try {
        extractor.setDataSource(source.absolutePath)
        val track = (0 until extractor.trackCount).firstOrNull { index ->
            extractor.getTrackFormat(index).getString("mime")?.startsWith("video/") == true
        } ?: throw IOException("The selected file has no video track.")
        extractor.selectTrack(track)
        muxer = MediaMuxer(output.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        val outputTrack = muxer.addTrack(extractor.getTrackFormat(track))
        muxer.start()
        extractor.seekTo(startMs * 1000L, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
        val buffer = java.nio.ByteBuffer.allocate(2 * 1024 * 1024)
        val info = android.media.MediaCodec.BufferInfo()
        var firstTimeUs = -1L
        val endUs = startMs * 1000L + durationMs * 1000L
        while (true) {
            val size = extractor.readSampleData(buffer, 0)
            val timeUs = extractor.sampleTime
            if (size < 0 || timeUs > endUs) break
            if (timeUs >= startMs * 1000L) {
                if (firstTimeUs < 0) firstTimeUs = timeUs
                info.set(0, size, timeUs - firstTimeUs, mediaCodecFlags(extractor.sampleFlags))
                muxer.writeSampleData(outputTrack, buffer, info)
            }
            extractor.advance()
        }
        if (firstTimeUs < 0) throw IOException("The selected trim contains no video frames.")
        return output
    } catch (error: Exception) {
        output.delete()
        throw error
    } finally {
        runCatching { muxer?.stop() }
        muxer?.release()
        extractor.release()
    }
}

private fun Context.remuxOriginalAudio(outputVideo: File, source: File, startMs: Long, durationMs: Long,
                                       cancelled: () -> Boolean = { false }) {
    if (!outputVideo.isFile) return
    val temporary = File(outputVideo.parentFile, "${outputVideo.nameWithoutExtension}_audio.mp4")
    val videoExtractor = MediaExtractor()
    val audioExtractor = MediaExtractor()
    var muxer: MediaMuxer? = null
    try {
        videoExtractor.setDataSource(outputVideo.absolutePath)
        audioExtractor.setDataSource(source.absolutePath)
        val videoTrack = (0 until videoExtractor.trackCount).firstOrNull {
            videoExtractor.getTrackFormat(it).getString("mime")?.startsWith("video/") == true
        } ?: return
        val audioTrack = (0 until audioExtractor.trackCount).firstOrNull {
            audioExtractor.getTrackFormat(it).getString("mime")?.startsWith("audio/") == true
        } ?: return
        muxer = MediaMuxer(temporary.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        val outputVideoTrack = muxer.addTrack(videoExtractor.getTrackFormat(videoTrack))
        val outputAudioTrack = muxer.addTrack(audioExtractor.getTrackFormat(audioTrack))
        muxer.start()
        fun copy(extractor: MediaExtractor, inTrack: Int, outTrack: Int, clipStartUs: Long,
                 clipEndUs: Long, timelineOriginUs: Long) {
            extractor.selectTrack(inTrack)
            extractor.seekTo(clipStartUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
            val buffer = java.nio.ByteBuffer.allocate(2 * 1024 * 1024)
            val info = android.media.MediaCodec.BufferInfo()
            while (true) {
                if (cancelled()) throw InterruptedException("Audio restoration cancelled.")
                val size = extractor.readSampleData(buffer, 0)
                val timeUs = extractor.sampleTime
                if (size < 0 || timeUs > clipEndUs) break
                if (timeUs >= clipStartUs) {
                    info.set(0, size, (timeUs - timelineOriginUs).coerceAtLeast(0L), mediaCodecFlags(extractor.sampleFlags))
                    muxer!!.writeSampleData(outTrack, buffer, info)
                }
                extractor.advance()
            }
        }
        copy(videoExtractor, videoTrack, outputVideoTrack, 0L, Long.MAX_VALUE, 0L)
        copy(audioExtractor, audioTrack, outputAudioTrack, startMs * 1000L,
            (startMs + durationMs) * 1000L, startMs * 1000L)
        muxer.stop()
        muxer.release()
        muxer = null
        if (temporary.length() <= 0L) throw IOException("Audio remux produced an empty file.")
        atomicCopyFile(temporary, outputVideo)
    } finally {
        runCatching { muxer?.stop() }
        muxer?.release()
        videoExtractor.release()
        audioExtractor.release()
        if (temporary.exists() && temporary != outputVideo) temporary.delete()
    }
}

private fun atomicCopyFile(source: File, destination: File) {
    require(source.isFile && source.length() > 0L) { "Cannot commit an empty media file." }
    val atomic = android.util.AtomicFile(destination)
    val stream = atomic.startWrite()
    try {
        source.inputStream().use { input -> input.copyTo(stream) }
        stream.fd.sync()
        atomic.finishWrite(stream)
    } catch (error: Throwable) {
        atomic.failWrite(stream)
        throw error
    }
}

private fun atomicWriteBytes(destination: File, bytes: ByteArray) {
    require(bytes.isNotEmpty()) { "Cannot commit an empty result." }
    val atomic = android.util.AtomicFile(destination)
    val stream = atomic.startWrite()
    try {
        stream.write(bytes)
        stream.fd.sync()
        atomic.finishWrite(stream)
    } catch (error: Throwable) {
        atomic.failWrite(stream)
        throw error
    }
}

private fun decodePreview(file: File, maxSize: Int = 1400): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while ((bounds.outWidth / sample) > maxSize || (bounds.outHeight / sample) > maxSize) {
        sample *= 2
    }
    val options = BitmapFactory.Options().apply {
        inSampleSize = sample
    }
    return BitmapFactory.decodeFile(file.absolutePath, options)
}

private fun decodePreview(bytes: ByteArray, maxSize: Int = 1400): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while ((bounds.outWidth / sample) > maxSize || (bounds.outHeight / sample) > maxSize) {
        sample *= 2
    }
    val options = BitmapFactory.Options().apply {
        inSampleSize = sample
    }
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
}

private fun Context.saveHistoryResult(result: GenerateResult, originalBytes: ByteArray): GenerateResult {
    val historyDir = File(filesDir, "comfy_history").apply { mkdirs() }
    val prefs = getSharedPreferences("comfyapp", Context.MODE_PRIVATE)
    val existing = runCatching {
        JSONArray(prefs.getString("history_items", "[]") ?: "[]")
    }.getOrDefault(JSONArray())
    if (!result.comfyPromptId.isNullOrBlank()) {
        for (index in 0 until existing.length()) {
            val item = existing.optJSONObject(index) ?: continue
            if (item.optString("comfyPromptId") != result.comfyPromptId) continue
            val saved = File(item.optString("resultPath"))
            if (saved.isFile) return result.copy(
                historyResultPath = saved.absolutePath,
                historyOriginalPath = item.optString("originalPath").takeIf { File(it).isFile },
                videoPath = if (result.mediaType == GenerationMediaType.Video) saved.absolutePath else null,
                originalVideoPath = item.optString("originalVideoPath").takeIf { it.isNotBlank() && File(it).isFile }
            )
        }
    }
    if (result.mediaType == GenerationMediaType.Video) {
        for (index in 0 until existing.length()) {
            val item = existing.optJSONObject(index) ?: continue
            if (item.optLong("id") == result.id && item.optString("mediaType") == GenerationMediaType.Video.name) {
                val saved = File(item.optString("resultPath"))
                if (saved.isFile) return result.copy(videoPath = saved.absolutePath,
                    originalVideoPath = item.optString("originalVideoPath").takeIf { File(it).isFile },
                    historyResultPath = saved.absolutePath,
                    historyOriginalPath = item.optString("originalPath").takeIf { File(it).isFile })
            }
        }
    }
    // Video result IDs are derived from the persisted parent job so recovery cannot insert duplicates.
    val storageId = if (result.mediaType == GenerationMediaType.Video) result.id.toString()
        else "${result.id}_${UUID.randomUUID()}"
    val resultFile = File(historyDir, "result_${storageId}.${if (result.mediaType == GenerationMediaType.Video) "mp4" else "png"}")
    val originalFile = File(historyDir, "original_${storageId}.img")
    val originalVideoFile = result.originalVideoPath?.let { source -> runCatching {
        val sourceFile = File(source)
        if (!sourceFile.isFile) return@runCatching null
        File(historyDir, "original_video_${storageId}.mp4").also { atomicCopyFile(sourceFile, it) }
    }.getOrNull()
    }
    atomicWriteBytes(resultFile, result.bytes)
    atomicWriteBytes(originalFile, originalBytes)

    val next = JSONArray()
    next.put(
        JSONObject()
            .put("id", result.id)
            .put("title", result.title)
            .put("createdLabel", result.createdLabel)
            .put("resultPath", resultFile.absolutePath)
            .put("originalPath", originalFile.absolutePath)
            .put("packId", result.packId)
            .put("packName", result.packName)
            .put("panelName", result.panelName)
            .put("mediaType", result.mediaType.name)
            .put("durationMs", result.durationMs)
            .put("originalVideoPath", originalVideoFile?.absolutePath)
            .put("videoTrimStartMs", result.videoTrimStartMs)
            .put("engine", result.engine?.name)
            .put("modelFamily", result.modelFamily?.name)
            .put("comfyExecutionMs", result.comfyExecutionMs)
            .put("totalElapsedMs", result.totalElapsedMs)
            .put("promptText", result.promptText)
            .put("workflowLabel", result.workflowLabel)
            .put("modelDetails", result.modelDetails)
            .put("generationSnapshot", result.generationSnapshot)
            .put("comfyPromptId", result.comfyPromptId)
    )
    for (index in 0 until existing.length()) {
        val item = existing.optJSONObject(index) ?: continue
        val storedResult = File(item.optString("resultPath"))
        if (storedResult.exists()) {
            next.put(item)
        }
    }
    check(prefs.edit().putString("history_items", next.toString()).commit()) { "Could not commit the video result to history." }
    return result.copy(
        videoPath = if (result.mediaType == GenerationMediaType.Video) resultFile.absolutePath else null,
        originalVideoPath = originalVideoFile?.absolutePath,
        historyResultPath = resultFile.absolutePath,
        historyOriginalPath = originalFile.absolutePath
    )
}

private fun Context.deleteHistoryResult(result: GenerateResult) {
    val prefs = getSharedPreferences("comfyapp", Context.MODE_PRIVATE)
    val existing = runCatching { JSONArray(prefs.getString("history_items", "[]") ?: "[]") }
        .getOrDefault(JSONArray())
    val remaining = JSONArray()
    for (index in 0 until existing.length()) {
        val item = existing.optJSONObject(index) ?: continue
        if (item.optString("resultPath") != result.historyResultPath) remaining.put(item)
    }
    if (prefs.edit().putString("history_items", remaining.toString()).commit()) {
        result.historyResultPath?.let(::File)?.delete()
        result.historyOriginalPath?.let(::File)?.delete()
        result.originalVideoPath?.let(::File)?.delete()
    }
}

private fun Context.loadHistoryResults(): List<GenerateResult> {
    val prefs = getSharedPreferences("comfyapp", Context.MODE_PRIVATE)
    val items = runCatching {
        JSONArray(prefs.getString("history_items", "[]") ?: "[]")
    }.getOrDefault(JSONArray())
    val loaded = mutableListOf<GenerateResult>()
    for (index in 0 until items.length()) {
        val item = items.optJSONObject(index) ?: continue
        val resultFile = File(item.optString("resultPath"))
        val originalFile = File(item.optString("originalPath"))
        if (!resultFile.exists()) continue
        val mediaType = runCatching { GenerationMediaType.valueOf(item.optString("mediaType", "Image")) }
            .getOrDefault(GenerationMediaType.Image)
        val savedFamily = item.optString("modelFamily").takeIf { it.isNotBlank() }
            ?.let { runCatching { ModelFamily.valueOf(it) }.getOrNull() }
        val placeholder = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
        loaded.add(
            GenerateResult(
                id = item.optLong("id", resultFile.lastModified()),
                title = item.optString("title", "Generation ${loaded.size + 1}"),
                createdLabel = item.optString("createdLabel", ""),
                bytes = ByteArray(0),
                bitmap = placeholder,
                originalBitmap = placeholder,
                packId = item.optString("packId").takeIf { it.isNotBlank() },
                packName = item.optString("packName").takeIf { it.isNotBlank() },
                panelName = item.optString("panelName").takeIf { it.isNotBlank() },
                mediaType = mediaType,
                videoPath = if (mediaType == GenerationMediaType.Video) resultFile.absolutePath else null,
                originalVideoPath = item.optString("originalVideoPath").takeIf { it.isNotBlank() && File(it).isFile },
                videoTrimStartMs = item.optLong("videoTrimStartMs", 0L),
                durationMs = item.optLong("durationMs", 0L),
                engine = item.optString("engine").takeIf { it.isNotBlank() }?.let { runCatching { VideoEngine.valueOf(it) }.getOrNull() },
                modelFamily = savedFamily,
                comfyExecutionMs = item.optLong("comfyExecutionMs", -1L).takeIf { it >= 0L },
                totalElapsedMs = item.optLong("totalElapsedMs", -1L).takeIf { it >= 0L },
                promptText = item.optString("promptText").takeIf { it.isNotBlank() },
                workflowLabel = item.optString("workflowLabel").takeIf { it.isNotBlank() },
                modelDetails = sanitizeSavedModelDetails(savedFamily, item.optString("modelDetails").takeIf { it.isNotBlank() }),
                comfyPromptId = item.optString("comfyPromptId").takeIf { it.isNotBlank() },
                generationSnapshot = item.optString("generationSnapshot").takeIf { it.isNotBlank() },
                historyResultPath = resultFile.absolutePath,
                historyOriginalPath = originalFile.absolutePath
            )
        )
    }
    return loaded
}

private fun GenerateResult.loadFullHistoryResult(): GenerateResult {
    val file = historyResultPath?.let(::File) ?: return this
    val fullBitmap = if (mediaType == GenerationMediaType.Video) decodeVideoPoster(file) ?: bitmap else decodePreview(file) ?: bitmap
    val original = historyOriginalPath?.let(::File)?.takeIf { it.isFile }?.let(::decodePreview) ?: originalBitmap
    return copy(bitmap = fullBitmap, originalBitmap = original)
}

private fun Context.startComfyKeepAlive(message: String = "Starting generation...", progress: Float? = null) {
    getSharedPreferences("comfyapp", Context.MODE_PRIVATE)
        .edit()
        .putString("active_status", message)
        .putFloat("active_progress", progress?.coerceIn(0f, 1f) ?: -1f)
        .apply()
    val intent = Intent(this, ComfyKeepAliveService::class.java)
        .putExtra(ComfyKeepAliveService.EXTRA_TEXT, message)
        .putExtra(ComfyKeepAliveService.EXTRA_PROGRESS, progress?.coerceIn(0f, 1f) ?: -1f)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        startForegroundService(intent)
    } else {
        startService(intent)
    }
}

private fun Context.updateComfyProgress(message: String, progress: Float?) {
    getSharedPreferences("comfyapp", Context.MODE_PRIVATE)
        .edit()
        .putString("active_status", message.ifBlank { "Generating..." })
        .putFloat("active_progress", progress?.coerceIn(0f, 1f) ?: -1f)
        .apply()
    val intent = Intent(this, ComfyKeepAliveService::class.java)
        .putExtra(ComfyKeepAliveService.EXTRA_TEXT, message.ifBlank { "Generating..." })
        .putExtra(ComfyKeepAliveService.EXTRA_PROGRESS, progress?.coerceIn(0f, 1f) ?: -1f)
    // Progress is not a service start request; only startComfyKeepAlive owns that transition.
    runCatching { startService(intent) }
}

private fun Context.stopComfyKeepAlive() {
    if (getSharedPreferences("comfyapp", Context.MODE_PRIVATE).getString("qwen_video_stage", "") in
        listOf("preview", "render", "pausing", "cancelling")) return
    stopService(Intent(this, ComfyKeepAliveService::class.java))
}

private fun Context.shareGeneration(result: GenerateResult) {
    val type = if (result.mediaType == GenerationMediaType.Video) "video/mp4" else "image/png"
    val saved = result.historyResultPath?.let(::File)?.takeIf { it.isFile }
    val file = saved ?: File(cacheDir, "share/${result.id}.${if (result.mediaType == GenerationMediaType.Video) "mp4" else "png"}").also {
        it.parentFile?.mkdirs()
        if (result.bytes.isNotEmpty()) it.writeBytes(result.bytes)
        else throw IOException("Result file is unavailable.")
    }
    val uri = FileProvider.getUriForFile(this, "$packageName.files", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        this.type = type
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    startActivity(Intent.createChooser(send, "Share result"))
}

private fun Context.saveToGallery(bytes: ByteArray): Boolean {
    var uri: Uri? = null
    return runCatching {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "ComfyApp_${System.currentTimeMillis()}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/ComfyApp")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("Could not create a gallery image.")
        contentResolver.openOutputStream(uri!!)?.use { it.write(bytes) }
            ?: throw IOException("Could not write the gallery image.")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) contentResolver.update(uri!!,
            ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
        true
    }.getOrElse { uri?.let { runCatching { contentResolver.delete(it, null, null) } }; false }
}

private fun Context.saveVideoToGallery(video: File): Boolean {
    if (!video.isFile || video.length() <= 0L) return false
    var uri: Uri? = null
    return runCatching {
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, "ComfyApp_${System.currentTimeMillis()}.mp4")
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/ComfyApp")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) put(MediaStore.Video.Media.IS_PENDING, 1)
        }
        uri = contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("Could not create a gallery video.")
        contentResolver.openOutputStream(uri!!)?.use { output -> video.inputStream().use { input -> input.copyTo(output) } }
            ?: throw IOException("Could not write the gallery video.")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) contentResolver.update(uri!!,
            ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING, 0) }, null, null)
        true
    }.getOrElse {
        uri?.let { saved -> runCatching { contentResolver.delete(saved, null, null) } }
        false
    }
}

private fun String.toDeviceFolderName(): String =
    trim().replace(Regex("[^A-Za-z0-9._ -]"), "_").take(64).ifBlank { "Human Creator" }

private fun Context.savePackToGallery(items: List<GenerateResult>, packName: String): Boolean {
    if (items.isEmpty()) return false
    val folder = packName.toDeviceFolderName()
    return runCatching {
        items.forEachIndexed { index, item ->
            val view = (item.panelName ?: "view_${index + 1}")
                .replace(Regex("[^A-Za-z0-9]+"), "_")
                .trim('_')
                .ifBlank { "view_${index + 1}" }
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "${index + 1}_$view.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/ComfyApp/$folder")
            }
            val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IOException("Could not create gallery entry for $view.")
            contentResolver.openOutputStream(uri)?.use { it.write(item.bytes) }
                ?: throw IOException("Could not write gallery entry for $view.")
        }
        true
    }.getOrDefault(false)
}

internal const val WORKFLOW_TEMPLATE = """
{
  "9":{"inputs":{"images":["75:65",0]},"class_type":"PreviewImage","_meta":{"title":"Preview Image"}},
  "76":{"inputs":{"image":"comfyapp_input.png"},"class_type":"LoadImage","_meta":{"title":"Load Image"}},
  "75:61":{"inputs":{"sampler_name":"euler"},"class_type":"KSamplerSelect","_meta":{"title":"KSamplerSelect"}},
  "75:62":{"inputs":{"steps":6,"width":["75:81",0],"height":["75:81",1]},"class_type":"Flux2Scheduler","_meta":{"title":"Flux2Scheduler"}},
  "75:63":{"inputs":{"cfg":5,"model":["75:70",0],"positive":["75:79:77",0],"negative":["75:79:76",0]},"class_type":"CFGGuider","_meta":{"title":"CFGGuider"}},
  "75:64":{"inputs":{"noise":["75:73",0],"guider":["75:63",0],"sampler":["75:61",0],"sigmas":["75:62",0],"latent_image":["75:66",0]},"class_type":"SamplerCustomAdvanced","_meta":{"title":"SamplerCustomAdvanced"}},
  "75:65":{"inputs":{"samples":["75:64",0],"vae":["75:72",0]},"class_type":"VAEDecode","_meta":{"title":"VAE Decode"}},
  "75:73":{"inputs":{"noise_seed":1},"class_type":"RandomNoise","_meta":{"title":"RandomNoise"}},
  "75:70":{"inputs":{"unet_name":"flux-2-klein-9b-fp8.safetensors","weight_dtype":"default"},"class_type":"UNETLoader","_meta":{"title":"Load Diffusion Model"}},
  "75:100":{"inputs":{"lora_name":"The_Body_Version_G_Flux.2.klein.9B.r16_AdamW8Bit_Weighted_woman_000005000.safetensors","strength_model":0.85,"model":["75:70",0]},"class_type":"LoraLoaderModelOnly","_meta":{"title":"Load LoRA 1"}},
  "75:104":{"inputs":{"lora_name":"The_Body_Version_A_Flux2.k.9B_r16_AdamW8Bit_Weighted_768_woman_000005000.safetensors","strength_model":0.85,"model":["75:100",0]},"class_type":"LoraLoaderModelOnly","_meta":{"title":"Load LoRA 2"}},
  "75:71":{"inputs":{"clip_name":"qwen_3_8b_fp4mixed.safetensors","type":"flux2","device":"default"},"class_type":"CLIPLoader","_meta":{"title":"Load CLIP"}},
  "75:74":{"inputs":{"text":"Make a natural, realistic photo edit while preserving lighting and identity.","clip":["75:71",0]},"class_type":"CLIPTextEncode","_meta":{"title":"CLIP Text Encode (Positive Prompt)"}},
  "75:67":{"inputs":{"text":"","clip":["75:71",0]},"class_type":"CLIPTextEncode","_meta":{"title":"CLIP Text Encode (Negative Prompt)"}},
  "75:72":{"inputs":{"vae_name":"flux2-vae.safetensors"},"class_type":"VAELoader","_meta":{"title":"Load VAE"}},
  "75:66":{"inputs":{"width":["75:81",0],"height":["75:81",1],"batch_size":1},"class_type":"EmptyFlux2LatentImage","_meta":{"title":"Empty Flux 2 Latent"}},
  "75:80":{"inputs":{"upscale_method":"nearest-exact","megapixels":1,"resolution_steps":1,"image":["76",0]},"class_type":"ImageScaleToTotalPixels","_meta":{"title":"ImageScaleToTotalPixels"}},
  "75:79:76":{"inputs":{"conditioning":["75:67",0],"latent":["75:79:78",0]},"class_type":"ReferenceLatent","_meta":{"title":"ReferenceLatent"}},
  "75:79:78":{"inputs":{"pixels":["75:80",0],"vae":["75:72",0]},"class_type":"VAEEncode","_meta":{"title":"VAE Encode"}},
  "75:79:77":{"inputs":{"conditioning":["75:74",0],"latent":["75:79:78",0]},"class_type":"ReferenceLatent","_meta":{"title":"ReferenceLatent"}},
  "75:81":{"inputs":{"image":["75:80",0]},"class_type":"GetImageSize","_meta":{"title":"Get Image Size"}}
}
"""
