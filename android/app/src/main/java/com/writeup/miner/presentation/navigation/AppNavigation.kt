package com.writeup.miner.presentation.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.writeup.miner.presentation.bookmarks.BookmarksScreen
import com.writeup.miner.presentation.detail.ArticleDetailScreen
import com.writeup.miner.presentation.home.HomeScreen
import com.writeup.miner.presentation.search.SearchScreen
import com.writeup.miner.presentation.settings.SettingsScreen
import com.writeup.miner.presentation.sources.SourcesScreen
import com.writeup.miner.presentation.webview.WebViewScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Bookmarks : Screen("bookmarks")
    object Sources : Screen("sources")
    object Search : Screen("search?query={query}") {
        fun createRoute(query: String? = null) =
            if (!query.isNullOrBlank()) "search?query=${Uri.encode(query)}" else "search"
    }
    object Settings : Screen("settings")
    object ArticleDetail : Screen("article_detail/{articleId}") {
        fun createRoute(articleId: Long) = "article_detail/$articleId"
    }
    object WebView : Screen("webview?url={url}&title={title}") {
        fun createRoute(url: String, title: String = "Article") =
            "webview?url=${Uri.encode(url)}&title=${Uri.encode(title)}"
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onArticleClick = { article ->
                    navController.navigate(Screen.WebView.createRoute(article.getReadableUrl(), article.title))
                },
                onSearchClick = {
                    navController.navigate(Screen.Search.createRoute())
                },
                onBookmarksClick = {
                    navController.navigate(Screen.Bookmarks.route)
                },
                onSourcesClick = {
                    navController.navigate(Screen.Sources.route)
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable(Screen.Bookmarks.route) {
            BookmarksScreen(
                onArticleClick = { article ->
                    navController.navigate(Screen.WebView.createRoute(article.getReadableUrl(), article.title))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Sources.route) {
            SourcesScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ArticleDetail.route,
            arguments = listOf(
                navArgument("articleId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val articleId = backStackEntry.arguments?.getLong("articleId") ?: 0L
            ArticleDetailScreen(
                articleId = articleId,
                onBackClick = { navController.popBackStack() },
                onReadArticle = { url ->
                    navController.navigate(Screen.WebView.createRoute(url))
                },
                onTagClick = { tag ->
                    navController.navigate(Screen.Search.createRoute(tag))
                }
            )
        }

        composable(
            route = Screen.Search.route,
            arguments = listOf(
                navArgument("query") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val query = backStackEntry.arguments?.getString("query")
            SearchScreen(
                initialQuery = query,
                onArticleClick = { article ->
                    navController.navigate(Screen.WebView.createRoute(article.getReadableUrl(), article.title))
                },
                onBackClick = { navController.popBackStack() },
                onTagClick = { tag ->
                    navController.navigate(Screen.Search.createRoute(tag))
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.WebView.route,
            arguments = listOf(
                navArgument("url") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument("title") {
                    type = NavType.StringType
                    defaultValue = "Article"
                }
            )
        ) { backStackEntry ->
            val url = backStackEntry.arguments?.getString("url") ?: ""
            val title = backStackEntry.arguments?.getString("title") ?: "Article"
            WebViewScreen(
                url = Uri.decode(url),
                title = Uri.decode(title),
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
