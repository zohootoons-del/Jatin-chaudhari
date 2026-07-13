package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.CleanerState
import com.example.viewmodel.FileItem
import com.example.viewmodel.FileType
import com.example.viewmodel.MainViewModel

// MAIN METRICS & CONTAINER
@Composable
fun MainContainer(
    viewModel: MainViewModel,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val currentTab by viewModel.currentTab.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        bottomBar = {
            GlassmorphicBottomNav(
                isDark = isDark,
                selectedTab = currentTab,
                onTabSelected = { viewModel.setTab(it) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Animate screen transit changes
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(250))
                },
                label = "ScreenTransit"
            ) { targetTab ->
                when (targetTab) {
                    0 -> HomeScreen(viewModel = viewModel, isDark = isDark)
                    1 -> BrowseScreen(viewModel = viewModel, isDark = isDark)
                    2 -> CleanerScreen(viewModel = viewModel, isDark = isDark)
                    3 -> ToolsScreen(viewModel = viewModel, isDark = isDark)
                    4 -> SettingsScreen(viewModel = viewModel, isDark = isDark)
                }
            }
        }
    }
}

// 1. HOME SCREEN
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val recentFiles by viewModel.recentFiles.collectAsState()
    val categories = remember { viewModel.getCategories() }
    val searchQuery by viewModel.searchQuery.collectAsState()
    
    var showStorageDetails by remember { mutableStateOf(false) }

    val filteredRecents = remember(recentFiles, searchQuery) {
        if (searchQuery.isEmpty()) {
            recentFiles
        } else {
            recentFiles.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen_content"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // App header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Jatin File Manager",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp,
                            fontSize = 24.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "PRO EDITION • V2.0",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp,
                            fontSize = 10.sp
                        ),
                        color = if (isDark) PremiumDarkPrimary else PremiumLightPrimary
                    )
                }

                // Interactive Mini-Profile
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(PremiumDarkPrimary, PremiumDarkSecondary)
                            ),
                            shape = CircleShape
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "J",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }
        }

        // Animated Search Engine Overlay
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_search_bar")
                    .clip(RoundedCornerShape(16.dp)),
                placeholder = {
                    Text(
                        "Search files, APKs, downloads...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = if (isDark) PremiumDarkPrimary else PremiumLightPrimary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (isDark) PremiumDarkPrimary else PremiumLightPrimary,
                    unfocusedBorderColor = if (isDark) GlassBorderDark else GlassBorderLight,
                    focusedContainerColor = if (isDark) PremiumDarkSurface.copy(0.4f) else Color.White.copy(0.6f),
                    unfocusedContainerColor = if (isDark) PremiumDarkSurface.copy(0.2f) else Color.White.copy(0.4f)
                )
            )
        }

        // Storage metrics Glass Card
        item {
            GlassCard(
                isDark = isDark,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("storage_metrics_card")
                    .clickable { showStorageDetails = !showStorageDetails }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Internal Storage",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${viewModel.usedStorageGb} GB",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "/ ${viewModel.totalStorageGb} GB",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }
                    
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                if (isDark) PremiumDarkPrimary.copy(alpha = 0.2f) else PremiumLightPrimary.copy(alpha = 0.2f),
                                RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = "Storage",
                            tint = if (isDark) PremiumDarkPrimary else PremiumLightPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Storage Progress Bar
                LinearProgressIndicator(
                    progress = { viewModel.usedStorageGb / viewModel.totalStorageGb },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = if (isDark) PremiumDarkPrimary else PremiumLightPrimary,
                    trackColor = if (isDark) GlassBorderDark else GlassBorderLight
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val percentage = (viewModel.usedStorageGb / viewModel.totalStorageGb * 100).toInt()
                    val freeSpace = viewModel.totalStorageGb - viewModel.usedStorageGb
                    
                    Text(
                        text = "$percentage% USED",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = (-0.5).sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "${String.format("%.1f", freeSpace)} GB FREE",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = (-0.5).sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }

                // Expandable detailed storage breakdown list
                AnimatedVisibility(
                    visible = showStorageDetails,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(color = if (isDark) GlassBorderDark else GlassBorderLight)
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Text(
                            text = "Storage Space Breakdown",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )

                        viewModel.getStorageBreakdown().forEach { category ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(category.color, CircleShape)
                                    )
                                    Text(
                                        text = category.categoryName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                }
                                Text(
                                    text = category.size,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = category.color,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Access Section Header
        item {
            Text(
                text = "Quick Access",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(bottom = 2.dp)
            )
        }

        // Quick access files category grid
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp) // Adjusted height for bento grid
            ) {
                val bentoCategories = categories.filter { it.type != FileType.OTHER }.sortedByDescending { it.type == FileType.DOWNLOAD }
                
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = bentoCategories,
                        span = { category ->
                            if (category.type == FileType.DOWNLOAD) GridItemSpan(2) else GridItemSpan(1)
                        }
                    ) { category ->
                        val icon = when (category.type) {
                            FileType.IMAGE -> Icons.Default.Image
                            FileType.VIDEO -> Icons.Default.Movie
                            FileType.AUDIO -> Icons.Default.MusicNote
                            FileType.DOCUMENT -> Icons.Default.Description
                            FileType.DOWNLOAD -> Icons.Default.FileDownload
                            FileType.APK -> Icons.Default.SettingsApplications
                            FileType.ZIP -> Icons.Default.FolderZip
                            else -> Icons.Default.FolderOpen
                        }
                        if (category.type == FileType.DOWNLOAD) {
                            BentoLargeCategoryCard(
                                isDark = isDark,
                                name = category.name,
                                count = category.count,
                                icon = icon,
                                color = category.color,
                                onClick = {}
                            )
                        } else {
                            BentoCategoryCard(
                                isDark = isDark,
                                name = category.name,
                                icon = icon,
                                color = category.color,
                                onClick = {}
                            )
                        }
                    }
                }
            }
        }

        // Recent Files Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RECENT FILES",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                
                TextButton(
                    onClick = { /* View All */ },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.height(24.dp)
                ) {
                    Text(
                        text = "VIEW ALL",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = if (isDark) PremiumDarkPrimary else PremiumLightPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Recent files list items
        if (filteredRecents.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No files match your query.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }
            }
        } else {
            items(filteredRecents) { file ->
                FileItemRow(
                    isDark = isDark,
                    file = file,
                    onFavoriteToggle = { viewModel.toggleFavorite(file) },
                    onClick = {
                        // Action for mock clicking
                    }
                )
            }
        }
    }
}

// 2. BROWSE SCREEN
@Composable
fun BrowseScreen(
    viewModel: MainViewModel,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val favorites by viewModel.favorites.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    
    var selectedTabState by remember { mutableIntStateOf(0) } // 0: Directories, 1: Favorites

    // Simulated folder structure representing real directory tree
    val mockDirectories = remember {
        listOf(
            Triple("DCIM", "1,245 items", Icons.Default.PhotoLibrary),
            Triple("Documents", "56 items", Icons.Default.DocumentScanner),
            Triple("Download", "456 items", Icons.Default.Download),
            Triple("Music", "320 items", Icons.Default.LibraryMusic),
            Triple("Movies", "28 items", Icons.Default.VideoLibrary),
            Triple("Android", "12,940 items", Icons.Default.SettingsSuggest),
            Triple("SecureSafe", "Locked", Icons.Default.VpnKey),
            Triple("Backups", "3 archives", Icons.Default.CloudQueue)
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("browse_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tab Layout
        TabRow(
            selectedTabIndex = selectedTabState,
            containerColor = Color.Transparent,
            contentColor = if (isDark) PremiumDarkPrimary else PremiumLightPrimary,
            divider = { HorizontalDivider(color = if (isDark) GlassBorderDark else GlassBorderLight) },
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabState]),
                    color = if (isDark) PremiumDarkPrimary else PremiumLightPrimary
                )
            }
        ) {
            Tab(
                selected = selectedTabState == 0,
                onClick = { selectedTabState = 0 },
                text = { Text("All Folders", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Folder, contentDescription = "Folders") }
            )
            Tab(
                selected = selectedTabState == 1,
                onClick = { selectedTabState = 1 },
                text = { Text("Favorites", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Star, contentDescription = "Favorites") }
            )
        }

        // Display contents
        AnimatedContent(
            targetState = selectedTabState,
            transitionSpec = {
                slideInHorizontally { width -> if (targetState > initialState) width else -width } togetherWith
                slideOutHorizontally { width -> if (targetState > initialState) -width else width }
            },
            label = "BrowseTabTransit"
        ) { tabIndex ->
            if (tabIndex == 0) {
                // Folder Explorer representation
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Internal Storage Directory",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(mockDirectories) { dir ->
                        val cardBg = if (isDark) PremiumDarkSurface.copy(alpha = 0.5f) else PremiumLightSurface.copy(alpha = 0.6f)
                        val specColor = if (dir.first == "SecureSafe") PremiumDarkTertiary else if (isDark) PremiumDarkPrimary else PremiumLightPrimary
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, if (isDark) GlassBorderDark else GlassBorderLight, RoundedCornerShape(16.dp))
                                .clickable { },
                            colors = CardDefaults.cardColors(containerColor = cardBg)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(specColor.copy(alpha = 0.12f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = dir.third,
                                            contentDescription = dir.first,
                                            tint = specColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = dir.first,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = dir.second,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                        )
                                    }
                                }

                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                                    contentDescription = "Open",
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                // Favorites content list
                if (favorites.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 40.dp, vertical = 80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FavoriteBorder,
                                contentDescription = "Empty Favorites",
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f),
                                modifier = Modifier.size(80.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Your Favorites Safe is Empty",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Mark files with heart icon anywhere to add them to this rapid access panel.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(favorites) { favoriteFile ->
                            FileItemRow(
                                isDark = isDark,
                                file = favoriteFile,
                                onFavoriteToggle = { viewModel.toggleFavorite(favoriteFile) },
                                onClick = {}
                            )
                        }
                    }
                }
            }
        }
    }
}

// 3. CLEANER SCREEN
@Composable
fun CleanerScreen(
    viewModel: MainViewModel,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val cleanState by viewModel.cleanerState.collectAsState()
    val junkGb by viewModel.junkAmountGb.collectAsState()
    val progress by viewModel.cleanProgress.collectAsState()

    var cacheSelected by remember { mutableStateOf(true) }
    var tempSelected by remember { mutableStateOf(true) }
    var apkSelected by remember { mutableStateOf(false) }
    var residualSelected by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .testTag("cleaner_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Center Gauge Indicator
        AnimatedJunkDial(
            isDark = isDark,
            junkSizeGb = junkGb,
            maxSizeGb = 8f,
            progress = progress,
            modifier = Modifier.size(240.dp)
        )

        // Cleaning progress details
        if (cleanState == CleanerState.SCANNING || cleanState == CleanerState.CLEANING) {
            val taskLabel = if (cleanState == CleanerState.SCANNING) "Scanning files catalog..." else "Purging residual junk..."
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = taskLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    fontWeight = FontWeight.SemiBold
                )
                
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = ColorCleaner,
                    trackColor = if (isDark) PremiumDarkSurfaceVariant else PremiumLightSurfaceVariant
                )
            }
        }

        // Action controls
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 30.dp),
            contentAlignment = Alignment.Center
        ) {
            when (cleanState) {
                CleanerState.IDLE -> {
                    Button(
                        onClick = { viewModel.startScan() },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isDark) PremiumDarkPrimary else PremiumLightPrimary),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Icon(Icons.Default.Radar, contentDescription = "Scan")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Scan For Junk Files", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
                CleanerState.SCANNING -> {
                    Button(
                        onClick = {},
                        enabled = false,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Scanning...", fontWeight = FontWeight.Bold)
                    }
                }
                CleanerState.SCANNED -> {
                    Button(
                        onClick = { viewModel.startClean() },
                        colors = ButtonDefaults.buttonColors(containerColor = ColorCleaner),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Clean", tint = Color.Black)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Clean Up Selected (2.48 GB)", fontWeight = FontWeight.Black, color = Color.Black, fontSize = 16.sp)
                    }
                }
                CleanerState.CLEANING -> {
                    Button(
                        onClick = {},
                        enabled = false,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.Black)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Cleaning Purge Active...", color = Color.Black)
                    }
                }
                CleanerState.CLEANED -> {
                    Button(
                        onClick = { viewModel.resetCleaner() },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isDark) PremiumDarkSurfaceVariant else PremiumLightSurfaceVariant),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Scan Again", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        // Scan choices details card
        if (cleanState == CleanerState.IDLE || cleanState == CleanerState.SCANNED) {
            GlassCard(
                isDark = isDark,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = "Junk Clean Breakdown",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Cache
                CleanerChoiceRow(
                    label = "System Cache & Logs",
                    sizeStr = "1.24 GB",
                    checked = cacheSelected,
                    onCheckedChange = { cacheSelected = it },
                    icon = Icons.Default.Casino,
                    tint = ColorImages
                )

                HorizontalDivider(color = if (isDark) GlassBorderDark.copy(0.3f) else GlassBorderLight.copy(0.3f))

                // Temp files
                CleanerChoiceRow(
                    label = "Temporary App Files",
                    sizeStr = "840 MB",
                    checked = tempSelected,
                    onCheckedChange = { tempSelected = it },
                    icon = Icons.Default.AccessTime,
                    tint = ColorVideos
                )

                HorizontalDivider(color = if (isDark) GlassBorderDark.copy(0.3f) else GlassBorderLight.copy(0.3f))

                // Obsolete apks
                CleanerChoiceRow(
                    label = "Obsolete APK Installers",
                    sizeStr = "280 MB",
                    checked = apkSelected,
                    onCheckedChange = { apkSelected = it },
                    icon = Icons.Default.Android,
                    tint = ColorApks
                )

                HorizontalDivider(color = if (isDark) GlassBorderDark.copy(0.3f) else GlassBorderLight.copy(0.3f))

                // Residual Files
                CleanerChoiceRow(
                    label = "Residual Uninstalled Data",
                    sizeStr = "165 MB",
                    checked = residualSelected,
                    onCheckedChange = { residualSelected = it },
                    icon = Icons.Default.DeleteOutline,
                    tint = ColorLargeFiles
                )
            }
        }
        
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun CleanerChoiceRow(
    label: String,
    sizeStr: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(tint.copy(0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
            Column {
                Text(text = label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text(text = "Safe to delete", style = MaterialTheme.typography.labelSmall, color = tint)
            }
        }
        
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = sizeStr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = tint)
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(checkedColor = ColorCleaner)
            )
        }
    }
}

// 4. TOOLS SCREEN
@Composable
fun ToolsScreen(
    viewModel: MainViewModel,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column {
            Text(
                text = "UTILITY TOOLKIT",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    color = if (isDark) PremiumDarkPrimary else PremiumLightPrimary
                )
            )
            Text(
                text = "Advanced Tools",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Tool 1: File Safe
        ToolWidget(
            isDark = isDark,
            title = "Secure File Safe",
            description = "Military grade local folder encryption protected by biometrics or customized master passcode.",
            icon = Icons.Default.Lock,
            tint = PremiumDarkSecondary,
            actionLabel = "Unlock Safe"
        )

        // Tool 2: Transfer to PC (FTP Server)
        var isFtpActive by remember { mutableStateOf(false) }
        val animatedFtpGlow by rememberInfiniteTransition(label = "FTP").animateFloat(
            initialValue = 0.3f,
            targetValue = 0.9f,
            animationSpec = infiniteRepeatable(tween(1500, easing = EaseInOutSine), RepeatMode.Reverse),
            label = "FTPGlow"
        )
        
        GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(ColorApks.copy(alpha = 0.15f), CircleShape)
                            .border(
                                width = 1.dp,
                                color = if (isFtpActive) ColorApks.copy(alpha = animatedFtpGlow) else ColorApks.copy(0.3f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isFtpActive) Icons.Default.WifiTethering else Icons.Default.PortableWifiOff,
                            contentDescription = "FTP",
                            tint = ColorApks,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Text(text = "Connect PC (FTP)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (isFtpActive) "FTP Server is actively broadcasting" else "Transfer files to PC via local WiFi sharing",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }

                Switch(
                    checked = isFtpActive,
                    onCheckedChange = { isFtpActive = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = ColorApks, checkedTrackColor = ColorApks.copy(0.4f))
                )
            }

            AnimatedVisibility(visible = isFtpActive) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = if (isDark) GlassBorderDark else GlassBorderLight)
                    
                    Text(
                        text = "Access Server Link:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = ColorApks
                    )
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isDark) PremiumDarkSurfaceVariant else PremiumLightSurfaceVariant,
                                RoundedCornerShape(12.dp)
                            )
                            .border(1.dp, if (isDark) GlassBorderDark else GlassBorderLight, RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ftp://192.168.1.104:2121",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDark) Color.White else Color.Black,
                            letterSpacing = 1.sp
                        )
                    }
                    
                    Text(
                        text = "Type this URI into your computer's Windows Explorer or macOS Finder browser bar.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Tool 3: Duplicate Media Cleaner
        ToolWidget(
            isDark = isDark,
            title = "Duplicate File Finder",
            description = "Analyzes photos, audio tracks, and downloads to identify exact clones and conserve space.",
            icon = Icons.Default.FilterNone,
            tint = ColorLargeFiles,
            actionLabel = "Scan Clones"
        )

        // Tool 4: App Backup manager
        ToolWidget(
            isDark = isDark,
            title = "App Catalog & Backup",
            description = "Extract APK installers, backup application packages safely, or perform batch uninstalls.",
            icon = Icons.Default.SettingsBackupRestore,
            tint = ColorCleaner,
            actionLabel = "Manage Apps"
        )
    }
}

@Composable
fun ToolWidget(
    isDark: Boolean,
    title: String,
    description: String,
    icon: ImageVector,
    tint: Color,
    actionLabel: String,
    modifier: Modifier = Modifier
) {
    GlassCard(isDark = isDark, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(tint.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = tint, modifier = Modifier.size(22.dp))
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(containerColor = tint.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(text = actionLabel, color = tint, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

// 5. SETTINGS SCREEN
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val themeOverride by viewModel.isDarkThemeForce.collectAsState()
    
    var showHiddenFiles by remember { mutableStateOf(false) }
    var showExtensions by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column {
            Text(
                text = "CONFIGURATIONS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    color = if (isDark) PremiumDarkPrimary else PremiumLightPrimary
                )
            )
            Text(
                text = "Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Theme selection card
        GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Visual Appearance",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // System Auto
                ThemeOptionButton(
                    label = "System",
                    selected = themeOverride == null,
                    onClick = { viewModel.setThemeOverride(null) },
                    modifier = Modifier.weight(1f)
                )

                // Dark
                ThemeOptionButton(
                    label = "Obsidian Dark",
                    selected = themeOverride == true,
                    onClick = { viewModel.setThemeOverride(true) },
                    modifier = Modifier.weight(1f)
                )

                // Light
                ThemeOptionButton(
                    label = "Opal Light",
                    selected = themeOverride == false,
                    onClick = { viewModel.setThemeOverride(false) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Behavior preference parameters card
        GlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "General Preferences",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))

            // Show hidden
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Show Hidden System Files", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Reveal hidden folders like .nomedia and system logs",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
                Switch(checked = showHiddenFiles, onCheckedChange = { showHiddenFiles = it })
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = if (isDark) GlassBorderDark else GlassBorderLight)

            // Show extensions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Always Display File Extensions", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Appends suffixes (.jpg, .mp3) to file list listings",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
                Switch(checked = showExtensions, onCheckedChange = { showExtensions = it })
            }
        }

        // About the Developer credentials card
        GlassCard(
            isDark = isDark,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("about_card")
        ) {
            Text(
                text = "Developer Profiles",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(PremiumDarkPrimary, PremiumDarkSecondary)
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("J", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = Color.Black)
                }

                Column {
                    Text(text = "JATIN", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                    Text(
                        text = "Senior Android Architect & UX Lead",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDark) PremiumDarkPrimary else PremiumLightPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = if (isDark) GlassBorderDark else GlassBorderLight)
            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Jatin File Manager Pro is an ultra-premium, high fidelity client application designed with extreme care, utilizing Material Design 3, custom radial dynamic background lighting, and glassmorphic overlay sheets for a clean, futuristic aesthetic.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                lineHeight = 18.sp
            )
            
            Spacer(modifier = Modifier.height(14.dp))
            
            Text(
                text = "App Edition: Pro Custom Build v1.0.0",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
            )
        }
        
        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun ThemeOptionButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerBg = if (selected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
    } else {
        Color.Transparent
    }
    
    val borderCol = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(containerBg)
            .border(1.dp, borderCol, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(0.7f),
            textAlign = TextAlign.Center
        )
    }
}

// 6. BOTTOM NAVIGATION COMPOSABLE
@Composable
fun GlassmorphicBottomNav(
    isDark: Boolean,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val navBg = if (isDark) Color(0xFF141416) else Color(0xFFF8FAFC)
    val borderColor = if (isDark) GlassBorderDark else GlassBorderLight

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = borderColor)
            .windowInsetsPadding(WindowInsets.navigationBars), // STRICT COMPLIANCE WITH NOTCH/GESTURE NAVIGATION BARS INSET MANDATE
        color = navBg,
        tonalElevation = 0.dp
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            modifier = Modifier.height(80.dp),
            tonalElevation = 0.dp
        ) {
            val tabs = listOf(
                Triple("Home", Icons.Default.Home, 0),
                Triple("Browse", Icons.Default.Folder, 1),
                Triple("Cleaner", Icons.Default.CleaningServices, 2),
                Triple("Tools", Icons.Default.Handyman, 3),
                Triple("Settings", Icons.Default.Settings, 4)
            )

            tabs.forEach { (name, icon, index) ->
                val active = selectedTab == index
                val activeColor = if (isDark) PremiumDarkPrimary else PremiumLightPrimary
                val inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                
                NavigationBarItem(
                    selected = active,
                    onClick = { onTabSelected(index) },
                    icon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = name,
                            tint = if (active) activeColor else inactiveColor,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = name.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = (-0.2).sp),
                            fontWeight = FontWeight.Bold,
                            color = if (active) activeColor else inactiveColor
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = activeColor.copy(alpha = 0.2f),
                        selectedIconColor = activeColor,
                        selectedTextColor = activeColor,
                        unselectedIconColor = inactiveColor,
                        unselectedTextColor = inactiveColor
                    ),
                    modifier = Modifier.testTag("nav_item_${name.lowercase()}")
                )
            }
        }
    }
}
