package com.velox.player.ui.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.velox.player.data.*
import com.velox.player.ui.components.*
import com.velox.player.ui.theme.*
import com.velox.player.util.formatDuration
import com.velox.player.util.formatFileSize

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    state: LibraryUiState,
    onSearchChange: (String) -> Unit,
    onFilterChange: (LibraryFilter) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onFolderClick: (String?) -> Unit,
    onPlayVideo: (VideoItem, List<VideoItem>) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onRefresh: () -> Unit
) {
    var showSortSheet by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ObsidianBg
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(WarmAmber)
                            .border(1.5.dp, WarmAmber, RoundedCornerShape(14.dp))
                            .clickable(onClick = onRefresh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Velox",
                            tint = TextOnAccent,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(SlateSurface)
                            .border(1.5.dp, SlateBorder, RoundedCornerShape(50))
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (state.searchQuery.isEmpty()) {
                                Text(
                                    text = "Search ${state.videos.size} videos...",
                                    color = TextMuted,
                                    fontSize = 14.sp
                                )
                            }
                            BasicTextField(
                                value = state.searchQuery,
                                onValueChange = onSearchChange,
                                singleLine = true,
                                textStyle = TextStyle(color = TextPrimary, fontSize = 14.sp),
                                cursorBrush = SolidColor(WarmAmber),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (state.searchQuery.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear",
                                tint = TextSecondary,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { onSearchChange("") }
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SlateSurface)
                            .border(1.5.dp, SlateBorder, RoundedCornerShape(14.dp))
                            .clickable { showSortSheet = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sort,
                            contentDescription = "Sort",
                            tint = TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            item {
                TactileCard(
                    borderColor = SlateBorder,
                    containerColor = SlateSurface,
                    shadowColor = Color(0xFF07080B)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = WarmAmber,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "MEDIA3",
                                    color = TextOnAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                color = SlateElevated,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, SlateBorder)
                            ) {
                                Text(
                                    text = "Hardware Accelerated",
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }

                        if (state.videos.isNotEmpty()) {
                            Surface(
                                color = MintEmerald,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.clickable {
                                    onPlayVideo(state.videos.first(), state.videos)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = TextOnAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Play Latest",
                                        color = TextOnAccent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = if (state.selectedFolderId != null) {
                            state.folders.find { it.id == state.selectedFolderId }?.name ?: "Folder"
                        } else {
                            "Velox Library"
                        },
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LibraryFilter.entries.forEach { filter ->
                            TactilePillChip(
                                label = filter.label,
                                selected = state.activeFilter == filter,
                                onClick = { onFilterChange(filter) }
                            )
                        }
                    }
                }
            }

            item {
                val totalSize = state.videos.sumOf { it.sizeBytes }
                val hdCount = state.videos.count { it.height >= 720 }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMetricTile(
                            label = "Videos",
                            value = "${state.videos.size}",
                            unit = "files",
                            borderColor = WarmAmber,
                            bgTint = WarmAmberBg,
                            modifier = Modifier.weight(1f)
                        )
                        StatMetricTile(
                            label = "Folders",
                            value = "${state.folders.size}",
                            unit = "dirs",
                            borderColor = MintEmerald,
                            bgTint = MintEmeraldBg,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMetricTile(
                            label = "Storage",
                            value = formatFileSize(totalSize).substringBefore(" "),
                            unit = formatFileSize(totalSize).substringAfter(" "),
                            borderColor = SoftLavender,
                            bgTint = SoftLavenderBg,
                            modifier = Modifier.weight(1f)
                        )
                        StatMetricTile(
                            label = "HD / 4K",
                            value = "$hdCount",
                            unit = "ready",
                            borderColor = SkyCyan,
                            bgTint = SkyCyanBg,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (state.selectedFolderId != null) {
                item {
                    TactilePillChip(
                        label = "← All Folders",
                        selected = true,
                        accentColor = SoftLavender,
                        onClick = { onFolderClick(null) }
                    )
                }
            }

            if (state.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = WarmAmber)
                    }
                }
            } else if (state.activeFilter == LibraryFilter.FOLDERS && state.selectedFolderId == null) {
                itemsIndexed(state.folders, key = { _, f -> f.id }) { idx, folder ->
                    val accents = listOf(WarmAmber, MintEmerald, SoftLavender, CoralRose, SkyCyan)
                    val accent = accents[idx % accents.size]
                    FolderRowCard(
                        folder = folder,
                        accentColor = accent,
                        onClick = { onFolderClick(folder.id) }
                    )
                }
            } else if (state.videos.isEmpty()) {
                item {
                    TactileCard(borderColor = SlateBorder) {
                        Text(
                            text = "No videos found",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Try clearing your search or switching filters.",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                itemsIndexed(state.videos, key = { _, v -> v.id }) { idx, video ->
                    val accents = listOf(MintEmerald, WarmAmber, SoftLavender, SkyCyan, CoralRose)
                    VideoRowCard(
                        video = video,
                        accentColor = accents[idx % accents.size],
                        onClick = { onPlayVideo(video, state.videos) },
                        onToggleFavorite = { onToggleFavorite(video.uri.toString()) }
                    )
                }
            }
        }
    }

    if (showSortSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSortSheet = false },
            containerColor = SlateSurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Sort Videos",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                SortOption.entries.forEach { option ->
                    val selected = state.sortOption == option
                    TactileCard(
                        borderColor = if (selected) WarmAmber else SlateBorder,
                        containerColor = if (selected) WarmAmberBg else SlateElevated,
                        onClick = {
                            onSortChange(option)
                            showSortSheet = false
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option.label,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = WarmAmber
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun FolderRowCard(
    folder: VideoFolder,
    accentColor: Color,
    onClick: () -> Unit
) {
    TactileCard(
        borderColor = accentColor.copy(alpha = 0.7f),
        containerColor = SlateSurface,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SlateElevated)
                    .border(1.2.dp, accentColor, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Folder,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = folder.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${folder.videoCount} videos • ${formatFileSize(folder.totalSizeBytes)}",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = TextSecondary
            )
        }
    }
}

@Composable
private fun VideoRowCard(
    video: VideoItem,
    accentColor: Color,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    TactileCard(
        borderColor = SlateBorder,
        containerColor = SlateSurface,
        shadowColor = accentColor.copy(alpha = 0.25f),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(116.dp)
                    .height(68.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SlateElevated)
                    .border(1.dp, accentColor.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            ) {
                AsyncImage(
                    model = video.uri,
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.78f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = formatDuration(video.durationMs),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (video.lastPositionMs > 1000L && video.durationMs > 0L) {
                    val progress = (video.lastPositionMs.toFloat() / video.durationMs.toFloat()).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth(progress)
                            .height(3.dp)
                            .background(WarmAmber)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = video.displayName,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = SlateElevated,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = video.resolutionLabel,
                            color = accentColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "${video.formatLabel} • ${formatFileSize(video.sizeBytes)}",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
            ) {
                Icon(
                    imageVector = if (video.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (video.isFavorite) CoralRose else TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
