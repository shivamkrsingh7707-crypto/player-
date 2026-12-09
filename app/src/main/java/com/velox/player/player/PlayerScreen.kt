package com.velox.player.player

import android.media.AudioManager
import android.view.Window
import androidx.annotation.OptIn as AndroidxOptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.velox.player.ui.components.TactileCard
import com.velox.player.ui.components.TactilePillChip
import com.velox.player.ui.theme.*
import com.velox.player.util.formatDuration
import kotlinx.coroutines.delay
import kotlin.math.abs

@AndroidxOptIn(UnstableApi::class)
enum class ResizeModeOption(val label: String, val mode: Int) {
    FIT("Fit", AspectRatioFrameLayout.RESIZE_MODE_FIT),
    FILL("Fill", AspectRatioFrameLayout.RESIZE_MODE_FILL),
    ZOOM("Zoom", AspectRatioFrameLayout.RESIZE_MODE_ZOOM),
    FIXED_HEIGHT("16:9", AspectRatioFrameLayout.RESIZE_MODE_FIXED_HEIGHT),
    FIXED_WIDTH("4:3", AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH)
}

@OptIn(ExperimentalMaterial3Api::class)
@AndroidxOptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    player: ExoPlayer,
    audioManager: AudioManager,
    window: Window,
    isInPipMode: Boolean,
    onBack: () -> Unit,
    onToggleOrientation: () -> Unit,
    onEnterPip: () -> Unit,
    onPickExternalSubtitle: () -> Unit
) {
    var controlsVisible by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(player.isPlaying) }
    var currentPos by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var currentTitle by remember { mutableStateOf(player.mediaMetadata.title?.toString() ?: "Video") }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var resizeIndex by remember { mutableIntStateOf(0) }

    var showSpeedSheet by remember { mutableStateOf(false) }
    var showTracksSheet by remember { mutableStateOf(false) }

    var hudText by remember { mutableStateOf<String?>(null) }
    var containerSize by remember { mutableStateOf(IntSize(1, 1)) }

    var brightness by remember {
        mutableFloatStateOf(window.attributes.screenBrightness.let { if (it < 0f) 0.5f else it })
    }
    val maxVolume = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }
    var volumeLevel by remember {
        mutableFloatStateOf(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVolume)
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onMediaMetadataChanged(mediaMetadata: androidx.media3.common.MediaMetadata) {
                currentTitle = mediaMetadata.title?.toString() ?: currentTitle
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    LaunchedEffect(player) {
        while (true) {
            currentPos = player.currentPosition.coerceAtLeast(0L)
            duration = player.duration.coerceAtLeast(0L)
            delay(400L)
        }
    }

    LaunchedEffect(controlsVisible, isPlaying) {
        if (controlsVisible && isPlaying && !isLocked) {
            delay(4000L)
            controlsVisible = false
        }
    }

    LaunchedEffect(hudText) {
        if (hudText != null) {
            delay(1100L)
            hudText = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onSizeChanged { containerSize = it }
            .pointerInput(isLocked) {
                detectTapGestures(
                    onTap = { controlsVisible = !controlsVisible },
                    onDoubleTap = { offset ->
                        if (isLocked) return@detectTapGestures
                        if (offset.x < containerSize.width / 2f) {
                            val target = (player.currentPosition - 10_000L).coerceAtLeast(0L)
                            player.seekTo(target)
                            hudText = "⏪ -10s"
                        } else {
                            val target = (player.currentPosition + 10_000L).coerceAtMost(player.duration.coerceAtLeast(0L))
                            player.seekTo(target)
                            hudText = "⏩ +10s"
                        }
                    }
                )
            }
            .pointerInput(isLocked) {
                if (isLocked) return@pointerInput
                var horizontalMode = false
                var verticalMode = false
                var startX = 0f
                var seekBasePos = 0L

                detectDragGestures(
                    onDragStart = { offset ->
                        horizontalMode = false
                        verticalMode = false
                        startX = offset.x
                        seekBasePos = player.currentPosition
                    },
                    onDragEnd = {
                        horizontalMode = false
                        verticalMode = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        if (!horizontalMode && !verticalMode) {
                            if (abs(dragAmount.x) > abs(dragAmount.y)) {
                                horizontalMode = true
                            } else {
                                verticalMode = true
                            }
                        }

                        if (horizontalMode) {
                            val deltaMs = (dragAmount.x / containerSize.width.coerceAtLeast(1)) * 90_000L
                            seekBasePos = (seekBasePos + deltaMs.toLong()).coerceIn(0L, player.duration.coerceAtLeast(0L))
                            player.seekTo(seekBasePos)
                            hudText = "Seek ${formatDuration(seekBasePos)}"
                        } else if (verticalMode) {
                            val delta = -dragAmount.y / containerSize.height.coerceAtLeast(1)
                            if (startX < containerSize.width / 2f) {
                                brightness = (brightness + delta).coerceIn(0.05f, 1.0f)
                                val lp = window.attributes
                                lp.screenBrightness = brightness
                                window.attributes = lp
                                hudText = "☀ Brightness ${(brightness * 100).toInt()}%"
                            } else {
                                volumeLevel = (volumeLevel + delta).coerceIn(0f, 1f)
                                val targetVol = (volumeLevel * maxVolume).toInt()
                                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
                                hudText = "🔊 Volume ${(volumeLevel * 100).toInt()}%"
                            }
                        }
                    }
                )
            }
    ) {
        val currentResize = ResizeModeOption.entries[resizeIndex]
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    this.player = player
                    resizeMode = currentResize.mode
                }
            },
            update = { view ->
                view.resizeMode = currentResize.mode
            },
            modifier = Modifier.fillMaxSize()
        )

        AnimatedVisibility(
            visible = hudText != null && !isInPipMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                color = SlateSurface.copy(alpha = 0.92f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, WarmAmber)
            ) {
                Text(
                    text = hudText ?: "",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
            }
        }

        if (!isInPipMode) {
            AnimatedVisibility(
                visible = controlsVisible,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                if (isLocked) {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                        IconButton(
                            onClick = { isLocked = false },
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .clip(CircleShape)
                                .background(SlateSurface.copy(alpha = 0.85f))
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = "Unlock", tint = WarmAmber)
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.38f))
                            .padding(horizontal = 16.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                IconButton(onClick = onBack) {
                                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                                }
                                Text(
                                    text = currentTitle,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IconButton(onClick = { showTracksSheet = true }) {
                                    Icon(Icons.Rounded.Subtitles, contentDescription = "Tracks", tint = Color.White)
                                }
                                IconButton(onClick = { showSpeedSheet = true }) {
                                    Icon(Icons.Rounded.Speed, contentDescription = "Speed", tint = WarmAmber)
                                }
                                IconButton(onClick = onEnterPip) {
                                    Icon(Icons.Rounded.PictureInPictureAlt, contentDescription = "PiP", tint = Color.White)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { if (player.hasPreviousMediaItem()) player.seekToPreviousMediaItem() },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Prev", tint = Color.White, modifier = Modifier.size(34.dp))
                            }
                            Spacer(modifier = Modifier.width(24.dp))
                            IconButton(
                                onClick = {
                                    if (player.isPlaying) player.pause() else player.play()
                                },
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(WarmAmber)
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = TextOnAccent,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(24.dp))
                            IconButton(
                                onClick = { if (player.hasNextMediaItem()) player.seekToNextMediaItem() },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(34.dp))
                            }
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatDuration(currentPos),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Slider(
                                    value = if (duration > 0L) currentPos.toFloat() / duration.toFloat() else 0f,
                                    onValueChange = { frac ->
                                        val target = (frac * duration).toLong()
                                        player.seekTo(target)
                                        currentPos = target
                                    },
                                    colors = SliderDefaults.colors(
                                        thumbColor = WarmAmber,
                                        activeTrackColor = WarmAmber,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 8.dp)
                                )
                                Text(
                                    text = formatDuration(duration),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { isLocked = true }) {
                                    Icon(Icons.Rounded.LockOpen, contentDescription = "Lock", tint = Color.White)
                                }
                                TactilePillChip(
                                    label = currentResize.label,
                                    selected = true,
                                    accentColor = MintEmerald,
                                    onClick = {
                                        resizeIndex = (resizeIndex + 1) % ResizeModeOption.entries.size
                                        hudText = "Aspect: ${ResizeModeOption.entries[resizeIndex].label}"
                                    }
                                )
                                TactilePillChip(
                                    label = "${playbackSpeed}x",
                                    selected = playbackSpeed != 1.0f,
                                    accentColor = WarmAmber,
                                    onClick = { showSpeedSheet = true }
                                )
                                IconButton(onClick = onToggleOrientation) {
                                    Icon(Icons.Rounded.ScreenRotation, contentDescription = "Rotate", tint = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSpeedSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSpeedSheet = false },
            containerColor = SlateSurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Playback Speed",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                val speeds = listOf(0.25f, 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    speeds.take(4).forEach { spd ->
                        TactilePillChip(
                            label = "${spd}x",
                            selected = playbackSpeed == spd,
                            onClick = {
                                playbackSpeed = spd
                                player.setPlaybackSpeed(spd)
                                showSpeedSheet = false
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    speeds.drop(4).forEach { spd ->
                        TactilePillChip(
                            label = "${spd}x",
                            selected = playbackSpeed == spd,
                            onClick = {
                                playbackSpeed = spd
                                player.setPlaybackSpeed(spd)
                                showSpeedSheet = false
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showTracksSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTracksSheet = false },
            containerColor = SlateSurface,
            contentColor = TextPrimary
        ) {
            TracksBottomSheetContent(
                tracks = player.currentTracks,
                onSelectTrack = { group, trackIndex ->
                    player.trackSelectionParameters = player.trackSelectionParameters
                        .buildUpon()
                        .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, trackIndex))
                        .build()
                    showTracksSheet = false
                },
                onPickExternalSubtitle = {
                    showTracksSheet = false
                    onPickExternalSubtitle()
                }
            )
        }
    }
}

@AndroidxOptIn(UnstableApi::class)
@Composable
private fun TracksBottomSheetContent(
    tracks: Tracks,
    onSelectTrack: (Tracks.Group, Int) -> Unit,
    onPickExternalSubtitle: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Audio & Subtitles",
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        Button(
            onClick = onPickExternalSubtitle,
            colors = ButtonDefaults.buttonColors(containerColor = SoftLavender, contentColor = TextOnAccent),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.Subtitles, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Load External Subtitle (.srt / .vtt)", fontWeight = FontWeight.Bold)
        }

        val audioGroups = tracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }
        val textGroups = tracks.groups.filter { it.type == C.TRACK_TYPE_TEXT }

        if (audioGroups.isNotEmpty()) {
            Text("AUDIO TRACKS", style = MaterialTheme.typography.labelSmall)
            audioGroups.forEach { group ->
                for (i in 0 until group.length) {
                    val format = group.getTrackFormat(i)
                    val selected = group.isTrackSelected(i)
                    TactileCard(
                        borderColor = if (selected) MintEmerald else SlateBorder,
                        containerColor = if (selected) MintEmeraldBg else SlateElevated,
                        onClick = { onSelectTrack(group, i) }
                    ) {
                        Text(
                            text = format.label ?: format.language ?: "Audio Track ${i + 1}",
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (textGroups.isNotEmpty()) {
            Text("SUBTITLE TRACKS", style = MaterialTheme.typography.labelSmall)
            textGroups.forEach { group ->
                for (i in 0 until group.length) {
                    val format = group.getTrackFormat(i)
                    val selected = group.isTrackSelected(i)
                    TactileCard(
                        borderColor = if (selected) WarmAmber else SlateBorder,
                        containerColor = if (selected) WarmAmberBg else SlateElevated,
                        onClick = { onSelectTrack(group, i) }
                    ) {
                        Text(
                            text = format.label ?: format.language ?: "Subtitle ${i + 1}",
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
    }
}
