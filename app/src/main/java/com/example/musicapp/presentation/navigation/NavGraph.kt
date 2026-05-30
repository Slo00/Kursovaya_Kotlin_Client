package com.example.musicapp.presentation.navigation

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.musicapp.presentation.components.MiniPlayer
import com.example.musicapp.presentation.screens.account.AccountScreen
import com.example.musicapp.presentation.screens.album.AlbumDetailScreen
import com.example.musicapp.presentation.screens.album.AlbumDetailViewModel
import com.example.musicapp.presentation.screens.auth.AuthViewModel
import com.example.musicapp.presentation.screens.auth.LoginScreen
import com.example.musicapp.presentation.screens.auth.RegisterScreen
import com.example.musicapp.presentation.screens.home.HomeScreen
import com.example.musicapp.presentation.screens.home.HomeViewModel
import com.example.musicapp.presentation.screens.library.LibraryScreen
import com.example.musicapp.presentation.screens.library.LibraryViewModel
import com.example.musicapp.presentation.screens.player.PlayerScreen
import com.example.musicapp.presentation.screens.player.PlayerViewModel
import com.example.musicapp.presentation.screens.search.SearchScreen
import com.example.musicapp.presentation.screens.search.SearchViewModel

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object Search : Screen("search")
    data object Library : Screen("library")
    data object Account : Screen("account")
    data object Player : Screen("player")
    data object AlbumDetail : Screen("album/{albumId}") {
        fun createRoute(albumId: Long) = "album/$albumId"
    }
}

data class BottomNavItem(val screen: Screen, val icon: ImageVector, val label: String)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Home, Icons.Default.Home, "Главная"),
    BottomNavItem(Screen.Search, Icons.Default.Search, "Поиск"),
    BottomNavItem(Screen.Library, Icons.Default.LibraryMusic, "Библиотека"),
    BottomNavItem(Screen.Account, Icons.Default.AccountCircle, "Аккаунт")
)

@Composable
fun MusicNavGraph(
    isDarkTheme: Boolean = true,
    onToggleTheme: () -> Unit = {}
) {
    val navController = rememberNavController()
    val activity = LocalContext.current as ComponentActivity

    // ViewModels shared across the whole graph are scoped to the Activity.
    val authViewModel: AuthViewModel = hiltViewModel(activity)
    val libraryViewModel: LibraryViewModel = hiltViewModel(activity)
    val playerViewModel: PlayerViewModel = hiltViewModel(activity)

    val startDestination = if (authViewModel.isLoggedIn) Screen.Home.route else Screen.Login.route

    val playerState by playerViewModel.state.collectAsState()
    val libraryState by libraryViewModel.uiState.collectAsState()
    val favoriteIds = libraryState.favoriteIds

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(Screen.Home.route, Screen.Search.route, Screen.Library.route, Screen.Account.route)
    val showMiniPlayer = showBottomBar && playerState.currentTrack != null

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                Column {
                    if (showMiniPlayer) {
                        MiniPlayer(
                            track = playerState.currentTrack!!,
                            isPlaying = playerState.isPlaying,
                            progress = playerState.progress,
                            onPlayPause = { playerViewModel.togglePlayPause() },
                            onNext = { playerViewModel.next() },
                            onClick = { navController.navigate(Screen.Player.route) }
                        )
                    }
                    NavigationBar {
                        bottomNavItems.forEach { item ->
                            NavigationBarItem(
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label) },
                                selected = currentRoute == item.screen.route,
                                onClick = {
                                    if (currentRoute != item.screen.route) {
                                        navController.navigate(item.screen.route) {
                                            popUpTo(Screen.Home.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    authViewModel = authViewModel,
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                    onLoginSuccess = {
                        libraryViewModel.loadData()
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    authViewModel = authViewModel,
                    onNavigateToLogin = { navController.popBackStack() },
                    onRegisterSuccess = {
                        libraryViewModel.loadData()
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                val homeViewModel: HomeViewModel = hiltViewModel()
                HomeScreen(
                    homeViewModel = homeViewModel,
                    favoriteIds = favoriteIds,
                    currentTrackId = playerState.currentTrack?.id,
                    onTrackClick = { track, queue ->
                        playerViewModel.playTrack(track, queue)
                    },
                    onAlbumClick = { albumId ->
                        navController.navigate(Screen.AlbumDetail.createRoute(albumId))
                    },
                    onFavoriteClick = { libraryViewModel.toggleFavorite(it) }
                )
            }

            composable(Screen.Search.route) {
                val searchViewModel: SearchViewModel = hiltViewModel()
                SearchScreen(
                    searchViewModel = searchViewModel,
                    favoriteIds = favoriteIds,
                    currentTrackId = playerState.currentTrack?.id,
                    onTrackClick = { track, queue ->
                        playerViewModel.playTrack(track, queue)
                    },
                    onFavoriteClick = { libraryViewModel.toggleFavorite(it) }
                )
            }

            composable(Screen.Library.route) {
                LibraryScreen(
                    libraryViewModel = libraryViewModel,
                    currentTrackId = playerState.currentTrack?.id,
                    onTrackClick = { track, queue ->
                        playerViewModel.playTrack(track, queue)
                    },
                    onFavoriteClick = { libraryViewModel.toggleFavorite(it) }
                )
            }

            composable(Screen.Account.route) {
                AccountScreen(
                    authViewModel = authViewModel,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Player.route) {
                val currentTrackId = playerState.currentTrack?.id
                PlayerScreen(
                    playerViewModel = playerViewModel,
                    isFavorite = currentTrackId != null && currentTrackId in favoriteIds,
                    playlists = libraryState.playlists,
                    onFavoriteClick = { currentTrackId?.let { libraryViewModel.toggleFavorite(it) } },
                    onAddToPlaylist = { playlistId ->
                        currentTrackId?.let { libraryViewModel.addTrackToPlaylist(playlistId, it) }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.AlbumDetail.route,
                arguments = listOf(navArgument("albumId") { type = NavType.LongType })
            ) {
                val albumDetailViewModel: AlbumDetailViewModel = hiltViewModel()
                AlbumDetailScreen(
                    viewModel = albumDetailViewModel,
                    favoriteIds = favoriteIds,
                    currentTrackId = playerState.currentTrack?.id,
                    onTrackClick = { track, queue ->
                        playerViewModel.playTrack(track, queue)
                    },
                    onFavoriteClick = { libraryViewModel.toggleFavorite(it) },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
