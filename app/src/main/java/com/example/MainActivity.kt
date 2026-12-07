package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.ReziDatabase
import com.example.data.ReziRepository
import com.example.ui.ReziViewModel
import com.example.ui.ReziViewModelFactory
import com.example.ui.screens.BagScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SellScreen
import com.example.ui.theme.ReziTheme
import kotlinx.coroutines.launch

private object ReziRoutes {
    const val HOME = "home"
    const val SAVED = "saved"
    const val SELL = "sell"
    const val BAG = "bag"
    const val PROFILE = "profile"
    const val DETAIL = "detail/{itemId}"

    fun detailRoute(itemId: Long) = "detail/$itemId"
}

private data class NavDestinationItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = ReziDatabase.getInstance(applicationContext)
        val repository = ReziRepository(database.reziDao())

        setContent {
            ReziTheme {
                val viewModel: ReziViewModel = viewModel(
                    factory = ReziViewModelFactory(repository)
                )
                ReziApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun ReziApp(viewModel: ReziViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val topLevelItems = listOf(
        NavDestinationItem(
            route = ReziRoutes.HOME,
            labelRes = R.string.nav_discover,
            selectedIcon = Icons.Filled.Explore,
            unselectedIcon = Icons.Outlined.Explore
        ),
        NavDestinationItem(
            route = ReziRoutes.SAVED,
            labelRes = R.string.nav_saved,
            selectedIcon = Icons.Filled.Favorite,
            unselectedIcon = Icons.Outlined.FavoriteBorder,
            badgeCount = uiState.wishlistedItems.size
        ),
        NavDestinationItem(
            route = ReziRoutes.SELL,
            labelRes = R.string.nav_sell,
            selectedIcon = Icons.Filled.AddCircle,
            unselectedIcon = Icons.Outlined.AddCircleOutline
        ),
        NavDestinationItem(
            route = ReziRoutes.BAG,
            labelRes = R.string.nav_bag,
            selectedIcon = Icons.Filled.ShoppingBag,
            unselectedIcon = Icons.Outlined.ShoppingBag,
            badgeCount = uiState.bagItems.size
        ),
        NavDestinationItem(
            route = ReziRoutes.PROFILE,
            labelRes = R.string.nav_closet,
            selectedIcon = Icons.Filled.Checkroom,
            unselectedIcon = Icons.Outlined.Checkroom
        )
    )

    val isTopLevelRoute = topLevelItems.any { it.route == currentRoute }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (isTopLevelRoute && !useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        topLevelItems.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val labelText = stringResource(dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    NavIconWithBadge(
                                        icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        label = labelText,
                                        badgeCount = dest.badgeCount
                                    )
                                },
                                label = {
                                    Text(
                                        text = labelText,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevelRoute && useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        topLevelItems.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val labelText = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    NavIconWithBadge(
                                        icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        label = labelText,
                                        badgeCount = dest.badgeCount
                                    )
                                },
                                label = { Text(labelText) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = ReziRoutes.HOME
                    ) {
                        composable(ReziRoutes.HOME) {
                            HomeScreen(
                                uiState = uiState,
                                onSearchQueryChange = viewModel::onSearchQueryChange,
                                onCategorySelect = viewModel::onCategorySelect,
                                onConditionSelect = viewModel::onConditionSelect,
                                onSortSelect = viewModel::onSortSelect,
                                onResetFilters = viewModel::resetFilters,
                                onItemClick = { id -> navController.navigate(ReziRoutes.detailRoute(id)) },
                                onWishlistToggle = viewModel::toggleWishlist,
                                onBagClick = { navigateTopLevel(ReziRoutes.BAG) }
                            )
                        }

                        composable(ReziRoutes.SAVED) {
                            SavedScreen(
                                wishlistedItems = uiState.wishlistedItems,
                                onItemClick = { id -> navController.navigate(ReziRoutes.detailRoute(id)) },
                                onWishlistToggle = viewModel::toggleWishlist,
                                onMoveToBag = { id ->
                                    viewModel.setInBag(id, true)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Moved to your ReZI Bag")
                                    }
                                },
                                onExploreClick = { navigateTopLevel(ReziRoutes.HOME) }
                            )
                        }

                        composable(ReziRoutes.SELL) {
                            SellScreen(
                                onPublishListing = { title, brand, cat, cond, size, price, origPrice, desc, mat, imgKey, done ->
                                    viewModel.publishListing(
                                        title = title,
                                        brand = brand,
                                        category = cat,
                                        condition = cond,
                                        size = size,
                                        price = price,
                                        originalPrice = origPrice,
                                        description = desc,
                                        materialNotes = mat,
                                        imageKey = imgKey,
                                        onPublished = { newId ->
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Published \"$title\" to ReZI")
                                            }
                                            done(newId)
                                        }
                                    )
                                },
                                onNavigateToItem = { id ->
                                    navController.navigate(ReziRoutes.detailRoute(id))
                                }
                            )
                        }

                        composable(ReziRoutes.BAG) {
                            BagScreen(
                                uiState = uiState,
                                onItemClick = { id -> navController.navigate(ReziRoutes.detailRoute(id)) },
                                onRemoveFromBag = { id -> viewModel.setInBag(id, false) },
                                onPlaceOrder = viewModel::placeOrder,
                                onDismissOrderConfirmation = viewModel::dismissOrderConfirmation,
                                onViewOrdersClick = { navigateTopLevel(ReziRoutes.PROFILE) },
                                onExploreClick = { navigateTopLevel(ReziRoutes.HOME) }
                            )
                        }

                        composable(ReziRoutes.PROFILE) {
                            ProfileScreen(
                                uiState = uiState,
                                onItemClick = { id -> navController.navigate(ReziRoutes.detailRoute(id)) },
                                onDeleteListing = { id ->
                                    viewModel.deleteUserListing(id)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Listing removed from your closet")
                                    }
                                },
                                onSellClick = { navigateTopLevel(ReziRoutes.SELL) },
                                onExploreClick = { navigateTopLevel(ReziRoutes.HOME) }
                            )
                        }

                        composable(
                            route = ReziRoutes.DETAIL,
                            arguments = listOf(navArgument("itemId") { type = NavType.LongType })
                        ) { entry ->
                            val itemId = entry.arguments?.getLong("itemId") ?: 0L
                            val item by viewModel.observeItem(itemId)
                                .collectAsStateWithLifecycle(initialValue = null)
                            ProductDetailScreen(
                                item = item,
                                onBack = { navController.popBackStack() },
                                onToggleWishlist = viewModel::toggleWishlist,
                                onAddToBag = { id ->
                                    viewModel.setInBag(id, true)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Added to your ReZI Bag")
                                    }
                                },
                                onOpenBag = { navigateTopLevel(ReziRoutes.BAG) },
                                onBuyNow = { id ->
                                    viewModel.setInBag(id, true)
                                    navigateTopLevel(ReziRoutes.BAG)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavIconWithBadge(
    icon: ImageVector,
    label: String,
    badgeCount: Int
) {
    BadgedBox(
        badge = {
            if (badgeCount > 0) {
                Badge(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Text(badgeCount.toString())
                }
            }
        }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label
        )
    }
}
