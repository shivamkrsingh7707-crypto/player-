package com.velox.player.player

import android.app.PictureInPictureParams
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Rational
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import com.velox.player.data.PlaybackPreferences
import com.velox.player.ui.theme.VeloxTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PlayerActivity : ComponentActivity() {

    companion object {
        const val EXTRA_VIDEO_TITLE = "extra_video_title"
        const val EXTRA_PLAYLIST_URIS = "extra_playlist_uris"
        const val EXTRA_PLAYLIST_TITLES = "extra_playlist_titles"
        const val EXTRA_CURRENT_INDEX = "extra_current_index"
    }

    private lateinit var player: ExoPlayer
    private lateinit var prefs: PlaybackPreferences
    private var isInPip by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        hideSystemBars()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        prefs = PlaybackPreferences(this)

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(15_000, 50_000, 1_500, 3_000)
            .build()

        player = ExoPlayer.Builder(this)
            .setLoadControl(loadControl)
            .build()

        val initialUri = intent.data
        val playlistUris = intent.getStringArrayListExtra(EXTRA_PLAYLIST_URIS)
            ?: initialUri?.let { arrayListOf(it.toString()) }
            ?: arrayListOf()
        val playlistTitles = intent.getStringArrayListExtra(EXTRA_PLAYLIST_TITLES)
            ?: arrayListOf(intent.getStringExtra(EXTRA_VIDEO_TITLE) ?: "Video")
        val startIndex = intent.getIntExtra(EXTRA_CURRENT_INDEX, 0).coerceIn(0, (playlistUris.size - 1).coerceAtLeast(0))

        if (playlistUris.isNotEmpty()) {
            val mediaItems = playlistUris.mapIndexed { index, uriStr ->
                MediaItem.Builder()
                    .setUri(Uri.parse(uriStr))
                    .setMediaId(uriStr)
                    .setMediaMetadata(
                        androidx.media3.common.MediaMetadata.Builder()
                            .setTitle(playlistTitles.getOrElse(index) { "Video" })
                            .build()
                    )
                    .build()
            }
            player.setMediaItems(mediaItems, startIndex, 0L)
            player.prepare()
            lifecycleScope.launch {
                val savedPos = prefs.getPosition(playlistUris[startIndex])
                if (savedPos > 2000L) player.seekTo(savedPos)
                player.playWhenReady = true
            }
        }

        val audioManager = getSystemService(AUDIO_SERVICE) as AudioManager

        setContent {
            VeloxTheme {
                val subtitlePicker = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenDocument()
                ) { uri ->
                    if (uri != null) {
                        val currentItem = player.currentMediaItem ?: return@rememberLauncherForActivityResult
                        val pos = player.currentPosition
                        val subtitle = MediaItem.SubtitleConfiguration.Builder(uri)
                            .setMimeType(MimeTypes.APPLICATION_SUBRIP)
                            .setLanguage("en")
                            .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                            .build()
                        val updated = currentItem.buildUpon()
                            .setSubtitleConfigurations(listOf(subtitle))
                            .build()
                        player.setMediaItem(updated, pos)
                        player.prepare()
                        player.play()
                    }
                }

                PlayerScreen(
                    player = player,
                    audioManager = audioManager,
                    window = window,
                    isInPipMode = isInPip,
                    onBack = { finish() },
                    onToggleOrientation = {
                        requestedOrientation = if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                        } else {
                            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        }
                    },
                    onEnterPip = { enterPipMode() },
                    onPickExternalSubtitle = {
                        subtitlePicker.launch(arrayOf("application/x-subrip", "text/vtt", "*/*"))
                    }
                )
            }
        }

        lifecycleScope.launch {
            while (true) {
                delay(3000L)
                val uri = player.currentMediaItem?.mediaId
                if (uri != null && player.isPlaying) {
                    prefs.savePosition(uri, player.currentPosition)
                }
            }
        }
    }

    private fun enterPipMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            enterPictureInPictureMode(params)
        }
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPip = isInPictureInPictureMode
    }

    override fun onPause() {
        super.onPause()
        val uri = player.currentMediaItem?.mediaId
        if (uri != null) {
            lifecycleScope.launch {
                prefs.savePosition(uri, player.currentPosition)
            }
        }
        if (!isInPictureInPictureMode) {
            player.pause()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        player.release()
    }

    private fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}
