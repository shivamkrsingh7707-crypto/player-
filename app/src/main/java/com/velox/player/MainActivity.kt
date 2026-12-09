package com.velox.player

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.velox.player.data.VideoItem
import com.velox.player.player.PlayerActivity
import com.velox.player.ui.components.TactileCard
import com.velox.player.ui.library.LibraryScreen
import com.velox.player.ui.library.LibraryViewModel
import com.velox.player.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VeloxTheme {
                VeloxRootScreen()
            }
        }
    }
}

@Composable
fun VeloxRootScreen(viewModel: LibraryViewModel = viewModel()) {
    val context = LocalContext.current
    val requiredPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_VIDEO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, requiredPermission) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) viewModel.loadMedia()
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            viewModel.loadMedia()
        }
    }

    if (!hasPermission) {
        PermissionGateScreen(onGrantClick = { launcher.launch(requiredPermission) })
    } else {
        val state by viewModel.uiState.collectAsState()
        LibraryScreen(
            state = state,
            onSearchChange = viewModel::onSearchChange,
            onFilterChange = viewModel::onFilterChange,
            onSortChange = viewModel::onSortChange,
            onFolderClick = viewModel::openFolder,
            onToggleFavorite = viewModel::toggleFavorite,
            onRefresh = viewModel::loadMedia,
            onPlayVideo = { video, playlist ->
                launchPlayer(context, video, playlist)
            }
        )
    }
}

private fun launchPlayer(
    context: android.content.Context,
    video: VideoItem,
    playlist: List<VideoItem>
) {
    val intent = Intent(context, PlayerActivity::class.java).apply {
        data = video.uri
        putExtra(PlayerActivity.EXTRA_VIDEO_TITLE, video.displayName)
        putStringArrayListExtra(
            PlayerActivity.EXTRA_PLAYLIST_URIS,
            ArrayList(playlist.map { it.uri.toString() })
        )
        putStringArrayListExtra(
            PlayerActivity.EXTRA_PLAYLIST_TITLES,
            ArrayList(playlist.map { it.displayName })
        )
        putExtra(PlayerActivity.EXTRA_CURRENT_INDEX, playlist.indexOfFirst { it.uri == video.uri }.coerceAtLeast(0))
    }
    context.startActivity(intent)
}

@Composable
private fun PermissionGateScreen(onGrantClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ObsidianBg
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            TactileCard(
                borderColor = WarmAmber,
                containerColor = SlateSurface
            ) {
                Icon(
                    imageVector = Icons.Rounded.VideoLibrary,
                    contentDescription = null,
                    tint = WarmAmber,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Access Your Media",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Velox needs permission to scan and play video files stored on your device. Everything stays 100% offline on your phone.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onGrantClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WarmAmber,
                        contentColor = TextOnAccent
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Allow Video Access", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
