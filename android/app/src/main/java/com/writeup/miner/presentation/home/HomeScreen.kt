package com.writeup.miner.presentation.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.writeup.miner.domain.model.Article
import com.writeup.miner.presentation.components.ArticleCard
import com.writeup.miner.presentation.components.SourceFilterChips
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onArticleClick: (Article) -> Unit,
    onSearchClick: () -> Unit,
    onBookmarksClick: () -> Unit,
    onSourcesClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val lazyListState = rememberLazyListState()

    val showScrollToTop by remember {
        derivedStateOf { lazyListState.firstVisibleItemIndex > 0 }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                DrawerContent(
                    onHomeClick = {
                        scope.launch {
                            drawerState.close()
                            viewModel.filterBySource(null)
                            viewModel.filterByTag(null)
                        }
                    },
                    onBookmarksClick = {
                        scope.launch {
                            drawerState.close()
                            onBookmarksClick()
                        }
                    },
                    onSourcesClick = {
                        scope.launch {
                            drawerState.close()
                            onSourcesClick()
                        }
                    },
                    onSettingsClick = {
                        scope.launch {
                            drawerState.close()
                            onSettingsClick()
                        }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Writeup Miner") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    actions = {
                        IconButton(onClick = onSearchClick) {
                            Icon(Icons.Default.Search, contentDescription = "Search")
                        }
                        IconButton(onClick = onSettingsClick) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            },
            floatingActionButton = {
                if (showScrollToTop) {
                    FloatingActionButton(
                        onClick = {
                            scope.launch {
                                lazyListState.animateScrollToItem(0)
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = "Scroll to top"
                        )
                    }
                }
            }
        ) { paddingValues ->
            SwipeRefresh(
                state = rememberSwipeRefreshState(uiState.isRefreshing),
                onRefresh = { viewModel.refreshArticles() },
                modifier = Modifier.padding(paddingValues)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Source and category filter chips
                    SourceFilterChips(
                        selectedSource = uiState.selectedSource,
                        selectedTag = uiState.selectedTag,
                        onSourceSelected = { viewModel.filterBySource(it) },
                        onTagSelected = { viewModel.filterByTag(it) }
                    )

                    // Articles list
                    when {
                        uiState.isLoading && uiState.articles.isEmpty() -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        uiState.error != null && uiState.articles.isEmpty() -> {
                            ErrorContent(
                                error = uiState.error!!,
                                onRetry = { viewModel.loadArticles() }
                            )
                        }

                        uiState.articles.isEmpty() -> {
                            EmptyContent()
                        }

                        else -> {
                            ArticleList(
                                articles = uiState.articles,
                                lazyListState = lazyListState,
                                onArticleClick = onArticleClick,
                                onBookmarkClick = { viewModel.toggleBookmark(it) },
                                onTagClick = { tag -> viewModel.filterByTag(tag) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerContent(
    onHomeClick: () -> Unit,
    onBookmarksClick: () -> Unit,
    onSourcesClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(16.dp)
    ) {
        Text(
            text = "Writeup Miner",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        HorizontalDivider()

        Spacer(modifier = Modifier.height(16.dp))

        NavigationDrawerItem(
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Home") },
            selected = true,
            onClick = onHomeClick
        )

        Spacer(modifier = Modifier.height(8.dp))

        NavigationDrawerItem(
            icon = { Icon(Icons.Default.Bookmark, contentDescription = null) },
            label = { Text("Bookmarks") },
            selected = false,
            onClick = onBookmarksClick
        )

        Spacer(modifier = Modifier.height(8.dp))

        NavigationDrawerItem(
            icon = { Icon(Icons.Default.RssFeed, contentDescription = null) },
            label = { Text("Security Sources") },
            selected = false,
            onClick = onSourcesClick
        )

        Spacer(modifier = Modifier.height(8.dp))

        NavigationDrawerItem(
            icon = { Icon(Icons.Default.Settings, contentDescription = null) },
            label = { Text("Settings") },
            selected = false,
            onClick = onSettingsClick
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "v3.0.0 Engine",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun ArticleList(
    articles: List<Article>,
    lazyListState: LazyListState,
    onArticleClick: (Article) -> Unit,
    onBookmarkClick: (Long) -> Unit,
    onTagClick: (String) -> Unit
) {
    LazyColumn(
        state = lazyListState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = articles,
            key = { it.id }
        ) { article ->
            ArticleCard(
                article = article,
                onClick = { onArticleClick(article) },
                onBookmarkClick = { onBookmarkClick(article.id) },
                onTagClick = onTagClick
            )
        }
    }
}

@Composable
private fun ErrorContent(
    error: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Error: $error",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

@Composable
private fun EmptyContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "No articles found",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Try clearing filters or pull down to refresh",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}
