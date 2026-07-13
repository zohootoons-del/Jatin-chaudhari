package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ui.theme.ColorApks
import com.example.ui.theme.ColorDocuments
import com.example.ui.theme.ColorDownloads
import com.example.ui.theme.ColorFavorites
import com.example.ui.theme.ColorImages
import com.example.ui.theme.ColorLargeFiles
import com.example.ui.theme.ColorMusic
import com.example.ui.theme.ColorVideos
import com.example.ui.theme.ColorZips
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color

// Premium Data models for File Manager
data class FileItem(
    val id: String,
    val name: String,
    val path: String,
    val size: String,
    val sizeBytes: Long,
    val dateModified: String,
    val type: FileType,
    val isFavorite: Boolean = false
)

enum class FileType {
    IMAGE, VIDEO, AUDIO, DOCUMENT, DOWNLOAD, APK, ZIP, OTHER
}

data class CategoryItem(
    val name: String,
    val count: Int,
    val size: String,
    val iconRes: String, // String representation for choosing vectors dynamically
    val color: Color,
    val type: FileType
)

data class StorageBreakdown(
    val categoryName: String,
    val size: String,
    val percentage: Float,
    val color: Color
)

enum class CleanerState {
    IDLE, SCANNING, SCANNED, CLEANING, CLEANED
}

class MainViewModel : ViewModel() {

    // User Preferred Theme: null means system theme, true/false means force Dark/Light
    private val _isDarkThemeForce = MutableStateFlow<Boolean?>(null)
    val isDarkThemeForce: StateFlow<Boolean?> = _isDarkThemeForce.asStateFlow()

    // Navigation and Tab State
    private val _currentTab = MutableStateFlow(0) // 0: Home, 1: Browse, 2: Cleaner, 3: Tools, 4: Settings
    val currentTab: StateFlow<Int> = _currentTab.asStateFlow()

    // Search Query state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Simulated Recent Files
    private val _recentFiles = MutableStateFlow<List<FileItem>>(emptyList())
    val recentFiles: StateFlow<List<FileItem>> = _recentFiles.asStateFlow()

    // Favorites Files
    private val _favorites = MutableStateFlow<List<FileItem>>(emptyList())
    val favorites: StateFlow<List<FileItem>> = _favorites.asStateFlow()

    // Cleaner State
    private val _cleanerState = MutableStateFlow(CleanerState.IDLE)
    val cleanerState: StateFlow<CleanerState> = _cleanerState.asStateFlow()

    private val _junkAmountGb = MutableStateFlow(0f)
    val junkAmountGb: StateFlow<Float> = _junkAmountGb.asStateFlow()

    private val _cleanProgress = MutableStateFlow(0f)
    val cleanProgress: StateFlow<Float> = _cleanProgress.asStateFlow()

    // Simulated Storage Values (Total: 128 GB)
    val totalStorageGb = 128f
    val usedStorageGb = 82.4f

    init {
        loadSimulatedData()
    }

    private fun loadSimulatedData() {
        // High fidelity simulated file items representing real file system contents
        val items = listOf(
            FileItem("1", "Trip_to_Switzerland_2026.mp4", "/storage/emulated/0/DCIM/Camera", "214.5 MB", 224919552, "Today, 09:24 AM", FileType.VIDEO),
            FileItem("2", "Official_Contract_Signed.pdf", "/storage/emulated/0/Documents", "1.2 MB", 1258291, "Today, 08:15 AM", FileType.DOCUMENT),
            FileItem("3", "Summer_Chill_Vibes_Remix.mp3", "/storage/emulated/0/Music", "8.4 MB", 8808038, "Yesterday, 06:45 PM", FileType.AUDIO),
            FileItem("4", "Screenshot_2026-07-12-14022.jpg", "/storage/emulated/0/Pictures", "1.8 MB", 1887436, "Yesterday, 02:02 PM", FileType.IMAGE),
            FileItem("5", "Portfolios_Resume_2026.docx", "/storage/emulated/0/Documents", "345 KB", 353280, "July 10, 2026", FileType.DOCUMENT, isFavorite = true),
            FileItem("6", "Telegram_Update_v9.2.1.apk", "/storage/emulated/0/Downloads", "64.2 MB", 67315302, "July 08, 2026", FileType.APK),
            FileItem("7", "Family_Reunion_Full_HD.jpg", "/storage/emulated/0/DCIM/Family", "4.6 MB", 4823449, "July 05, 2026", FileType.IMAGE, isFavorite = true),
            FileItem("8", "Project_Sources_Backup.zip", "/storage/emulated/0/Backup", "184.1 MB", 193043824, "July 01, 2026", FileType.ZIP),
            FileItem("9", "System_Log_Export.txt", "/storage/emulated/0/System", "45 KB", 46080, "June 28, 2026", FileType.OTHER)
        )
        _recentFiles.value = items
        _favorites.value = items.filter { it.isFavorite }
        _junkAmountGb.value = 2.48f
    }

    // Toggle Favorite Action
    fun toggleFavorite(file: FileItem) {
        val updatedRecents = _recentFiles.value.map {
            if (it.id == file.id) it.copy(isFavorite = !it.isFavorite) else it
        }
        _recentFiles.value = updatedRecents
        _favorites.value = updatedRecents.filter { it.isFavorite }
    }

    // Tab Selection
    fun setTab(tab: Int) {
        _currentTab.value = tab
    }

    // Set Search Query
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Set Forced Dark Theme Preference
    fun setThemeOverride(isDark: Boolean?) {
        _isDarkThemeForce.value = isDark
    }

    // Scan Cleaner Junk
    fun startScan() {
        viewModelScope.launch {
            _cleanerState.value = CleanerState.SCANNING
            _cleanProgress.value = 0f
            while (_cleanProgress.value < 1f) {
                delay(200)
                _cleanProgress.value += 0.1f
            }
            _cleanerState.value = CleanerState.SCANNED
        }
    }

    // Clean Junk Action
    fun startClean() {
        viewModelScope.launch {
            _cleanerState.value = CleanerState.CLEANING
            _cleanProgress.value = 0f
            while (_cleanProgress.value < 1f) {
                delay(150)
                _cleanProgress.value += 0.1f
            }
            _junkAmountGb.value = 0f
            _cleanerState.value = CleanerState.CLEANED
        }
    }

    // Reset Cleaner Scanned state
    fun resetCleaner() {
        _cleanerState.value = CleanerState.IDLE
        _junkAmountGb.value = 2.48f
        _cleanProgress.value = 0f
    }

    // Categories details for grid layouts
    fun getCategories(): List<CategoryItem> {
        return listOf(
            CategoryItem("Images", 1432, "14.2 GB", "Images", ColorImages, FileType.IMAGE),
            CategoryItem("Videos", 184, "32.1 GB", "Videos", ColorVideos, FileType.VIDEO),
            CategoryItem("Music", 894, "4.8 GB", "Audio", ColorMusic, FileType.AUDIO),
            CategoryItem("Documents", 243, "2.1 GB", "Documents", ColorDocuments, FileType.DOCUMENT),
            CategoryItem("Downloads", 45, "12.4 GB", "Downloads", ColorDownloads, FileType.DOWNLOAD),
            CategoryItem("APKs", 14, "1.4 GB", "Apks", ColorApks, FileType.APK),
            CategoryItem("ZIPs", 32, "8.6 GB", "Zips", ColorZips, FileType.ZIP),
            CategoryItem("Large Files", 8, "26.8 GB", "Large", ColorLargeFiles, FileType.OTHER)
        )
    }

    // Storage detailed breakdown
    fun getStorageBreakdown(): List<StorageBreakdown> {
        return listOf(
            StorageBreakdown("Videos", "32.1 GB", 32.1f / totalStorageGb, ColorVideos),
            StorageBreakdown("Large Files", "26.8 GB", 26.8f / totalStorageGb, ColorLargeFiles),
            StorageBreakdown("Images", "14.2 GB", 14.2f / totalStorageGb, ColorImages),
            StorageBreakdown("Downloads", "12.4 GB", 12.4f / totalStorageGb, ColorDownloads),
            StorageBreakdown("ZIPs", "8.6 GB", 8.6f / totalStorageGb, ColorZips),
            StorageBreakdown("Music", "4.8 GB", 4.8f / totalStorageGb, ColorMusic),
            StorageBreakdown("Documents", "2.1 GB", 2.1f / totalStorageGb, ColorDocuments),
            StorageBreakdown("APKs", "1.4 GB", 1.4f / totalStorageGb, ColorApks)
        )
    }
}
