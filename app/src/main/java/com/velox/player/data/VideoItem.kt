package com.velox.player.data

import android.net.Uri

data class VideoItem(
    val id: Long,
    val uri: Uri,
    val title: String,
    val displayName: String,
    val folderName: String,
    val folderId: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val width: Int,
    val height: Int,
    val mimeType: String,
    val dateAddedSec: Long,
    val lastPositionMs: Long = 0L,
    val isFavorite: Boolean = false
) {
    val resolutionLabel: String
        get() = when {
            height >= 2160 || width >= 3840 -> "4K"
            height >= 1440 -> "2K"
            height >= 1080 -> "1080p"
            height >= 720 -> "720p"
            height > 0 -> "${height}p"
            else -> "VIDEO"
        }

    val formatLabel: String
        get() = displayName.substringAfterLast('.', "MP4").uppercase()
}

data class VideoFolder(
    val id: String,
    val name: String,
    val videoCount: Int,
    val totalSizeBytes: Long,
    val previewUri: Uri?
)

enum class SortOption(val label: String) {
    DATE_DESC("Newest First"),
    NAME_ASC("Name (A-Z)"),
    SIZE_DESC("Largest Size"),
    DURATION_DESC("Longest Duration")
}

enum class LibraryFilter(val label: String) {
    ALL("All Videos"),
    FOLDERS("Folders"),
    RECENT("In Progress"),
    HD_4K("HD / 4K"),
    FAVORITES("Favorites")
}
