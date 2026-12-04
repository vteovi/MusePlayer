package com.muse.player.ui.player

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.net.Uri
import android.graphics.Bitmap
import android.os.Build
import android.view.Surface
import android.provider.OpenableColumns
import android.provider.Settings
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings as SettingsIcon
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.PlayerView
import com.muse.player.R
import com.muse.player.data.OnlineSubtitle
import com.muse.player.data.OnlineSubtitleSource
import com.muse.player.data.OnlineSubtitles
import com.muse.player.data.SettingsRepository
import com.muse.player.data.ZoomRepository
import com.muse.player.util.SeekPreviewLoader
import com.muse.player.util.formatDuration
import org.videolan.libvlc.util.VLCVideoLayout
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class GestureType { BRIGHTNESS, VOLUME, SEEK, INFO }

private data class GestureHint(val type: GestureType, val text: String)

private fun formatSpeed(speed: Float): String =
    if (speed == speed.toInt().toFloat()) "${speed.toInt()}x"
    else String.format(Locale.US, "%.2fx", speed)

/** 画面比例的简短名称，用于长按切换时的提示 */
private fun aspectLabel(mode: Int): String = when (mode) {
    0 -> "适应屏幕"
    1 -> "裁剪填充"
    2 -> "拉伸填充"
    3 -> "16:9"
    4 -> "4:3"
    5 -> "3:2"
    6 -> "1:1"
    7 -> "9:16"
    8 -> "21:9"
    else -> "自定义"
}

/** 字幕偏移的显示文本，如 +1.5s / -0.8s */
private fun formatDelay(ms: Long): String =
    if (ms == 0L) "0.0s" else String.format(Locale.US, "%+.1fs", ms / 1000f)

/** 设置中的字幕字号档位对应到画面短边的比例（约 14 / 18 / 22 / 27sp 在 1080p 屏上的观感） */
private fun subtitleTextSizeFraction(size: Int): Float = when (size) {
    0 -> 0.036f
    1 -> 0.046f
    2 -> 0.056f
    else -> 0.069f
}

/** 播放错误信息复制到剪切板时使用的标签，避免被「发现播放链接」误判 */
private const val ERROR_CLIP_LABEL = "MusePlayer 错误信息"

@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun PlayerScreen(
    viewModel: PlayerViewModel,
    state: PlayerUiState,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    // 设置页覆盖在播放页之上时，播放页不响应返回键
    backHandlerEnabled: Boolean = true,
    // 画中画小窗里不显示播放信息，避免叠在视频与系统小窗控件上
    inPictureInPicture: Boolean = false
) {
    val context = LocalContext.current
    val activity = context as? Activity

    var controlsVisible by remember { mutableStateOf(true) }
    var locked by remember { mutableStateOf(false) }
    // 锁定屏幕前的方向，解锁时恢复
    var orientationBeforeLock by remember { mutableStateOf(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) }

    // 锁定屏幕时同时冻结方向：躺床上把手机倒过来，画面也不会跟着翻转
    fun freezeOrientation() {
        val act = activity ?: return
        orientationBeforeLock = act.requestedOrientation
        val rotation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            act.display?.rotation ?: Surface.ROTATION_0
        } else {
            @Suppress("DEPRECATION")
            act.windowManager.defaultDisplay.rotation
        }
        act.requestedOrientation = when (rotation) {
            Surface.ROTATION_90 -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            Surface.ROTATION_180 -> ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT
            Surface.ROTATION_270 -> ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
            else -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    fun unfreezeOrientation() {
        activity?.requestedOrientation = orientationBeforeLock
    }
    // 锁屏后解锁按钮只短暂显示，点击画面再唤出
    var lockHintVisible by remember { mutableStateOf(false) }
    var zoom by remember { mutableFloatStateOf(1f) }
    // 按视频分别记住缩放倍数：切走时存下当前值，切到这个视频时恢复它自己的值
    val zoomByVideo = remember { mutableStateMapOf<String, Float>() }
    var zoomKey by remember { mutableStateOf(state.currentUri) }
    LaunchedEffect(state.currentUri) {
        if (state.currentUri == zoomKey) return@LaunchedEffect
        if (zoomKey.isNotEmpty()) {
            zoomByVideo[zoomKey] = zoom
            ZoomRepository.put(zoomKey, zoom)
        }
        zoomKey = state.currentUri
        zoom = zoomByVideo[state.currentUri]
            ?: ZoomRepository.get(state.currentUri)
            ?: 1f
    }
    // 缩放停止变化后落盘，避免捏合过程中反复写磁盘
    LaunchedEffect(zoom, zoomKey) {
        if (zoomKey.isEmpty()) return@LaunchedEffect
        delay(500)
        ZoomRepository.put(zoomKey, zoom)
    }
    // 离开播放页时保存当前视频的缩放
    DisposableEffect(Unit) {
        onDispose {
            if (zoomKey.isNotEmpty()) ZoomRepository.put(zoomKey, zoom)
        }
    }
    var gestureHint by remember { mutableStateOf<GestureHint?>(null) }
    var sliderValue by remember { mutableStateOf<Float?>(null) }
    var showSpeedSheet by remember { mutableStateOf(false) }
    // 长按倍速/画面比例按钮操作期间：控制栏保持显示，手松开才隐藏
    var barPinned by remember { mutableStateOf(false) }
    var showAudioSheet by remember { mutableStateOf(false) }
    var showSubtitleSheet by remember { mutableStateOf(false) }
    var showOnlineSubtitleSheet by remember { mutableStateOf(false) }
    var showSubtitleDelayDialog by remember { mutableStateOf(false) }
    var showAspectSheet by remember { mutableStateOf(false) }
    var showPlaylistSheet by remember { mutableStateOf(false) }
    var surfaceRotation by remember { mutableIntStateOf(0) }
    var showCustomRatioDialog by remember { mutableStateOf(false) }
    val settings by SettingsRepository.state.collectAsStateWithLifecycle()
    // 画面区域尺寸：字幕字号按短边比例计算，半屏 / 小窗时自动变小
    var videoArea by remember { mutableStateOf(IntSize.Zero) }
    val subtitlePx = if (videoArea == IntSize.Zero) {
        0f
    } else {
        minOf(videoArea.width, videoArea.height) * subtitleTextSizeFraction(settings.subtitleSize)
    }
    // 字幕字号变化时同步给兼容引擎（libVLC 需重新打开媒体才能应用新字号）
    LaunchedEffect(settings.subtitleSize) {
        viewModel.applySubtitleSize()
    }

    // 拖动进度时的画面预览
    var previewVisible by remember { mutableStateOf(false) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var previewTimeMs by remember { mutableStateOf(0L) }
    var previewBusy by remember { mutableStateOf(false) }
    val previewScope = rememberCoroutineScope()
    val previewLoader = remember { SeekPreviewLoader(context) }
    DisposableEffect(Unit) {
        onDispose { previewLoader.release() }
    }

    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVolume = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC) }
    val window = activity?.window

    fun currentBrightness(): Float {
        val attr = window?.attributes?.screenBrightness ?: -1f
        if (attr >= 0f) return attr
        return try {
            Settings.System.getInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS
            ) / 255f
        } catch (_: Exception) {
            0.5f
        }
    }

    fun applyBrightness(value: Float) {
        val w = window ?: return
        val lp = w.attributes
        lp.screenBrightness = value.coerceIn(0.01f, 1f)
        w.attributes = lp
    }

    // 手动点旋转按钮后，本次播放内不再按设置强制切换；切换视频时恢复按设置应用
    var manualOrientation by remember(state.currentUri) { mutableStateOf(false) }

    val cycleOrientation: () -> Unit = {
        manualOrientation = true
        val current = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        // 用 SENSOR_* 而不是固定的 LANDSCAPE / PORTRAIT：锁定横竖屏后画面仍随手机方向翻转
        val next = when (current) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE,
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT,
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            else -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
        activity?.requestedOrientation = next
        gestureHint = GestureHint(
            GestureType.INFO,
            when (next) {
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE -> "锁定横屏"
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT -> "锁定竖屏"
                else -> "自动旋转"
            }
        )
    }

    // 按设置应用播放屏幕方向：跟随视频时依据画面宽高决定横屏还是竖屏
    LaunchedEffect(
        settings.playerOrientation,
        state.currentUri,
        state.videoWidth,
        state.videoHeight,
        manualOrientation,
        locked
    ) {
        // 锁屏时方向已冻结，不再按设置改写
        if (manualOrientation || locked) return@LaunchedEffect
        val act = activity ?: return@LaunchedEffect
        val next = when (settings.playerOrientation) {
            // 自动旋转：由方向传感器决定，忽略系统的旋转锁定
            0 -> ActivityInfo.SCREEN_ORIENTATION_SENSOR
            // 跟随视频：横屏视频锁横屏，竖屏视频锁竖屏；画面尺寸未知时先交给系统
            2 -> when {
                state.videoWidth <= 0 || state.videoHeight <= 0 ->
                    ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                state.videoWidth >= state.videoHeight ->
                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                else -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
            }
            // 跟随系统：保持系统默认策略（含自动旋转开关与方向锁定）
            else -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        if (act.requestedOrientation != next) act.requestedOrientation = next
    }

    val subtitlePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            viewModel.addSubtitle(uri, queryDisplayName(context, uri))
            gestureHint = GestureHint(GestureType.INFO, "已加载字幕")
        }
    }

    BackHandler(enabled = backHandlerEnabled) {
        if (locked) {
            unfreezeOrientation()
            locked = false
            controlsVisible = true
        } else {
            viewModel.saveProgress()
            onBack()
        }
    }

    // 全屏沉浸式 + 屏幕常亮
    DisposableEffect(Unit) {
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            window?.let {
                val lp = it.attributes
                lp.screenBrightness = -1f
                it.attributes = lp
            }
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // 控制栏显示时一并显示状态栏和导航栏（虚拟按键），隐藏控制栏或锁屏时恢复沉浸式
    LaunchedEffect(controlsVisible, locked, backHandlerEnabled) {
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
            ?: return@LaunchedEffect
        if (!backHandlerEnabled) {
            // 设置页覆盖在播放器之上时保持系统栏可见，避免其顶栏被状态栏遮挡
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
            controller.show(WindowInsetsCompat.Type.systemBars())
            return@LaunchedEffect
        }
        if (controlsVisible && !locked) {
            // 黑底上必须用浅色图标，否则系统栏内容会变成黑色导致看不清
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
            controller.show(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
        } else {
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    // 进入后台（含画中画）时隐藏控制栏
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) controlsVisible = false
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // 锁屏时解锁按钮自动隐藏，触摸画面后重新显示几秒
    LaunchedEffect(locked, lockHintVisible) {
        if (locked && lockHintVisible) {
            delay(2500)
            lockHintVisible = false
        }
    }

    // 控制栏自动隐藏
    LaunchedEffect(controlsVisible, state.isPlaying, locked, showSpeedSheet, showAudioSheet, showSubtitleSheet, showAspectSheet, barPinned) {
        if (controlsVisible && state.isPlaying && !locked && !barPinned &&
            !showSpeedSheet && !showAudioSheet && !showSubtitleSheet && !showAspectSheet
        ) {
            delay(4500)
            controlsVisible = false
        }
    }

    // 提示信息自动消失
    LaunchedEffect(gestureHint) {
        val current = gestureHint
        if (current != null && current.type == GestureType.INFO) {
            delay(500)
            if (gestureHint == current) gestureHint = null
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {

        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val rotated = surfaceRotation % 180 != 0
            val ratio = aspectRatioFor(
                state.aspectMode,
                state.customAspectWidth,
                state.customAspectHeight
            )
            // 交换宽高时按旋转后的显示区域计算尺寸，画面本身再旋转 90°
            val displayRatio = when {
                ratio == null -> null
                rotated -> 1f / ratio
                else -> ratio
            }
            val videoModifier = if (displayRatio == null) {
                Modifier.fillMaxSize()
            } else {
                val screenRatio = maxWidth / maxHeight
                if (displayRatio >= screenRatio) {
                    Modifier.width(maxWidth).height(maxWidth / displayRatio)
                } else {
                    Modifier.height(maxHeight).width(maxHeight * displayRatio)
                }
            }
            if (state.connected) {
                if (state.engine == 1) {
                    // 兼容引擎（libVLC）自带画面输出布局
                    key(rotated) {
                        AndroidView(
                            factory = { ctx ->
                                VLCVideoLayout(ctx).also { view ->
                                    view.keepScreenOn = true
                                    viewModel.attachVlcView(view)
                                }
                            },
                            modifier = videoModifier
                                .onSizeChanged { videoArea = it }
                                .rotateSurface(surfaceRotation)
                                .graphicsLayer(scaleX = zoom, scaleY = zoom)
                        )
                    }
                } else {
                    // 旋转画面时必须使用 TextureView：SurfaceView 无法应用旋转/缩放变换；
                    // 解码兜底重建播放器后画面输出需要重新绑定，因此也纳入 key
                    key(rotated, state.decoderRestart) {
                        AndroidView(
                            factory = { ctx ->
                                val view = if (rotated) {
                                    LayoutInflater.from(ctx)
                                        .inflate(R.layout.view_muse_player_texture, null) as PlayerView
                                } else {
                                    PlayerView(ctx)
                                }
                                view.apply {
                                    useController = false
                                    setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                                    setShutterBackgroundColor(android.graphics.Color.BLACK)
                                    player = viewModel.player
                                }
                            },
                            update = { view ->
                                view.player = viewModel.player
                                // 系统字幕样式常带黑色底框会挡画面，统一改成透明底 + 描边文字
                                view.subtitleView?.apply {
                                    setStyle(
                                        CaptionStyleCompat(
                                            android.graphics.Color.WHITE,
                                            android.graphics.Color.TRANSPARENT,
                                            android.graphics.Color.TRANSPARENT,
                                            CaptionStyleCompat.EDGE_TYPE_OUTLINE,
                                            android.graphics.Color.BLACK,
                                            null
                                        )
                                    )
                                    // 字幕字号统一按画面短边比例：忽略字幕文件内嵌字号，
                                    // 否则 ASS 等按画面高度计算的字号在横竖屏下会不一样大；
                                    // 同时半屏、小窗等较小画面里字幕不会显得特别大
                                    setApplyEmbeddedFontSizes(false)
                                    if (subtitlePx > 0f) {
                                        setFixedTextSize(TypedValue.COMPLEX_UNIT_PX, subtitlePx)
                                    }
                                }
                                // 固定比例（3 起）用拉伸填充，让画面真正变成该比例而不是只加黑边
                                view.resizeMode = when {
                                    state.aspectMode >= 3 -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                                    state.aspectMode == 1 -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                    state.aspectMode == 2 -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                                    else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                                }
                            },
                            modifier = videoModifier
                                .onSizeChanged { videoArea = it }
                                .rotateSurface(surfaceRotation)
                                .graphicsLayer(scaleX = zoom, scaleY = zoom)
                        )
                    }
                }
            } else {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.White
                )
            }
        }

        // 手势层
        if (!locked) {
            // 记录最近一次双指操作的时间：双指手势结束后的一小段时间内仍让单指手势让路，
            // 避免双指缩放时误触发亮度/音量/进度/长按倍速
            val lastMultiTouchAt = remember { longArrayOf(0L) }
            fun multiTouchHeld(): Boolean {
                val t = lastMultiTouchAt[0]
                return t != 0L &&
                    android.os.SystemClock.uptimeMillis() - t < 250L
            }
            // 长按调速进行中（拖动/亮度/音量让路）
            val longPressActive = remember { booleanArrayOf(false) }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        // 双指捏合缩放（调速改由长按上下滑动完成，两者不再争手势）
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            var hasBase = false
                            do {
                                val event = awaitPointerEvent()
                                if (event.changes.count { it.pressed } >= 2) {
                                    lastMultiTouchAt[0] = android.os.SystemClock.uptimeMillis()
                                    if (!hasBase) {
                                        hasBase = true
                                    } else {
                                        val zoomChange = event.calculateZoom()
                                        if (zoomChange != 1f) {
                                            zoom = (zoom * zoomChange).coerceIn(1f, 3f)
                                        }
                                    }
                                    // 双指期间消费事件，单指拖动/长按不会再响应
                                    event.changes.forEach { it.consume() }
                                } else {
                                    // 手指数变化后重新取基准点，避免位置跳变
                                    hasBase = false
                                }
                            } while (event.changes.any { it.pressed })
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { controlsVisible = !controlsVisible },
                            onDoubleTap = { offset ->
                                val width = size.width
                                when {
                                    // 中间区域双击：暂停 / 继续
                                    offset.x > width * 0.3f && offset.x < width * 0.7f -> {
                                        val playing = viewModel.state.value.isPlaying
                                        viewModel.togglePlay()
                                        gestureHint = GestureHint(
                                            GestureType.INFO,
                                            if (playing) "已暂停" else "继续播放"
                                        )
                                    }
                                    offset.x < width / 2f -> {
                                        // 直播不能快退，否则会掉出直播窗口导致中断
                                        if (!viewModel.state.value.isLive) {
                                            val seconds = SettingsRepository.state.value.doubleTapSeekSeconds
                                            viewModel.seekBy(-seconds * 1000L)
                                            gestureHint = GestureHint(GestureType.INFO, "后退 $seconds 秒")
                                        }
                                    }
                                    else -> {
                                        if (!viewModel.state.value.isLive) {
                                            val seconds = SettingsRepository.state.value.doubleTapSeekSeconds
                                            viewModel.seekBy(seconds * 1000L)
                                            gestureHint = GestureHint(GestureType.INFO, "前进 $seconds 秒")
                                        }
                                    }
                                }
                            }
                        )
                    }
                    .pointerInput(Unit) {
                        // 长按 + 上下滑动调速。单独实现而不是用 detectTapGestures 的
                        // onLongPress：后者在长按后会消费后续事件，拖动逻辑收不到。
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            var twoFingers = false
                            // 等待长按超时；期间移动超过触摸阈值、抬起或第二指落下都算放弃
                            val ended = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    if (event.changes.count { it.pressed } >= 2) {
                                        twoFingers = true
                                        break
                                    }
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) break
                                    val moved = (change.position - down.position).getDistance()
                                    if (moved > viewConfiguration.touchSlop) break
                                }
                                true
                            }
                            if (ended == true || twoFingers) return@awaitEachGesture

                            val baseSpeed = viewModel.state.value.speed
                            val boostSpeed = SettingsRepository.state.value.longPressSpeed
                            val swipeSpeedEnabled =
                                SettingsRepository.state.value.longPressSwipeSpeed
                            longPressActive[0] = true
                            viewModel.setSpeed(boostSpeed)
                            gestureHint = GestureHint(
                                GestureType.INFO,
                                if (swipeSpeedEnabled) {
                                    "${formatSpeed(boostSpeed)} 倍速 · 上下滑动调节"
                                } else {
                                    "${formatSpeed(boostSpeed)} 倍速播放"
                                }
                            )
                            var accDy = 0f
                            var adjusted = false
                            var cancelled = false
                            while (true) {
                                val event = awaitPointerEvent()
                                if (event.changes.count { it.pressed } >= 2) {
                                    cancelled = true
                                    break
                                }
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    change.consume()
                                    break
                                }
                                accDy += change.position.y - change.previousPosition.y
                                change.consume()
                                if (swipeSpeedEnabled && abs(accDy) > 12f) {
                                    // 向上滑加速、向下滑减速，半屏高度变化 1 倍速
                                    val raw = baseSpeed - accDy / size.height * 2f
                                    val speed = ((raw * 20f).roundToInt() / 20f)
                                        .coerceIn(0.5f, 3f)
                                    adjusted = true
                                    if (speed != viewModel.state.value.speed) {
                                        viewModel.setSpeed(speed)
                                    }
                                    gestureHint = GestureHint(
                                        GestureType.INFO,
                                        "${formatSpeed(speed)} 倍速"
                                    )
                                }
                            }
                            if (!adjusted || cancelled) {
                                // 只长按没滑动/被双指打断：恢复原倍速
                                viewModel.setSpeed(baseSpeed)
                            }
                            longPressActive[0] = false
                            gestureHint = null
                        }
                    }
                    .pointerInput(Unit) {
                        var dragMode = 0 // 1 亮度, 2 音量, 3 进度, -2 已取消的进度调节
                        var accDx = 0f
                        var accDy = 0f
                        var startBrightness = 0.5f
                        var startVolume = 0
                        var startPosition = 0L
                        var previewUri: Uri? = null
                        // 全屏宽度滑动可调节的时长，可在设置中调整
                        var seekRangeMs = 120_000L
                        val width = size.width.toFloat().coerceAtLeast(1f)
                        val height = size.height.toFloat().coerceAtLeast(1f)
                        // 左右滑动调进度时，上下滑超过这个距离即取消本次跳转
                        val seekCancelDy = viewConfiguration.touchSlop * 6f

                        fun seekTarget(): Long {
                            val duration = viewModel.state.value.durationMs
                                .takeIf { it > 0 } ?: Long.MAX_VALUE
                            return (startPosition + (accDx / width * seekRangeMs).toLong())
                                .coerceIn(0L, duration)
                        }

                        fun requestPreview(target: Long) {
                            previewTimeMs = target
                            previewVisible = true
                            if (previewBusy) return
                            val uri = previewUri ?: return
                            previewBusy = true
                            previewScope.launch {
                                val frame = previewLoader.load(uri, target)
                                if (frame != null && previewVisible) previewBitmap = frame
                                previewBusy = false
                            }
                        }

                        detectDragGestures(
                            onDragStart = { offset ->
                                if (multiTouchHeld() || longPressActive[0]) {
                                    // 双指缩放或长按调速期间不接管单指拖动
                                    dragMode = -1
                                    return@detectDragGestures
                                }
                                dragMode = 0
                                accDx = 0f
                                accDy = 0f
                                previewUri = viewModel.player
                                    ?.currentMediaItem
                                    ?.localConfiguration
                                    ?.uri
                                startBrightness = currentBrightness()
                                startVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                startPosition = viewModel.state.value.positionMs
                                seekRangeMs =
                                    SettingsRepository.state.value.seekGestureSeconds * 1000L
                                if (offset.x < width / 2f) {
                                    gestureHint = GestureHint(
                                        GestureType.BRIGHTNESS,
                                        "${(startBrightness * 100).toInt()}%"
                                    )
                                } else {
                                    gestureHint = GestureHint(
                                        GestureType.VOLUME,
                                        "${startVolume * 100 / maxVolume}%"
                                    )
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                if (multiTouchHeld() || longPressActive[0] || dragMode < 0) {
                                    // 双指/长按调速期间不再响应单指的亮度/音量/进度调节
                                    dragMode = -1
                                    return@detectDragGestures
                                }
                                accDx += dragAmount.x
                                accDy += dragAmount.y
                                if (dragMode == 0) {
                                    val horizontal = abs(accDx) > 24f && abs(accDx) > abs(accDy)
                                    dragMode = when {
                                        // 直播拖动进度会中断播放，横滑直接忽略
                                        horizontal && viewModel.state.value.isLive -> -1
                                        horizontal -> 3
                                        abs(accDy) > 24f -> 1
                                        else -> 0
                                    }
                                    if (dragMode == 1) {
                                        // 左半区调亮度，右半区调音量
                                        val startX = change.position.x - accDx
                                        dragMode = if (startX < width / 2f) 1 else 2
                                    }
                                }
                                when (dragMode) {
                                    1 -> {
                                        val value = (startBrightness - accDy / height * 4f)
                                            .coerceIn(0.01f, 1f)
                                        applyBrightness(value)
                                        gestureHint = GestureHint(
                                            GestureType.BRIGHTNESS,
                                            "${(value * 100).toInt()}%"
                                        )
                                    }

                                    2 -> {
                                        val value = (startVolume - accDy / height * maxVolume * 2.5f)
                                            .toInt().coerceIn(0, maxVolume)
                                        try {
                                            audioManager.setStreamVolume(
                                                AudioManager.STREAM_MUSIC,
                                                value,
                                                0
                                            )
                                        } catch (_: Exception) {
                                        }
                                        gestureHint = GestureHint(
                                            GestureType.VOLUME,
                                            "${value * 100 / maxVolume.coerceAtLeast(1)}%"
                                        )
                                    }

                                    3 -> {
                                        if (abs(accDy) > seekCancelDy) {
                                            // 左右滑动调进度途中上下滑，视为放弃这次跳转
                                            dragMode = -2
                                            gestureHint = GestureHint(GestureType.INFO, "已取消跳转")
                                            previewVisible = false
                                            previewBitmap = null
                                            return@detectDragGestures
                                        }
                                        val target = seekTarget()
                                        gestureHint = GestureHint(
                                            GestureType.SEEK,
                                            "${formatDuration(target)} / ${formatDuration(viewModel.state.value.durationMs)}"
                                        )
                                        requestPreview(target)
                                    }
                                }
                            },
                            onDragEnd = {
                                when (dragMode) {
                                    3 -> {
                                        val target = seekTarget()
                                        viewModel.seekTo(target)
                                        // 松手后改成自动消失的提示，否则时间会一直留在画面中间
                                        gestureHint = GestureHint(
                                            GestureType.INFO,
                                            "${formatDuration(target)} / " +
                                                formatDuration(viewModel.state.value.durationMs)
                                        )
                                    }

                                    -2 -> gestureHint = GestureHint(GestureType.INFO, "已取消跳转")
                                    else -> gestureHint = null
                                }
                                dragMode = 0
                                previewVisible = false
                                previewBitmap = null
                            },
                            onDragCancel = {
                                dragMode = 0
                                gestureHint = null
                                previewVisible = false
                                previewBitmap = null
                            }
                        )
                    }
            )
        }

        // 缓冲提示
        if (state.isBuffering && state.error == null) {
            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center).size(44.dp),
                color = Color.White,
                strokeWidth = 3.dp
            )
        }

        // 拖动进度时的画面预览（拿不到帧时整块隐藏，不留黑色占位）
        val previewFrame = previewBitmap
        if (previewVisible && previewFrame != null) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 80.dp)
                    .background(Color.Black.copy(alpha = 0.78f), RoundedCornerShape(10.dp))
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    bitmap = previewFrame.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .width(180.dp)
                        .height(101.dp)
                        .clip(RoundedCornerShape(6.dp))
                )
            }
        }

        // 手势提示
        gestureHint?.let { hint ->
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xCC000000))
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = when (hint.type) {
                        GestureType.BRIGHTNESS -> Icons.Rounded.Brightness6
                        GestureType.VOLUME -> if (hint.text.startsWith("0%")) {
                            Icons.Rounded.VolumeOff
                        } else {
                            Icons.Rounded.VolumeUp
                        }

                        GestureType.SEEK -> Icons.Rounded.FastForward
                        GestureType.INFO -> Icons.Rounded.Info
                    },
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(hint.text, color = Color.White, fontWeight = FontWeight.Medium)
            }
        }

        // 已播放/总时长与电量/时钟：控制栏隐藏时分别显示在左上角与右上角，画中画小窗不显示
        if (settings.showPlaybackInfo && !controlsVisible && !inPictureInPicture) {
            // 圆角屏补偿：大 R 角会把贴边文字切掉，开启后往画面中间挪一段
            val cornerInset = if (settings.cornerCompensation) 20.dp else 4.dp
            PlaybackTimeInfo(
                positionMs = state.positionMs,
                durationMs = state.durationMs,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    // 只避开左侧的刘海/挖孔；不加状态栏内边距，部分老机型隐藏状态栏后仍上报高度会留出空隙
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Start))
                    .padding(top = 4.dp, start = cornerInset)
            )
            DeviceInfoOverlay(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.End))
                    .padding(top = 4.dp, end = cornerInset)
            )
        }

        // 系统栏纯黑背景：状态栏与手势条/虚拟按键区域不再透出视频画面
        if (controlsVisible && !locked) {
            val statusInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(statusInset)
                    .background(Color.Black)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(navInset)
                    .background(Color.Black)
            )
        }

        // 控制层
        AnimatedVisibility(
            visible = controlsVisible && !locked,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // 顶部栏
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xCC000000), Color.Transparent)
                            )
                        )
                        .windowInsetsPadding(WindowInsets.displayCutout)
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        viewModel.saveProgress()
                        onBack()
                    }) {
                        Icon(Icons.Rounded.ArrowBack, "返回", tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.title,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (state.itemCount > 1) {
                            Text(
                                text = "${state.itemIndex + 1} / ${state.itemCount}",
                                color = Color.White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    IconButton(onClick = {
                        (activity as? PlayerActivity)?.enterPip()
                    }) {
                        Icon(Icons.Rounded.PictureInPictureAlt, "画中画", tint = Color.White)
                    }
                    // 点按切换屏幕方向；长按交换宽高（仅旋转画面）
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .combinedClickable(
                                onClick = cycleOrientation,
                                onLongClick = {
                                    val rotate = surfaceRotation % 180 == 0
                                    surfaceRotation = if (rotate) 90 else 0
                                    gestureHint = GestureHint(
                                        GestureType.INFO,
                                        if (rotate) "已交换宽高，仅旋转画面" else "已恢复画面方向"
                                    )
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.ScreenRotation, "屏幕方向", tint = Color.White)
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Rounded.SettingsIcon, "设置", tint = Color.White)
                    }
                }

                // 中央播放控制（贴近下方，便于拇指点击，同时避开底部进度栏）
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 140.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = viewModel::toggleShuffle) {
                        Icon(
                            Icons.Rounded.Shuffle,
                            if (state.shuffleEnabled) "关闭随机播放" else "随机播放",
                            tint = if (state.shuffleEnabled) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                Color.White.copy(alpha = 0.6f)
                            },
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    IconButton(onClick = viewModel::playPrevious) {
                        Icon(
                            Icons.Rounded.SkipPrevious,
                            "上一个",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    FilledIconButton(
                        onClick = viewModel::togglePlay,
                        modifier = Modifier.size(72.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = Color.White.copy(alpha = 0.18f),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Rounded.Pause
                            else Icons.Rounded.PlayArrow,
                            contentDescription = if (state.isPlaying) "暂停" else "播放",
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    IconButton(onClick = viewModel::playNext) {
                        Icon(
                            Icons.Rounded.SkipNext,
                            "下一个",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    IconButton(onClick = viewModel::cycleRepeatMode) {
                        Icon(
                            imageVector = when (state.repeatMode) {
                                Player.REPEAT_MODE_ONE -> Icons.Rounded.RepeatOne
                                else -> Icons.Rounded.Repeat
                            },
                            contentDescription = when (state.repeatMode) {
                                Player.REPEAT_MODE_ONE -> "单曲循环"
                                Player.REPEAT_MODE_ALL -> "列表循环"
                                else -> "不循环"
                            },
                            tint = if (state.repeatMode == Player.REPEAT_MODE_OFF) {
                                Color.White.copy(alpha = 0.6f)
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                // 底部栏
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xE6000000))
                            )
                        )
                        .windowInsetsPadding(WindowInsets.displayCutout)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    val durationMs = state.durationMs.coerceAtLeast(0L)
                    val shownPosition = sliderValue
                        ?: state.positionMs.coerceIn(0L, durationMs.coerceAtLeast(0L)).toFloat()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = formatDuration(shownPosition.toLong()),
                            color = Color.White,
                            fontSize = 12.sp
                        )
                        Slider(
                            value = shownPosition.coerceIn(0f, durationMs.toFloat().coerceAtLeast(1f)),
                            onValueChange = { sliderValue = it },
                            onValueChangeFinished = {
                                sliderValue?.let { viewModel.seekTo(it.toLong()) }
                                sliderValue = null
                            },
                            valueRange = 0f..durationMs.toFloat().coerceAtLeast(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = Color.White,
                                inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                        )
                        Text(
                            text = formatDuration(durationMs),
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            freezeOrientation()
                            locked = true
                            controlsVisible = false
                            lockHintVisible = true
                        }) {
                            Icon(Icons.Rounded.Lock, "锁定屏幕", tint = Color.White)
                        }
                        Box(
                            modifier = Modifier
                                .pointerInput(Unit) {
                                    // 320dp 横向拖动约变化 1 倍速
                                    val pxPerX = 320.dp.toPx()
                                    awaitEachGesture {
                                        val down = awaitFirstDown()
                                        // 按住倍速按钮期间保持控制栏，避免长按判定还没完成就被自动隐藏
                                        barPinned = true
                                        try {
                                            var moved = false
                                            var released = false
                                            // 先等长按超时；期间移动/抬手都算普通点击或拖动
                                            val ended = withTimeoutOrNull(
                                                viewConfiguration.longPressTimeoutMillis
                                            ) {
                                                while (true) {
                                                    val e = awaitPointerEvent()
                                                    if (e.changes.count { it.pressed } >= 2) break
                                                    val c = e.changes.firstOrNull { it.id == down.id }
                                                        ?: break
                                                    if (!c.pressed) {
                                                        c.consume()
                                                        released = true
                                                        break
                                                    }
                                                    if ((c.position - down.position).getDistance() >
                                                        viewConfiguration.touchSlop
                                                    ) {
                                                        moved = true
                                                        break
                                                    }
                                                }
                                                true
                                            }
                                            if (ended == null) {
                                                // 长按倍速按钮：左右滑动调速，右滑加速、左滑减速
                                                val base = viewModel.state.value.speed
                                                gestureHint = GestureHint(
                                                    GestureType.INFO,
                                                    "${formatSpeed(base)} 倍速"
                                                )
                                                var accDx = 0f
                                                while (true) {
                                                    val e = awaitPointerEvent()
                                                    val c = e.changes.firstOrNull { it.id == down.id }
                                                        ?: break
                                                    accDx += c.position.x - c.previousPosition.x
                                                    val up = !c.pressed
                                                    c.consume()
                                                    if (up) break
                                                    val speed = (((base + accDx / pxPerX) * 20f)
                                                        .roundToInt() / 20f)
                                                        .coerceIn(0.5f, 3f)
                                                    if (speed != viewModel.state.value.speed) {
                                                        viewModel.setSpeed(speed)
                                                    }
                                                    gestureHint = GestureHint(
                                                        GestureType.INFO,
                                                        "${formatSpeed(speed)} 倍速"
                                                    )
                                                }
                                            } else if (!moved && released) {
                                                showSpeedSheet = true
                                            }
                                        } finally {
                                            // 无论控件是否被移除，松手/取消后都要复位
                                            barPinned = false
                                            gestureHint = null
                                        }
                                    }
                                }
                                .sizeIn(minWidth = 48.dp, minHeight = 40.dp)
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = formatSpeed(state.speed),
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Box(
                            modifier = Modifier
                                .pointerInput(Unit) {
                                    // 每滑动 40dp 字幕偏移变化 0.5 秒
                                    val stepPx = 40.dp.toPx()
                                    awaitEachGesture {
                                        val down = awaitFirstDown()
                                        barPinned = true
                                        var adjusted = false
                                        try {
                                            var moved = false
                                            var released = false
                                            val ended = withTimeoutOrNull(
                                                viewConfiguration.longPressTimeoutMillis
                                            ) {
                                                while (true) {
                                                    val e = awaitPointerEvent()
                                                    if (e.changes.count { it.pressed } >= 2) break
                                                    val c = e.changes.firstOrNull { it.id == down.id }
                                                        ?: break
                                                    if (!c.pressed) {
                                                        c.consume()
                                                        released = true
                                                        break
                                                    }
                                                    if ((c.position - down.position).getDistance() >
                                                        viewConfiguration.touchSlop
                                                    ) {
                                                        moved = true
                                                        break
                                                    }
                                                }
                                                true
                                            }
                                            if (ended == null) {
                                                // 长按字幕按钮：右滑字幕延后、左滑字幕提前
                                                gestureHint = GestureHint(
                                                    GestureType.INFO,
                                                    "字幕偏移：${formatDelay(viewModel.state.value.subtitleDelayMs)}"
                                                )
                                                var accDx = 0f
                                                var lastStep = 0
                                                while (true) {
                                                    val e = awaitPointerEvent()
                                                    val c = e.changes.firstOrNull { it.id == down.id }
                                                        ?: break
                                                    accDx += c.position.x - c.previousPosition.x
                                                    val up = !c.pressed
                                                    c.consume()
                                                    if (up) break
                                                    val step = (accDx / stepPx).toInt()
                                                    if (step != lastStep) {
                                                        // 始终以当前基准为中心 ±10 秒调节
                                                        val base = viewModel.state.value.subtitleDelayBaseMs
                                                        val delay =
                                                            (viewModel.state.value.subtitleDelayMs +
                                                                (step - lastStep) * 500L)
                                                                .coerceIn(base - 10_000L, base + 10_000L)
                                                        viewModel.setSubtitleDelay(delay, applyNow = false)
                                                        adjusted = true
                                                        gestureHint = GestureHint(
                                                            GestureType.INFO,
                                                            "字幕偏移：${formatDelay(delay)}"
                                                        )
                                                        lastStep = step
                                                    }
                                                }
                                            } else if (!moved && released) {
                                                showSubtitleSheet = true
                                            }
                                        } finally {
                                            barPinned = false
                                            gestureHint = null
                                            // 松手后统一刷新一次字幕，避免拖动过程中反复跳转导致画面暂停、转圈
                                            if (adjusted) viewModel.refreshSubtitleTiming()
                                        }
                                    }
                                }
                                .sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Subtitles,
                                "字幕",
                                tint = if (state.subtitleTracks.any { it.selected }) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    Color.White
                                }
                            )
                        }
                        Box(
                            modifier = Modifier
                                .pointerInput(Unit) {
                                    // 每滑动 40dp 切换一条音轨
                                    val stepPx = 40.dp.toPx()
                                    awaitEachGesture {
                                        val down = awaitFirstDown()
                                        barPinned = true
                                        try {
                                            var moved = false
                                            var released = false
                                            val ended = withTimeoutOrNull(
                                                viewConfiguration.longPressTimeoutMillis
                                            ) {
                                                while (true) {
                                                    val e = awaitPointerEvent()
                                                    if (e.changes.count { it.pressed } >= 2) break
                                                    val c = e.changes.firstOrNull { it.id == down.id }
                                                        ?: break
                                                    if (!c.pressed) {
                                                        c.consume()
                                                        released = true
                                                        break
                                                    }
                                                    if ((c.position - down.position).getDistance() >
                                                        viewConfiguration.touchSlop
                                                    ) {
                                                        moved = true
                                                        break
                                                    }
                                                }
                                                true
                                            }
                                            if (ended == null) {
                                                // 长按音轨按钮：上滑切换下一轨，下滑切换上一轨
                                                val tracks = viewModel.state.value.audioTracks
                                                if (tracks.isEmpty()) {
                                                    gestureHint = GestureHint(
                                                        GestureType.INFO,
                                                        "没有可切换的音轨"
                                                    )
                                                    // 继续消费事件直到抬手，避免误触发其他手势
                                                    while (true) {
                                                        val e = awaitPointerEvent()
                                                        val c = e.changes.firstOrNull { it.id == down.id }
                                                            ?: break
                                                        val up = !c.pressed
                                                        c.consume()
                                                        if (up) break
                                                    }
                                                } else {
                                                    var index = tracks.indexOfFirst { it.selected }
                                                        .coerceAtLeast(0)
                                                    gestureHint = GestureHint(
                                                        GestureType.INFO,
                                                        "音轨：${tracks[index].label}"
                                                    )
                                                    var accDy = 0f
                                                    var lastStep = 0
                                                    while (true) {
                                                        val e = awaitPointerEvent()
                                                        val c = e.changes.firstOrNull { it.id == down.id }
                                                            ?: break
                                                        accDy += c.position.y - c.previousPosition.y
                                                        val up = !c.pressed
                                                        c.consume()
                                                        if (up) break
                                                        val step = (accDy / stepPx).toInt()
                                                        if (step != lastStep) {
                                                            val delta = lastStep - step
                                                            index = ((index + delta) % tracks.size +
                                                                tracks.size) % tracks.size
                                                            viewModel.selectAudioTrack(index)
                                                            gestureHint = GestureHint(
                                                                GestureType.INFO,
                                                                "音轨：${tracks[index].label}"
                                                            )
                                                            lastStep = step
                                                        }
                                                    }
                                                }
                                            } else if (!moved && released) {
                                                showAudioSheet = true
                                            }
                                        } finally {
                                            barPinned = false
                                            gestureHint = null
                                        }
                                    }
                                }
                                .sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Audiotrack, "音轨", tint = Color.White)
                        }
                        IconButton(onClick = { showPlaylistSheet = true }) {
                            Icon(Icons.Rounded.PlaylistPlay, "播放列表", tint = Color.White)
                        }
                        Box(
                            modifier = Modifier
                                .pointerInput(Unit) {
                                    // 每滑动 40dp 切换一档比例
                                    val stepPx = 40.dp.toPx()
                                    awaitEachGesture {
                                        val down = awaitFirstDown()
                                        barPinned = true
                                        try {
                                            var moved = false
                                            var released = false
                                            val ended = withTimeoutOrNull(
                                                viewConfiguration.longPressTimeoutMillis
                                            ) {
                                                while (true) {
                                                    val e = awaitPointerEvent()
                                                    if (e.changes.count { it.pressed } >= 2) break
                                                    val c = e.changes.firstOrNull { it.id == down.id }
                                                        ?: break
                                                    if (!c.pressed) {
                                                        c.consume()
                                                        released = true
                                                        break
                                                    }
                                                    if ((c.position - down.position).getDistance() >
                                                        viewConfiguration.touchSlop
                                                    ) {
                                                        moved = true
                                                        break
                                                    }
                                                }
                                                true
                                            }
                                            if (ended == null) {
                                                // 长按画面比例按钮：上滑切换下一档，下滑切换上一档
                                                var index = viewModel.state.value.aspectMode
                                                    .takeIf { it in 0..8 } ?: 0
                                                gestureHint = GestureHint(
                                                    GestureType.INFO,
                                                    "画面比例：${aspectLabel(index)}"
                                                )
                                                var accDy = 0f
                                                var lastStep = 0
                                                while (true) {
                                                    val e = awaitPointerEvent()
                                                    val c = e.changes.firstOrNull { it.id == down.id }
                                                        ?: break
                                                    accDy += c.position.y - c.previousPosition.y
                                                    val up = !c.pressed
                                                    c.consume()
                                                    if (up) break
                                                    val step = (accDy / stepPx).toInt()
                                                    if (step != lastStep) {
                                                        // 上滑（位移为负）切到下一档
                                                        val delta = lastStep - step
                                                        index = ((index + delta) % 9 + 9) % 9
                                                        viewModel.setAspectMode(index)
                                                        gestureHint = GestureHint(
                                                            GestureType.INFO,
                                                            "画面比例：${aspectLabel(index)}"
                                                        )
                                                        lastStep = step
                                                    }
                                                }
                                            } else if (!moved && released) {
                                                showAspectSheet = true
                                            }
                                        } finally {
                                            barPinned = false
                                            gestureHint = null
                                        }
                                    }
                                }
                                .sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AspectRatio, "画面比例", tint = Color.White)
                        }
                    }
                }
            }
        }

        // 锁屏状态：画面不可操作，解锁按钮短暂显示
        if (locked) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = { lockHintVisible = true })
                    }
            )
            AnimatedVisibility(
                visible = lockHintVisible,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp)
            ) {
                IconButton(
                    onClick = {
                        unfreezeOrientation()
                        locked = false
                        lockHintVisible = false
                        controlsVisible = true
                    },
                    modifier = Modifier
                        .size(52.dp)
                        .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                ) {
                    Icon(Icons.Rounded.Lock, "点击解锁", tint = Color.White)
                }
            }
        }

        // 错误提示
        state.error?.let { error ->
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xF0111A2B))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(error, color = Color.White, modifier = Modifier.padding(vertical = 12.dp))
                Row {
                    TextButton(onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(
                            ClipData.newPlainText(
                                ERROR_CLIP_LABEL,
                                state.errorDetail.ifBlank { error }
                            )
                        )
                    }) { Text("复制") }
                    TextButton(onClick = viewModel::retry) { Text("重试") }
                    TextButton(onClick = {
                        viewModel.saveProgress()
                        onBack()
                    }) { Text("返回") }
                }
            }
        }
    }

    // 倍速选择
    if (showSpeedSheet) {
        ModalBottomSheet(onDismissRequest = { showSpeedSheet = false }) {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp)
            ) {
                SheetTitle("播放速度")
                SheetHint("长按倍速按钮后左右滑动，可快速增减播放速度")
                listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f).forEach { speed ->
                    SheetOption(
                        label = if (speed == 1f) "1x（正常）" else "${speed}x",
                        selected = state.speed == speed
                    ) {
                        viewModel.setSpeed(speed)
                        showSpeedSheet = false
                    }
                }
            }
        }
    }

    // 音轨选择
    if (showAudioSheet) {
        ModalBottomSheet(onDismissRequest = { showAudioSheet = false }) {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp)
            ) {
                SheetTitle("音轨")
                SheetHint("长按音轨按钮后上下滑动，可快速切换音轨")
                if (state.audioTracks.isEmpty()) {
                    Text(
                        "暂无可用音轨",
                        modifier = Modifier.padding(24.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    state.audioTracks.forEachIndexed { index, track ->
                        SheetOption(track.label, track.selected) {
                            viewModel.selectAudioTrack(index)
                            showAudioSheet = false
                        }
                    }
                }
            }
        }
    }

    // 字幕选择
    if (showSubtitleSheet) {
        ModalBottomSheet(onDismissRequest = { showSubtitleSheet = false }) {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 16.dp)
            ) {
                SheetTitle("字幕")
                SheetOption(
                    label = "关闭字幕",
                    selected = state.subtitleTracks.none { it.selected }
                ) {
                    viewModel.selectSubtitle(-1)
                    showSubtitleSheet = false
                }
                state.subtitleTracks.forEachIndexed { index, track ->
                    SheetOption(track.label, track.selected) {
                        viewModel.selectSubtitle(index)
                        showSubtitleSheet = false
                    }
                }
                HorizontalDivider(Modifier.padding(horizontal = 24.dp, vertical = 4.dp))
                SheetOption(label = "查找在线字幕…", selected = false) {
                    showSubtitleSheet = false
                    showOnlineSubtitleSheet = true
                }
                SheetOption(label = "从文件加载字幕…", selected = false) {
                    showSubtitleSheet = false
                    subtitlePicker.launch(arrayOf("*/*"))
                }
                HorizontalDivider(Modifier.padding(horizontal = 24.dp, vertical = 4.dp))
                SubtitleSizeOptions()
                SheetOption(label = "手动输入延迟…", selected = false) {
                    showSubtitleSheet = false
                    showSubtitleDelayDialog = true
                }
                SubtitleDelayOptions(
                    delayMs = state.subtitleDelayMs,
                    baseMs = state.subtitleDelayBaseMs,
                    onDelayChange = viewModel::setSubtitleDelay
                )
            }
        }
    }

    // 手动输入字幕延迟基准值
    if (showSubtitleDelayDialog) {
        SubtitleDelayInputDialog(
            baseMs = state.subtitleDelayBaseMs,
            onDismiss = { showSubtitleDelayDialog = false },
            onConfirm = {
                viewModel.setSubtitleDelayBase(it)
                showSubtitleDelayDialog = false
            }
        )
    }

    // 在线字幕搜索：选中后下载到本地并立即加载
    if (showOnlineSubtitleSheet) {
        OnlineSubtitleSheet(
            state = state,
            initialQuery = OnlineSubtitles.suggestQuery(state.title),
            onSearch = viewModel::searchOnlineSubtitles,
            onDownload = viewModel::downloadOnlineSubtitle,
            onDismiss = {
                showOnlineSubtitleSheet = false
                viewModel.clearOnlineSubtitles()
            },
            onApplied = {
                showOnlineSubtitleSheet = false
                viewModel.clearOnlineSubtitles()
                gestureHint = GestureHint(GestureType.INFO, "已加载字幕")
            }
        )
    }

    // 播放列表
    if (showPlaylistSheet) {
        ModalBottomSheet(onDismissRequest = { showPlaylistSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp)
            ) {
                SheetTitle(
                    if (state.itemCount > 0) {
                        "播放列表 ${state.itemIndex + 1}/${state.itemCount}"
                    } else {
                        "播放列表"
                    }
                )
                if (state.queue.isEmpty()) {
                    Text(
                        text = "当前没有播放队列",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                        itemsIndexed(state.queue) { index, entry ->
                            val current = index == state.itemIndex
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .combinedClickable(
                                        onClick = {
                                            showPlaylistSheet = false
                                            viewModel.jumpTo(index)
                                        },
                                        onLongClick = {
                                            val clipboard = context.getSystemService(
                                                Context.CLIPBOARD_SERVICE
                                            ) as? ClipboardManager
                                            clipboard?.setPrimaryClip(
                                                ClipData.newPlainText(
                                                    ERROR_CLIP_LABEL,
                                                    entry.uri
                                                )
                                            )
                                        }
                                    )
                                    .padding(horizontal = 24.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(28.dp)
                                )
                                Text(
                                    text = entry.title.ifBlank {
                                        entry.uri.substringAfterLast('/')
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (current) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (current) {
                                    Icon(
                                        Icons.Rounded.PlayArrow,
                                        contentDescription = "正在播放",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 画面比例
    if (showAspectSheet) {
        ModalBottomSheet(onDismissRequest = { showAspectSheet = false }) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp)
            ) {
                SheetTitle("画面比例")
                SheetHint("长按画面比例按钮后上下滑动，可逐个切换比例")
                SheetOption("适应屏幕", state.aspectMode == 0) {
                    viewModel.setAspectMode(0)
                    zoom = 1f
                    showAspectSheet = false
                }
                SheetOption("裁剪填充", state.aspectMode == 1) {
                    viewModel.setAspectMode(1)
                    zoom = 1f
                    showAspectSheet = false
                }
                SheetOption("拉伸填充", state.aspectMode == 2) {
                    viewModel.setAspectMode(2)
                    zoom = 1f
                    showAspectSheet = false
                }
                SheetOption("16:9 宽屏", state.aspectMode == 3) {
                    viewModel.setAspectMode(3)
                    zoom = 1f
                    showAspectSheet = false
                }
                SheetOption("4:3 经典", state.aspectMode == 4) {
                    viewModel.setAspectMode(4)
                    zoom = 1f
                    showAspectSheet = false
                }
                SheetOption("3:2 相机", state.aspectMode == 5) {
                    viewModel.setAspectMode(5)
                    zoom = 1f
                    showAspectSheet = false
                }
                SheetOption("1:1 方形", state.aspectMode == 6) {
                    viewModel.setAspectMode(6)
                    zoom = 1f
                    showAspectSheet = false
                }
                SheetOption("9:16 竖屏", state.aspectMode == 7) {
                    viewModel.setAspectMode(7)
                    zoom = 1f
                    showAspectSheet = false
                }
                SheetOption("21:9 超宽", state.aspectMode == 8) {
                    viewModel.setAspectMode(8)
                    zoom = 1f
                    showAspectSheet = false
                }
                SheetOption("自定义比例…", state.aspectMode == 9) {
                    showCustomRatioDialog = true
                }
                SheetOption("重置缩放", false) {
                    zoom = 1f
                    showAspectSheet = false
                }
            }
        }
    }

    // 自定义画面比例
    if (showCustomRatioDialog) {
        // 默认留空，由用户按需输入，不预填上次的比例
        var widthText by remember { mutableStateOf("") }
        var heightText by remember { mutableStateOf("") }
        val valid = widthText.toIntOrNull()?.let { it in 1..999 } == true &&
            heightText.toIntOrNull()?.let { it in 1..999 } == true
        AlertDialog(
            onDismissRequest = { showCustomRatioDialog = false },
            title = { Text("自定义画面比例") },
            text = {
                Column {
                    Text(
                        text = "输入视频画面的宽高比，例如 16 : 9",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = widthText,
                            onValueChange = { widthText = it.filter(Char::isDigit).take(3) },
                            label = { Text("宽") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        Text(":")
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { heightText = it.filter(Char::isDigit).take(3) },
                            label = { Text("高") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = valid,
                    onClick = {
                        val w = widthText.toIntOrNull() ?: return@TextButton
                        val h = heightText.toIntOrNull() ?: return@TextButton
                        viewModel.setCustomAspect(w, h)
                        zoom = 1f
                        showCustomRatioDialog = false
                        showAspectSheet = false
                    }
                ) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomRatioDialog = false }) { Text("取消") }
            }
        )
    }
}

/** 只旋转视频画面（Surface），UI 方向保持不变；90/270 度时交换宽高 */
private fun Modifier.rotateSurface(degrees: Int): Modifier {
    if (degrees % 180 == 0) {
        return this.graphicsLayer { rotationZ = degrees.toFloat() }
    }
    return this
        .layout { measurable, constraints ->
            val swapped = Constraints(
                minWidth = constraints.minHeight,
                maxWidth = constraints.maxHeight,
                minHeight = constraints.minWidth,
                maxHeight = constraints.maxWidth
            )
            val placeable = measurable.measure(swapped)
            layout(placeable.height, placeable.width) {
                placeable.place(
                    x = -(placeable.width - placeable.height) / 2,
                    y = -(placeable.height - placeable.width) / 2
                )
            }
        }
        .graphicsLayer { rotationZ = degrees.toFloat() }
}

@Composable
private fun SheetTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
    )
}

/** 弹窗里的长按快捷操作提示，与字幕弹窗的说明风格保持一致 */
@Composable
private fun SheetHint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 2.dp)
    )
}

private val ONLINE_SUBTITLE_PROVIDERS = listOf(
    OnlineSubtitleSource.XUNLEI,
    OnlineSubtitleSource.OPEN_SUBTITLES
)

private val ONLINE_SUBTITLE_LANGUAGES = listOf(
    "chi" to "简体",
    "zht" to "繁体",
    "eng" to "英文",
    "jpn" to "日文",
    "" to "全部"
)

/** 在线字幕：搜索、选择并下载到本地加载 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OnlineSubtitleSheet(
    state: PlayerUiState,
    initialQuery: String,
    onSearch: (String, String, OnlineSubtitleSource) -> Unit,
    onDownload: suspend (OnlineSubtitle) -> Boolean,
    onDismiss: () -> Unit,
    onApplied: () -> Unit
) {
    var query by remember { mutableStateOf(initialQuery) }
    var language by remember { mutableStateOf("chi") }
    var provider by remember { mutableStateOf(OnlineSubtitleSource.XUNLEI) }
    var searched by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // 打开时按当前片名自动搜索一次，用户改关键词后可手动重搜
    LaunchedEffect(Unit) {
        if (query.isNotBlank()) {
            searched = true
            onSearch(query, language, provider)
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                // 条件区固定在顶部，结果区单独滚动；固定占屏幕大部分高度，小屏也能看全
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
                .imePadding()
        ) {
            SheetTitle("查找在线字幕")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 来源：窄屏上横向滚动，不会折行挤占高度
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "来源",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ONLINE_SUBTITLE_PROVIDERS.forEach { item ->
                        SubtitleChoiceChip(
                            label = item.label,
                            selected = provider == item,
                            onClick = {
                                if (provider != item) {
                                    provider = item
                                    if (searched) onSearch(query, language, item)
                                }
                            }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text("片名关键词") },
                        // 片名可能很长：允许折成多行，光标和选择手柄能拖到文字末尾
                        minLines = 1,
                        maxLines = 3,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                searched = true
                                onSearch(query, language, provider)
                            }
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    TextButton(
                        enabled = !state.onlineSubtitleLoading && !state.onlineSubtitleDownloading,
                        onClick = {
                            searched = true
                            onSearch(query, language, provider)
                        }
                    ) { Text("搜索") }
                }
                if (provider == OnlineSubtitleSource.OPEN_SUBTITLES) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "语言",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        ONLINE_SUBTITLE_LANGUAGES.forEach { (id, label) ->
                            SubtitleChoiceChip(
                                label = label,
                                selected = language == id,
                                onClick = {
                                    if (language != id) {
                                        language = id
                                        if (searched) onSearch(query, id, provider)
                                    }
                                }
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            when {
                state.onlineSubtitleLoading -> OnlineSubtitleStatus("正在搜索字幕…")
                state.onlineSubtitleDownloading -> OnlineSubtitleStatus("正在下载字幕…")
            }
            if (state.onlineSubtitles.isEmpty()) {
                val message = state.onlineSubtitleError
                    ?: if (searched && !state.onlineSubtitleLoading) {
                        "没有找到匹配的字幕，可以换个片名或语言试试"
                    } else {
                        null
                    }
                if (message != null) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.onlineSubtitleError != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
            } else {
                Text(
                    text = "找到 ${state.onlineSubtitles.size} 条字幕，点击任意一条下载并加载",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 4.dp)
                )
                LazyColumn(modifier = Modifier.weight(1f)) {
                    itemsIndexed(state.onlineSubtitles) { _, item ->
                        OnlineSubtitleRow(
                            item = item,
                            enabled = !state.onlineSubtitleDownloading,
                            onClick = {
                                scope.launch { if (onDownload(item)) onApplied() }
                            }
                        )
                        HorizontalDivider(Modifier.padding(horizontal = 24.dp))
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

/** 字幕来源 / 语言选择胶囊 */
@Composable
private fun SubtitleChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun OnlineSubtitleRow(item: OnlineSubtitle, enabled: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        Text(
            text = item.fileName,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = listOfNotNull(
                item.languageName.ifBlank { item.source.label },
                item.format.uppercase(),
                if (item.downloads > 0) "下载 ${item.downloads}" else null
            ).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun OnlineSubtitleStatus(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
    ) {
        androidx.compose.material3.CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            strokeWidth = 2.dp
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** 字幕字号，选择后立即生效并持久化 */
@Composable
private fun SubtitleSizeOptions() {
    val settings by SettingsRepository.state.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        Text("字幕大小", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("小", "中", "大", "特大").forEachIndexed { index, label ->
                val selected = settings.subtitleSize == index
                Surface(
                    onClick = { SettingsRepository.setSubtitleSize(index) },
                    shape = RoundedCornerShape(50),
                    color = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

/** 字幕时间点微调：正数让字幕更晚出现，负数更早 */
@Composable
private fun SubtitleDelayOptions(
    delayMs: Long,
    baseMs: Long,
    onDelayChange: (Long) -> Unit
) {
    // 拖动时只更新滑块的临时值，松手后再应用（Media3 应用偏移需要重新定位解码）
    var sliderSeconds by remember(delayMs) { mutableFloatStateOf(delayMs / 1000f) }
    val previewMs = (sliderSeconds * 1000f).roundToInt().toLong()
    // 手动输入的基准值：滑块与长按滑动都在基准 ±10 秒内调节
    val baseSeconds = baseMs / 1000f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "字幕延迟",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = formatSubtitleDelay(previewMs),
                style = MaterialTheme.typography.titleSmall
            )
            if (delayMs != baseMs) {
                TextButton(onClick = { onDelayChange(baseMs) }) {
                    Text("重置")
                }
            }
        }
        Slider(
            value = sliderSeconds.coerceIn(baseSeconds - 10f, baseSeconds + 10f),
            onValueChange = { sliderSeconds = (it * 10f).roundToInt() / 10f },
            onValueChangeFinished = {
                onDelayChange((sliderSeconds * 1000f).roundToInt().toLong())
            },
            valueRange = (baseSeconds - 10f)..(baseSeconds + 10f)
        )
        Text(
            text = "以基准 ${formatSubtitleDelay(baseMs)} 为中心，上下 10 秒内拖动，松手生效；" +
                "点上方「手动输入延迟」可修改基准",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** 手动输入字幕延迟基准值 */
@Composable
private fun SubtitleDelayInputDialog(
    baseMs: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    // 每次打开都按当前基准重新初始化
    var text by remember { mutableStateOf(formatSecondsInput(baseMs)) }
    val inputMs = text.trim().toFloatOrNull()?.times(1000f)?.roundToInt()?.toLong()
    // 步进按钮：在当前输入值上 ±0.5 秒
    val stepBy: (Long) -> Unit = { delta ->
        val current = text.trim().toFloatOrNull()?.times(1000f)?.roundToInt()?.toLong() ?: 0L
        val next = (current + delta).coerceIn(-300_000L, 300_000L)
        text = "%.1f".format(next / 1000f)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("手动输入字幕延迟") },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("基准偏移") },
                    suffix = { Text("秒") },
                    placeholder = { Text("如 30 / -0.5") },
                    // 数字键盘没有负号，用 ± 切换正负
                    trailingIcon = {
                        Text(
                            text = "±",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier
                                .clickable {
                                    text = when {
                                        text.startsWith("-") -> text.removePrefix("-")
                                        text.isBlank() -> "-"
                                        else -> "-$text"
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RepeatStepButton(
                        label = "−0.5 秒",
                        onStep = { stepBy(-500L) },
                        modifier = Modifier.weight(1f)
                    )
                    RepeatStepButton(
                        label = "+0.5 秒",
                        onStep = { stepBy(500L) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = "正数字幕延后出现，负数提前；点按钮按 0.5 秒步进，长按连续调整；" +
                        "滑块与长按字幕按钮滑动都在此基准上下 10 秒内调节",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = inputMs != null,
                onClick = { inputMs?.let(onConfirm) }
            ) { Text("应用") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

/** 步进按钮：点一下走一步，按住不放则连续走步 */
@Composable
private fun RepeatStepButton(
    label: String,
    onStep: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val latestStep by rememberUpdatedState(onStep)
    // 长按已进入连续步进后，松手时按钮自带的点击不再重复加一次
    var repeating by remember { mutableStateOf(false) }
    LaunchedEffect(pressed) {
        if (!pressed) return@LaunchedEffect
        repeating = false
        delay(400)
        repeating = true
        while (true) {
            latestStep()
            delay(120)
        }
    }
    Button(
        onClick = {
            if (!repeating) latestStep()
            repeating = false
        },
        modifier = modifier,
        interactionSource = interaction
    ) { Text(label) }
}

/** 手动输入框显示用：0 时留空，其余显示一位小数的秒数 */
private fun formatSecondsInput(delayMs: Long): String =
    if (delayMs == 0L) "" else "%.1f".format(delayMs / 1000f)

private fun formatSubtitleDelay(delayMs: Long): String {
    val seconds = delayMs / 1000f
    return when {
        delayMs > 0 -> "+%.1fs".format(seconds)
        delayMs < 0 -> "%.1fs".format(seconds)
        else -> "0.0s"
    }
}

/** 固定画面比例：0 适应、1 裁剪、2 拉伸，3 起为具体比例，9 为自定义 */
private fun aspectRatioFor(mode: Int, customWidth: Int, customHeight: Int): Float? = when (mode) {
    3 -> 16f / 9f
    4 -> 4f / 3f
    5 -> 3f / 2f
    6 -> 1f
    7 -> 9f / 16f
    8 -> 21f / 9f
    9 -> customWidth.toFloat() / customHeight
    else -> null
}

@Composable
private fun SheetOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge
        )
        if (selected) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private fun queryDisplayName(context: Context, uri: Uri): String = try {
    context.contentResolver.query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null
    )?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    } ?: uri.lastPathSegment ?: "外挂字幕"
} catch (_: Exception) {
    uri.lastPathSegment ?: "外挂字幕"
}

/** 左上角的已播放时间 / 总时长，参考 MX Player 的播放信息显示 */
@Composable
private fun PlaybackTimeInfo(positionMs: Long, durationMs: Long, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0x66000000))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = formatDuration(positionMs),
            color = Color.White,
            style = MaterialTheme.typography.labelMedium
        )
        if (durationMs > 0) {
            Text(
                text = "/ ${formatDuration(durationMs)}",
                color = Color.White.copy(alpha = 0.75f),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

/** 右上角的电量与系统时间 */
@Composable
private fun DeviceInfoOverlay(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var clock by remember { mutableStateOf("") }
    var battery by remember { mutableIntStateOf(-1) }
    var charging by remember { mutableStateOf(false) }

    // 插拔电源由系统广播即时通知，收到后立刻重读电量与充电状态
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))?.let {
                    battery = batteryPercent(it)
                    charging = isCharging(it)
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose { context.unregisterReceiver(receiver) }
    }

    // 兜底轮询：个别机型不派发电源广播，每 30 秒对一次电量与充电状态
    LaunchedEffect(Unit) {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        while (true) {
            context.registerReceiver(null, filter)?.let {
                battery = batteryPercent(it)
                charging = isCharging(it)
            }
            delay(30_000)
        }
    }

    LaunchedEffect(Unit) {
        val format = SimpleDateFormat("HH:mm", Locale.getDefault())
        while (true) {
            clock = format.format(Date())
            // 时钟按分钟变化，10 秒轮询足够且不费电
            delay(10_000)
        }
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0x66000000))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (battery >= 0) {
            // 充电中才显示闪电图标，未充电时保持原样
            if (charging) {
                Icon(
                    imageVector = Icons.Rounded.BatteryChargingFull,
                    contentDescription = "充电中",
                    tint = Color(0xFF7ED37E),
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = "$battery%",
                color = Color.White,
                style = MaterialTheme.typography.labelMedium
            )
        }
        if (clock.isNotEmpty()) {
            Text(
                text = clock,
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

/** 从电量广播中读取剩余电量百分比，读取失败返回 -1 */
private fun batteryPercent(intent: Intent): Int {
    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
    return if (level >= 0 && scale > 0) level * 100 / scale else -1
}

/** 是否正在充电：已插入电源即视为充电中，个别设备再看充电状态 */
private fun isCharging(intent: Intent): Boolean {
    val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
    if (plugged != 0) return true
    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
    return status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
}
