package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.local.IptvFavoriteEntity
import com.example.data.model.*
import com.example.ui.viewmodel.IptvViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: IptvViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentTab by viewModel.currentTab.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    
    val liveCategories by viewModel.liveCategories.collectAsState()
    val vodCategories by viewModel.vodCategories.collectAsState()
    val seriesCategories by viewModel.seriesCategories.collectAsState()
    
    val selectedLiveCategory by viewModel.selectedLiveCategory.collectAsState()
    val selectedVodCategory by viewModel.selectedVodCategory.collectAsState()
    val selectedSeriesCategory by viewModel.selectedSeriesCategory.collectAsState()

    val filteredList by viewModel.filteredStreamsAndSeries.collectAsState()
    val loadingStreams by viewModel.loadingStreams.collectAsState()
    val errorStreams by viewModel.errorStreams.collectAsState()

    val seriesDetails by viewModel.activeSeriesDetails.collectAsState()
    val currentPlayingUrl by viewModel.currentPlayingUrl.collectAsState()
    val currentPlayingTitle by viewModel.currentPlayingTitle.collectAsState()
    val favorites by viewModel.favorites.collectAsState()

    var showSeriesSheet by remember { mutableStateOf(false) }
    var clickedSeriesName by remember { mutableStateOf("") }
    var showMovieDetailDialog by remember { mutableStateOf<XtreamStream?>(null) }

    // Navigation and EdgeToEdge support within LTR orientation bypass
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

        if (currentPlayingUrl != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                VideoPlayerView(
                    url = currentPlayingUrl!!,
                    title = currentPlayingTitle ?: "بث مباشر",
                    onClose = { viewModel.closePlayer() }
                )
            }
        } else {
            Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_loop_logo),
                                contentDescription = "Logo",
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(MaterialTheme.shapes.small)
                            )
                            Text(
                                "Loop Live",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    },
                    actions = {
                        // Telegram Icon Button
                        IconButton(
                            onClick = {
                                try {
                                    val telegramIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/jdj_q"))
                                    context.startActivity(telegramIntent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "لم نتمكن من فتح تيليجرام!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) {
                            Icon(
                                painter = painterResource(id = android.R.drawable.ic_menu_send), // Telegram paper plane approximation
                                contentDescription = "قناة تلغرام",
                                tint = Color(0xFF2196F3) // Telegram Cyan Blue Tone
                            )
                        }

                        // Logout Icon Button
                        IconButton(
                            onClick = { viewModel.logout() }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Logout,
                                contentDescription = "تسجيل الخروج",
                                tint = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF0D0C12),
                        titleContentColor = Color.White
                    ),
                    modifier = Modifier.statusBarsPadding()
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xFF0D0C12),
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = currentTab == 0,
                        onClick = { viewModel.setTab(0) },
                        icon = { Icon(Icons.Default.Tv, "القنوات") },
                        label = { Text("قنوات") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color(0xFFFF5722),
                            indicatorColor = Color(0xFFFF5722),
                            unselectedIconColor = Color.White.copy(alpha = 0.4f),
                            unselectedTextColor = Color.White.copy(alpha = 0.4f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentTab == 1,
                        onClick = { viewModel.setTab(1) },
                        icon = { Icon(Icons.Default.Movie, "الأفلام") },
                        label = { Text("أفلام") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color(0xFFFF5722),
                            indicatorColor = Color(0xFFFF5722),
                            unselectedIconColor = Color.White.copy(alpha = 0.4f),
                            unselectedTextColor = Color.White.copy(alpha = 0.4f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentTab == 2,
                        onClick = { viewModel.setTab(2) },
                        icon = { Icon(Icons.Default.VideoLibrary, "المسلسلات") },
                        label = { Text("مسلسلات") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color(0xFFFF5722),
                            indicatorColor = Color(0xFFFF5722),
                            unselectedIconColor = Color.White.copy(alpha = 0.4f),
                            unselectedTextColor = Color.White.copy(alpha = 0.4f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentTab == 3,
                        onClick = { viewModel.setTab(3) },
                        icon = { Icon(Icons.Default.Settings, "الإعدادات") },
                        label = { Text("إعدادات") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = Color(0xFFFF5722),
                            indicatorColor = Color(0xFFFF5722),
                            unselectedIconColor = Color.White.copy(alpha = 0.4f),
                            unselectedTextColor = Color.White.copy(alpha = 0.4f)
                        )
                    )
                }
            },
            containerColor = Color(0xFF131219)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (currentTab == 3) {
                    // Inject settings view tab
                    SettingsScreen(viewModel = viewModel)
                } else {
                    // Inject explorer listings contents (Tabs: 0, 1, 2)
                    Column(modifier = Modifier.fillMaxSize()) {
                        
                        // Horizontal categories capsules
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth().background(Color(0xFF0D0C12))
                        ) {
                            val itemsList = when (currentTab) {
                                0 -> liveCategories
                                1 -> vodCategories
                                else -> seriesCategories
                            }
                            
                            val activeSelection = when (currentTab) {
                                0 -> selectedLiveCategory
                                1 -> selectedVodCategory
                                else -> selectedSeriesCategory
                            }

                            items(itemsList) { cat ->
                                val isSelected = activeSelection?.categoryId == cat.categoryId
                                Box(
                                    modifier = Modifier
                                        .clip(MaterialTheme.shapes.medium)
                                        .background(
                                            if (isSelected) Color(0xFFFF5722) 
                                            else Color(0xFF1E1C27)
                                        )
                                        .clickable {
                                            when (currentTab) {
                                                0 -> viewModel.selectLiveCategory(cat)
                                                1 -> viewModel.selectVodCategory(cat)
                                                2 -> viewModel.selectSeriesCategory(cat)
                                            }
                                        }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = cat.categoryName,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }

                        // Search box
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.search(it) },
                            placeholder = { Text("بحث بالاسم...", color = Color.White.copy(alpha = 0.35f)) },
                            leadingIcon = { Icon(Icons.Default.Search, "Search", tint = Color.White.copy(alpha = 0.4f)) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.search("") }) {
                                        Icon(Icons.Default.Clear, "Clear", tint = Color.White)
                                    }
                                }
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFFF5722),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                focusedContainerColor = Color(0xFF0D0C12),
                                unfocusedContainerColor = Color(0xFF0D0C12),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        )

                        // Feed Loader Status
                        if (loadingStreams) {
                            Box(
                                modifier = Modifier.fillMaxSize().weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Color(0xFFFF5722))
                            }
                        } else if (errorStreams != null) {
                            Box(
                                modifier = Modifier.fillMaxSize().weight(1f).padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = errorStreams ?: "",
                                        color = Color.White,
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = { viewModel.loadDashboardData() },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5722))
                                    ) {
                                        Text("إعادة المحاولة")
                                    }
                                }
                            }
                        } else if (filteredList.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize().weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "Empty",
                                        tint = Color.White.copy(alpha = 0.2f),
                                        modifier = Modifier.size(64.dp)
                                    )
                                    Text(
                                        "لا يوجد بث أو محتوى لعرضه هنا!",
                                        color = Color.White.copy(alpha = 0.4f),
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.padding(top = 16.dp)
                                    )
                                }
                            }
                        } else {
                            // Show Contents Grid
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(if (currentTab == 0) 3 else 2),
                                contentPadding = PaddingValues(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize().weight(1f)
                            ) {
                                items(filteredList) { item ->
                                    if (item is XtreamStream) {
                                        val isLive = viewModel.isStreamLive(item)
                                        StreamGridCard(
                                            stream = item,
                                            isFav = favorites.any { it.streamId == item.getSafeStreamId().toString() && it.type == if (isLive) "live" else "movie" },
                                            isLive = isLive,
                                            onToggleFav = {
                                                val type = if (isLive) "live" else "movie"
                                                viewModel.toggleFavorite(
                                                    type = type,
                                                    streamId = item.getSafeStreamId().toString(),
                                                    name = item.name ?: "",
                                                    icon = item.streamIcon ?: "",
                                                    categoryId = item.categoryId ?: ""
                                                )
                                            },
                                            onClick = {
                                                if (isLive) {
                                                    viewModel.playLiveChannel(item)
                                                } else {
                                                    showMovieDetailDialog = item
                                                }
                                            }
                                        )
                                    } else if (item is XtreamSeries) {
                                        SeriesGridCard(
                                            series = item,
                                            isFav = favorites.any { it.streamId == item.getSafeSeriesId().toString() && it.type == "series" },
                                            onToggleFav = {
                                                viewModel.toggleFavorite(
                                                    type = "series",
                                                    streamId = item.getSafeSeriesId().toString(),
                                                    name = item.name ?: "",
                                                    icon = item.cover ?: "",
                                                    categoryId = item.categoryId ?: ""
                                                )
                                            },
                                            onClick = {
                                                clickedSeriesName = item.name ?: "مسلسل"
                                                viewModel.selectSeriesAndLoadDetails(item)
                                                showSeriesSheet = true
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Seasons/Episodes Sheet
                if (showSeriesSheet && seriesDetails != null) {
                    SeriesDetailBottomSheet(
                        seriesName = clickedSeriesName,
                        details = seriesDetails!!,
                        onEpisodeClick = { episode ->
                            viewModel.playSeriesEpisode(episode)
                        },
                        onClose = {
                            showSeriesSheet = false
                        }
                    )
                }

                // Movie Details Dialog
                if (showMovieDetailDialog != null) {
                    val m = showMovieDetailDialog!!
                    val isFav = favorites.any { it.streamId == m.getSafeStreamId().toString() && it.type == "movie" }
                    MovieDetailDialog(
                        movie = m,
                        isFav = isFav,
                        onToggleFav = {
                            viewModel.toggleFavorite(
                                type = "movie",
                                streamId = m.getSafeStreamId().toString(),
                                name = m.name ?: "",
                                icon = m.streamIcon ?: "",
                                categoryId = m.categoryId ?: ""
                            )
                        },
                        onPlayClick = {
                            viewModel.playMovie(m)
                        },
                        onClose = {
                            showMovieDetailDialog = null
                        }
                    )
                }
            }
        }
    }
}
}

@Composable
fun StreamGridCard(
    stream: XtreamStream,
    isFav: Boolean,
    isLive: Boolean,
    onToggleFav: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF191823)),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
            // Lazy Loaded Poster Cover
            if (!stream.streamIcon.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(stream.streamIcon)
                        .crossfade(true)
                        .build(),
                    placeholder = painterResource(id = R.drawable.ic_loop_logo),
                    error = painterResource(id = R.drawable.ic_loop_logo),
                    contentDescription = stream.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // Glow fallback placeholder design
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.sweepGradient(
                                listOf(Color(0xFF8E24AA), Color(0xFFFF5722), Color(0xFF8E24AA))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stream.name?.take(1) ?: "?",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }

            // Favorites badge overlay
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .background(Color.Black.copy(alpha = 0.5f), shape = MaterialTheme.shapes.small)
                    .clickable { onToggleFav() }
                    .padding(6.dp)
            ) {
                Icon(
                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Fav",
                    tint = if (isFav) Color.Red else Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }

            // Overlay Badge "مباشر" or "فيلم" at Top End!
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .background(
                        if (isLive) Color(0xFF4CAF50).copy(alpha = 0.85f) 
                        else Color(0xFF2196F3).copy(alpha = 0.85f),
                        shape = MaterialTheme.shapes.small
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (isLive) "مباشر 🔴" else "فيلم 🎬",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }

        Text(
            text = stream.name ?: "بث مباشر",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SeriesGridCard(
    series: XtreamSeries,
    isFav: Boolean,
    onToggleFav: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF191823)),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(0.72f)) {
            if (!series.cover.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(series.cover)
                        .crossfade(true)
                        .build(),
                    placeholder = painterResource(id = R.drawable.ic_loop_logo),
                    error = painterResource(id = R.drawable.ic_loop_logo),
                    contentDescription = series.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.sweepGradient(
                                listOf(Color(0xFFFF5722), Color(0xFF8E24AA), Color(0xFFFF5722))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = series.name?.take(1) ?: "?",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }

            // Bookmarks overlay
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .background(Color.Black.copy(alpha = 0.5f), shape = MaterialTheme.shapes.small)
                    .clickable { onToggleFav() }
                    .padding(6.dp)
            ) {
                Icon(
                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Fav",
                    tint = if (isFav) Color.Red else Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }

            // Overlay Badge "مسلسل" at Top End!
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .background(
                        Color(0xFF9C27B0).copy(alpha = 0.85f), // Violet theme
                        shape = MaterialTheme.shapes.small
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "مسلسل 🍿",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }

        Text(
            text = series.name ?: "مسلسل",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeriesDetailBottomSheet(
    seriesName: String,
    details: XtreamSeriesInfoResponse,
    onEpisodeClick: (XtreamEpisode) -> Unit,
    onClose: () -> Unit
) {
    // Elegant Season detail dialog
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onClose) {
                Text("إغـلاق", color = Color(0xFFFF5722))
            }
        },
        title = {
            Text(
                seriesName,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Right
            )
        },
        text = {
            var selectedSeasonNum by remember { mutableIntStateOf(1) }
            
            // Secure bulletproof seasonal lookup key matching both Int types and String types
            val mappedKey = remember(details, selectedSeasonNum) {
                details.episodes?.keys?.find { it == selectedSeasonNum.toString() || it.toIntOrNull() == selectedSeasonNum }
            }
            val listEpisodes = if (mappedKey != null) details.episodes?.get(mappedKey) ?: emptyList() 
                               else details.episodes?.values?.firstOrNull() ?: emptyList()

            Column(modifier = Modifier.fillMaxWidth().height(420.dp)) {
                // Seasons Selection Capsules Row
                val seasonsList = remember(details) {
                    if (!details.seasons.isNullOrEmpty()) {
                        details.seasons
                    } else if (!details.episodes.isNullOrEmpty()) {
                        details.episodes.keys.mapNotNull { k ->
                            k.toIntOrNull()?.let { num ->
                                XtreamSeason(name = "الموسم $num", seasonNumber = num)
                            }
                        }.sortedBy { it.seasonNumber }
                    } else {
                        listOf(XtreamSeason(name = "الموسم 1", seasonNumber = 1))
                    }
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(seasonsList) { s ->
                        val num = s.seasonNumber ?: 1
                        val isSelected = selectedSeasonNum == num
                        Box(
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.small)
                                .background(if (isSelected) Color(0xFFFF5722) else Color(0xFF282635))
                                .clickable { selectedSeasonNum = num }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = s.name ?: "موسم $num",
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                Divider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(bottom = 12.dp))

                // Episodes Scroll list
                if (listEpisodes.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("عفواً، لا توجد حلقات متاحة لهذا الموسم!", color = Color.White.copy(alpha = 0.5f))
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(listEpisodes) { ep ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(Color(0xFF282635))
                                    .clickable {
                                        onEpisodeClick(ep)
                                        onClose()
                                    }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayCircle,
                                    contentDescription = "Play",
                                    tint = Color(0xFFFF5722),
                                    modifier = Modifier.size(32.dp)
                                )
                                Column {
                                    Text(
                                        text = "الحلقة ${ep.getSafeEpisodeNum()}: ${ep.title ?: "بدون عنوان"}",
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    val dur = ep.info?.duration
                                    if (!dur.isNullOrBlank()) {
                                        Text(
                                            text = "المدة: $dur دقيقة ⏱️",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.5f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        containerColor = Color(0xFF1E1C29),
        shape = MaterialTheme.shapes.extraLarge
    )
}

@Composable
fun MovieDetailDialog(
    movie: XtreamStream,
    isFav: Boolean,
    onToggleFav: () -> Unit,
    onPlayClick: () -> Unit,
    onClose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onClose) {
                Text("إغـلاق", color = Color(0xFFFF5722))
            }
        },
        title = {
            Text(
                movie.name ?: "تفاصيل الفيلم",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Right
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Large Poster Cover
                Card(
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .size(160.dp, 220.dp)
                        .padding(bottom = 16.dp)
                ) {
                    if (!movie.streamIcon.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(movie.streamIcon)
                                .crossfade(true)
                                .build(),
                            placeholder = painterResource(id = R.drawable.ic_loop_logo),
                            error = painterResource(id = R.drawable.ic_loop_logo),
                            contentDescription = movie.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.sweepGradient(listOf(Color(0xFF8E24AA), Color(0xFFFF5722), Color(0xFF8E24AA)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = movie.name?.take(1) ?: "?",
                                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }

                // Play & Favorites Actions Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            onPlayClick()
                            onClose()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5722)),
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Play", modifier = Modifier.padding(end = 4.dp))
                        Text("تشغيل الفـيلم", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onToggleFav,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Fav",
                            tint = if (isFav) Color.Red else Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Movie Info Metadata Details
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF282635), shape = MaterialTheme.shapes.medium)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("النوع:", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.6f))
                        Text("فيلم سينمائي 🎬", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("امتداد البث:", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.6f))
                        Text(if (movie.containerExtension.isNullOrBlank()) "mp4" else movie.containerExtension, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("رقم المعرّف (ID):", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.6f))
                        Text(movie.getSafeStreamId().toString(), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }
            }
        },
        containerColor = Color(0xFF1E1C29),
        shape = MaterialTheme.shapes.extraLarge
    )
}
