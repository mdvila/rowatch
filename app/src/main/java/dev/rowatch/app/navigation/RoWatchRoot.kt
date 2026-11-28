package dev.rowatch.app.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import dev.rowatch.app.R
import dev.rowatch.app.feature.about.AboutScreen
import dev.rowatch.app.feature.alerts.detail.ItemDetailScreen
import dev.rowatch.app.feature.alerts.search.CatalogSearchScreen
import dev.rowatch.app.feature.planner.avatar.AvatarScreen
import dev.rowatch.app.feature.planner.outfits.OutfitDetailScreen
import dev.rowatch.app.feature.planner.outfits.OutfitsScreen
import dev.rowatch.app.feature.watchlist.WatchlistScreen

const val ITEM_DETAIL_ROUTE = "item/{itemType}/{id}"
const val AVATAR_ROUTE = "avatar/{username}"
const val OUTFIT_DETAIL_ROUTE = "outfit/{outfitId}"

fun itemDetailRoute(itemType: String, id: Long) = "item/$itemType/$id"

fun avatarRoute(username: String) = "avatar/${Uri.encode(username)}"

fun outfitDetailRoute(outfitId: Long) = "outfit/$outfitId"

enum class Destination(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    Watchlist("watchlist", R.string.nav_watchlist, Icons.Outlined.Visibility),
    Search("search", R.string.nav_search, Icons.Outlined.Search),
    Outfits("outfits", R.string.nav_outfits, Icons.Outlined.Checkroom),
    About("about", R.string.nav_about, Icons.Outlined.Info),
}

@Composable
fun RoWatchRoot(
    deepLinkIntent: Intent? = null,
    onDeepLinkHandled: () -> Unit = {},
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    // A notification tapped while the app is already open (singleTop) lands here.
    LaunchedEffect(deepLinkIntent) {
        if (deepLinkIntent != null) {
            navController.handleDeepLink(deepLinkIntent)
            onDeepLinkHandled()
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Destination.entries.forEach { dest ->
                    NavigationBarItem(
                        selected = currentRoute == dest.route,
                        onClick = {
                            navController.navigate(dest.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(dest.icon, contentDescription = null) },
                        label = { Text(stringResource(dest.labelRes)) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Destination.Watchlist.route,
            modifier = Modifier.padding(padding),
        ) {
            composable(Destination.Watchlist.route) {
                WatchlistScreen(onItemClick = { itemType, id ->
                    navController.navigate(itemDetailRoute(itemType, id))
                })
            }
            composable(Destination.Search.route) {
                CatalogSearchScreen(onItemClick = { itemType, id ->
                    navController.navigate(itemDetailRoute(itemType, id))
                })
            }
            composable(Destination.Outfits.route) {
                OutfitsScreen(
                    onLookup = { username -> navController.navigate(avatarRoute(username)) },
                    onOutfitClick = { id -> navController.navigate(outfitDetailRoute(id)) },
                )
            }
            composable(Destination.About.route) { AboutScreen() }
            composable(
                ITEM_DETAIL_ROUTE,
                deepLinks = listOf(navDeepLink { uriPattern = "rowatch://item/{itemType}/{id}" }),
            ) {
                ItemDetailScreen(onBack = { navController.popBackStack() })
            }
            composable(AVATAR_ROUTE) {
                AvatarScreen(
                    onBack = { navController.popBackStack() },
                    onItemClick = { itemType, id ->
                        navController.navigate(itemDetailRoute(itemType, id))
                    },
                )
            }
            composable(OUTFIT_DETAIL_ROUTE) {
                OutfitDetailScreen(
                    onBack = { navController.popBackStack() },
                    onItemClick = { itemType, id ->
                        navController.navigate(itemDetailRoute(itemType, id))
                    },
                )
            }
        }
    }
}
