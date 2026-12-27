package com.example.ui.player

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import java.net.URI
import com.example.R
import com.example.data.model.StreamItem
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.QualityBadge
import com.example.ui.components.StreamPosterArtwork
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UzTurquoise
import kotlinx.coroutines.delay

enum class VideoQualityPreset(val label: String, val maxWidth: Int, val maxHeight: Int, val minBitrate: Int) {
    AUTO("HD Avto", 1920, 1080, 0),
    FHD_1080("1080p", 1920, 1080, 2_500_000),
    HD_720("720p", 1280, 720, 1_000_000),
    SD_480("480p", 854, 480, 0),
}

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(
    item: StreamItem,
    startPositionMs: Long,
    queueItems: List<StreamItem>,
    isFavorite: Boolean,
    onClose: () -> Unit,
    onSelectStream: (StreamItem) -> Unit,
    onToggleFavorite: () -> Unit,
    onSaveProgress: (StreamItem, Long, Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isFullscreen by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var isPlaying by remember { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var hasError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var errorReasonUz by remember { mutableStateOf<String?>(null) }
    var retryStage by remember(item.id) { mutableIntStateOf(0) }
    var usingFallback by remember(item.id) { mutableStateOf(false) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var resizeMode by remember { mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    var playbackSpeed by remember { mutableFloatStateOf(1f) }
    var selectedQuality by remember { mutableStateOf(VideoQualityPreset.FHD_1080) }
    var videoResolutionLabel by remember(item.id) { mutableStateOf(item.qualityBadge) }
    val speeds = remember { listOf(0.5f, 1.0f, 1.25f, 1.5f, 2.0f) }

    val activeUrl = if (usingFallback && !item.fallbackUrl.isNullOrBlank()) {
        item.fallbackUrl
    } else {
        item.streamUrl
    }

    val trackSelector = remember(context) {
        DefaultTrackSelector(context).apply {
            parameters = buildUponParameters()
                .setViewportSizeToPhysicalDisplaySize(context, true)
                .setMaxVideoSize(1920, 1080)
                .setAllowVideoMixedMimeTypeAdaptiveness(true)
                .setAllowVideoNonSeamlessAdaptiveness(true)
                .setAllowAudioMixedMimeTypeAdaptiveness(true)
                .setPreferredAudioLanguage("uz")
                .build()
        }
    }

    val exoPlayer = remember(context) {
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ 20_000,
                /* maxBufferMs = */ 60_000,
                /* bufferForPlaybackMs = */ 2_500,
                /* bufferForPlaybackAfterRebufferMs = */ 5_000,
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .setBackBuffer(10_000, true)
            .build()

        val renderersFactory = DefaultRenderersFactory(context)
            .setEnableDecoderFallback(true)
            .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER)

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()

        ExoPlayer.Builder(context, renderersFactory)
            .setTrackSelector(trackSelector)
            .setLoadControl(loadControl)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()
    }

    // Apply selected video quality constraints cleanly without breaking lower-res live channels
    LaunchedEffect(selectedQuality) {
        val builder = trackSelector.buildUponParameters()
            .setMaxVideoSize(selectedQuality.maxWidth, selectedQuality.maxHeight)
            .setForceHighestSupportedBitrate(selectedQuality == VideoQualityPreset.FHD_1080)
        if (selectedQuality == VideoQualityPreset.SD_480) {
            builder.clearVideoSizeConstraints().setMaxVideoSize(854, 480)
        }
        trackSelector.parameters = builder.build()
    }

    LaunchedEffect(activeUrl, item.id, retryStage) {
        hasError = false
        errorMessage = null
        errorReasonUz = null
        isBuffering = true

        val userAgent = when {
            retryStage == 0 && !item.userAgent.isNullOrBlank() -> item.userAgent
            retryStage == 0 -> CHROME_MOBILE_UA
            else -> VLC_UA
        }
        val refererHeader = when {
            !item.referrer.isNullOrBlank() -> item.referrer
            retryStage >= 1 -> originFromUrl(activeUrl)
            else -> null
        }

        val httpFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(12_000)
            .setReadTimeoutMs(18_000)
            .setUserAgent(userAgent)
        if (!refererHeader.isNullOrBlank()) {
            httpFactory.setDefaultRequestProperties(
                mapOf(
                    "Referer" to refererHeader,
                    "Origin" to refererHeader.trimEnd('/'),
                )
            )
        }

        val mediaItemBuilder = MediaItem.Builder().setUri(activeUrl)
        val isHls = activeUrl.contains(".m3u8", ignoreCase = true) ||
            activeUrl.contains(".ism/.m3u8", ignoreCase = true) ||
            activeUrl.contains("m3u8", ignoreCase = true)
        if (isHls) {
            mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
        }
        val mediaItem = mediaItemBuilder.build()
        val mediaSource = if (isHls) {
            HlsMediaSource.Factory(httpFactory)
                .setAllowChunklessPreparation(true)
                .createMediaSource(mediaItem)
        } else {
            DefaultMediaSourceFactory(httpFactory).createMediaSource(mediaItem)
        }

        exoPlayer.setMediaSource(mediaSource)
        if (!item.isLive && !usingFallback && startPositionMs > 0L && retryStage == 0) {
            exoPlayer.seekTo(startPositionMs)
        }
        exoPlayer.playbackParameters = exoPlayer.playbackParameters.withSpeed(playbackSpeed)
        exoPlayer.volume = if (isMuted) 0f else 1f
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    DisposableEffect(exoPlayer, item.id) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    hasError = false
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onVideoSizeChanged(videoSize: androidx.media3.common.VideoSize) {
                if (videoSize.height > 0) {
                    videoResolutionLabel = when {
                        videoSize.height >= 2160 -> "4K"
                        videoSize.height >= 1000 -> "1080p HD"
                        videoSize.height >= 700 -> "720p HD"
                        else -> "${videoSize.height}p"
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                val httpCode = findHttpStatusCode(error)
                val isHttpBlock = error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS

                // Smart automatic retry with VLC User-Agent + Origin Referer before surfacing error
                if (isHttpBlock && retryStage == 0 && (httpCode == null || httpCode in listOf(403, 406, 400, 429))) {
                    retryStage = 1
                    return
                }
                // Automatic fallback stream switch if available
                if (!item.fallbackUrl.isNullOrBlank() && !usingFallback) {
                    usingFallback = true
                    retryStage = 0
                    return
                }

                hasError = true
                isBuffering = false
                errorMessage = if (httpCode != null) "${error.errorCodeName} (HTTP $httpCode)" else error.errorCodeName
                errorReasonUz = when (httpCode) {
                    401 -> "Ushbu kanal pullik avtorizatsiya talab qiladi."
                    403 -> "Server kirishni chekladi (geo-blok yoki vaqtinchalik himoya)."
                    404 -> "Kanal oqim manzili eskirgan yoki serverdan o‘chirilgan."
                    451 -> "Bu kanal hududingizda cheklangan."
                    in 500..599 -> "Kanal serveri vaqtincha nosoz."
                    else -> null
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            onSaveProgress(item, exoPlayer.currentPosition, exoPlayer.duration.coerceAtLeast(0L))
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> exoPlayer.pause()
                Lifecycle.Event.ON_STOP -> onSaveProgress(item, exoPlayer.currentPosition, exoPlayer.duration.coerceAtLeast(0L))
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(isFullscreen) {
        activity?.let { act ->
            val controller = WindowCompat.getInsetsController(act.window, view)
            if (isFullscreen) {
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            activity?.let { act ->
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                WindowCompat.getInsetsController(act.window, view).show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    LaunchedEffect(controlsVisible, isPlaying, hasError) {
        if (controlsVisible && isPlaying && !hasError) {
            delay(4000L)
            controlsVisible = false
        }
    }

    BackHandler {
        if (isFullscreen) {
            isFullscreen = false
        } else {
            onClose()
        }
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("video_player_screen"),
    ) {
        Box(
            modifier = if (isFullscreen) {
                Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            } else {
                Modifier
                    .fillMaxWidth()
                    .padding(top = statusBarTop)
                    .aspectRatio(16f / 9f)
                    .background(Color.Black)
            }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { controlsVisible = !controlsVisible },
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        keepScreenOn = true
                        setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                        player = exoPlayer
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                        )
                    }
                },
                update = { playerView ->
                    playerView.player = exoPlayer
                    playerView.resizeMode = resizeMode
                },
                modifier = Modifier.fillMaxSize(),
            )

            if (isBuffering && !hasError) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(44.dp),
                    color = CinemaCrimson,
                    strokeWidth = 3.dp,
                )
            }

            if (hasError) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.88f))
                        .padding(18.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = CinemaGold,
                            modifier = Modifier.size(36.dp),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.player_error_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                        )
                        Text(
                            text = errorReasonUz ?: stringResource(R.string.player_error_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                        if (errorMessage != null) {
                            Text(
                                text = errorMessage ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    hasError = false
                                    isBuffering = true
                                    retryStage = if (retryStage == 0) 1 else 0
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(stringResource(R.string.player_retry))
                            }
                            if (queueItems.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = { onSelectStream(queueItems.first()) },
                                    border = BorderStroke(1.dp, UzTurquoise),
                                    modifier = Modifier.height(48.dp),
                                ) {
                                    Text("Keyingi kanal", color = UzTurquoise)
                                }
                            } else if (!item.fallbackUrl.isNullOrBlank() && !usingFallback) {
                                OutlinedButton(
                                    onClick = { usingFallback = true },
                                    border = BorderStroke(1.dp, UzTurquoise),
                                    modifier = Modifier.height(48.dp),
                                ) {
                                    Text(stringResource(R.string.player_try_fallback), color = UzTurquoise)
                                }
                            }
                        }
                    }
                }
            }

            // Custom Controls Overlay — scoped state stops full-screen 500ms recomposition!
            androidx.compose.animation.AnimatedVisibility(
                visible = controlsVisible && !hasError,
                enter = fadeIn(tween(120)),
                exit = fadeOut(tween(120)),
                modifier = Modifier.fillMaxSize(),
            ) {
                PlayerControlsOverlay(
                    exoPlayer = exoPlayer,
                    item = item,
                    durationMs = durationMs,
                    isPlaying = isPlaying,
                    isMuted = isMuted,
                    isFullscreen = isFullscreen,
                    playbackSpeed = playbackSpeed,
                    selectedQuality = selectedQuality,
                    videoResolutionLabel = videoResolutionLabel,
                    onBack = { if (isFullscreen) isFullscreen = false else onClose() },
                    onTogglePlayPause = { if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play() },
                    onCycleResize = {
                        resizeMode = when (resizeMode) {
                            AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                            AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                            else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                        }
                    },
                    onToggleMute = {
                        isMuted = !isMuted
                        exoPlayer.volume = if (isMuted) 0f else 1f
                    },
                    onCycleSpeed = {
                        val nextIdx = (speeds.indexOf(playbackSpeed) + 1) % speeds.size
                        playbackSpeed = speeds[nextIdx]
                        exoPlayer.playbackParameters = exoPlayer.playbackParameters.withSpeed(playbackSpeed)
                    },
                    onCycleQuality = {
                        val next = (selectedQuality.ordinal + 1) % VideoQualityPreset.entries.size
                        selectedQuality = VideoQualityPreset.entries[next]
                    },
                    onToggleFullscreen = { isFullscreen = !isFullscreen },
                )
            }
        }

        if (!isFullscreen) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = navBarBottom + 24.dp),
            ) {
                item(key = "now_playing_info") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (item.isLive) LivePulseBadge()
                                    Text(
                                        text = item.category,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = UzTurquoise,
                                    )
                                    QualityBadge(text = videoResolutionLabel)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary,
                                )
                            }
                            IconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier.testTag("player_favorite_button"),
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = stringResource(R.string.cd_favorite),
                                    tint = if (isFavorite) CinemaGold else TextPrimary,
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = item.description.ifBlank { item.subtitle },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = ObsidianCard,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(0.5.dp, ObsidianOutline),
                                modifier = Modifier.clickable {
                                    val next = (selectedQuality.ordinal + 1) % VideoQualityPreset.entries.size
                                    selectedQuality = VideoQualityPreset.entries[next]
                                },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Rounded.HighQuality, contentDescription = null, tint = UzTurquoise, modifier = Modifier.size(16.dp))
                                    Text("Sifat: ${selectedQuality.label}", style = MaterialTheme.typography.labelMedium, color = UzTurquoise)
                                }
                            }
                            if (!item.isLive) {
                                Surface(
                                    color = ObsidianCard,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(0.5.dp, ObsidianOutline),
                                    modifier = Modifier.clickable {
                                        val nextIdx = (speeds.indexOf(playbackSpeed) + 1) % speeds.size
                                        playbackSpeed = speeds[nextIdx]
                                        exoPlayer.playbackParameters = exoPlayer.playbackParameters.withSpeed(playbackSpeed)
                                    },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(Icons.Rounded.Speed, contentDescription = null, tint = CinemaGold, modifier = Modifier.size(15.dp))
                                        Text("${playbackSpeed}x", style = MaterialTheme.typography.labelMedium, color = CinemaGold)
                                    }
                                }
                            }
                        }
                    }
                }

                if (queueItems.isNotEmpty()) {
                    item(key = "queue_header") {
                        Text(
                            text = if (item.isLive) "Boshqa jonli kanallar" else "Keyingi filmlar",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 10.dp),
                        )
                    }

                    items(
                        items = queueItems,
                        key = { "q_${it.id}" },
                        contentType = { "queue_row" },
                    ) { nextItem ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 5.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectStream(nextItem) },
                            color = ObsidianCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.5.dp, ObsidianOutline),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 86.dp, height = 52.dp)
                                        .clip(RoundedCornerShape(10.dp)),
                                ) {
                                    StreamPosterArtwork(item = nextItem, modifier = Modifier.fillMaxSize())
                                    if (nextItem.isLive) {
                                        LivePulseBadge(
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(4.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = nextItem.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = nextItem.subtitle.ifBlank { nextItem.category },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(R.string.action_watch_now),
                                    tint = CinemaCrimson,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerControlsOverlay(
    exoPlayer: ExoPlayer,
    item: StreamItem,
    durationMs: Long,
    isPlaying: Boolean,
    isMuted: Boolean,
    isFullscreen: Boolean,
    playbackSpeed: Float,
    selectedQuality: VideoQualityPreset,
    videoResolutionLabel: String,
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onCycleResize: () -> Unit,
    onToggleMute: () -> Unit,
    onCycleSpeed: () -> Unit,
    onCycleQuality: () -> Unit,
    onToggleFullscreen: () -> Unit,
) {
    // Only ticks while controls overlay is visible — ZERO wasted recompositions during playback!
    var currentPosMs by remember { mutableLongStateOf(exoPlayer.currentPosition.coerceAtLeast(0L)) }
    LaunchedEffect(exoPlayer, isPlaying, item.isLive) {
        if (!item.isLive) {
            while (true) {
                currentPosMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                delay(500L)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 0.72f),
                    0.35f to Color.Black.copy(alpha = 0.25f),
                    0.65f to Color.Black.copy(alpha = 0.25f),
                    1f to Color.Black.copy(alpha = 0.85f),
                )
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("player_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = Color.White,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.subtitle.ifBlank { item.category },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.75f),
                    maxLines = 1,
                )
            }
            IconButton(onClick = onCycleQuality) {
                Icon(
                    imageVector = Icons.Rounded.HighQuality,
                    contentDescription = "Sifat: ${selectedQuality.label}",
                    tint = if (selectedQuality == VideoQualityPreset.FHD_1080) UzTurquoise else Color.White,
                )
            }
            IconButton(onClick = onCycleResize) {
                Icon(
                    imageVector = Icons.Rounded.AspectRatio,
                    contentDescription = stringResource(R.string.cd_resize),
                    tint = Color.White,
                )
            }
            IconButton(onClick = onToggleMute) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = stringResource(R.string.cd_mute),
                    tint = Color.White,
                )
            }
        }

        Row(
            modifier = Modifier.align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!item.isLive) {
                IconButton(
                    onClick = { exoPlayer.seekTo((exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)) },
                    modifier = Modifier.size(52.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay10,
                        contentDescription = stringResource(R.string.cd_seek_back),
                        tint = Color.White,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(CinemaCrimson.copy(alpha = 0.92f))
                    .clickable(onClick = onTogglePlayPause)
                    .testTag("player_play_pause_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.cd_play_pause),
                    tint = Color.White,
                    modifier = Modifier.size(36.dp),
                )
            }

            if (!item.isLive) {
                IconButton(
                    onClick = {
                        val target = exoPlayer.currentPosition + 10_000L
                        exoPlayer.seekTo(if (durationMs > 0L) target.coerceAtMost(durationMs) else target)
                    },
                    modifier = Modifier.size(52.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Forward10,
                        contentDescription = stringResource(R.string.cd_seek_forward),
                        tint = Color.White,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            if (!item.isLive && durationMs > 0L) {
                Slider(
                    value = currentPosMs.toFloat().coerceIn(0f, durationMs.toFloat()),
                    onValueChange = { value ->
                        currentPosMs = value.toLong()
                        exoPlayer.seekTo(value.toLong())
                    },
                    valueRange = 0f..durationMs.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = CinemaCrimson,
                        activeTrackColor = CinemaCrimson,
                        inactiveTrackColor = Color.White.copy(alpha = 0.3f),
                    ),
                    modifier = Modifier.height(24.dp),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (item.isLive) LivePulseBadge() else Text(
                        text = "${formatDuration(currentPosMs)} / ${formatDuration(durationMs)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                    )
                    QualityBadge(text = videoResolutionLabel)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!item.isLive) {
                        Text(
                            text = "${playbackSpeed}x",
                            style = MaterialTheme.typography.labelLarge,
                            color = CinemaGold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onCycleSpeed)
                                .padding(horizontal = 10.dp, vertical = 14.dp),
                        )
                    }
                    IconButton(
                        onClick = onToggleFullscreen,
                        modifier = Modifier.testTag("player_fullscreen_button"),
                    ) {
                        Icon(
                            imageVector = if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                            contentDescription = stringResource(R.string.cd_fullscreen),
                            tint = Color.White,
                        )
                    }
                }
            }
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    val hours = minutes / 60L
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes % 60L, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private const val CHROME_MOBILE_UA =
    "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
private const val VLC_UA = "VLC/3.0.20 LibVLC/3.0.20"

private fun originFromUrl(url: String): String? = runCatching {
    val uri = URI(url)
    val scheme = uri.scheme ?: return null
    val host = uri.host ?: return null
    "$scheme://$host/"
}.getOrNull()

private fun findHttpStatusCode(error: Throwable?): Int? {
    var cursor: Throwable? = error
    var depth = 0
    while (cursor != null && depth < 6) {
        if (cursor is HttpDataSource.InvalidResponseCodeException) {
            return cursor.responseCode
        }
        cursor = cursor.cause
        depth++
    }
    return null
}
