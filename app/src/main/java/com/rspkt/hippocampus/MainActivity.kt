package com.rspkt.hippocampus

import android.Manifest
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.rspkt.hippocampus.ui.AppViewModelProvider
import com.rspkt.hippocampus.ui.about.AboutScreen
import com.rspkt.hippocampus.ui.home.HomeScreen
import com.rspkt.hippocampus.ui.home.HomeViewModel
import com.rspkt.hippocampus.ui.setup.SetupScreen
import com.rspkt.hippocampus.ui.theme.HippocampusTheme
import com.rspkt.hippocampus.ui.todo.TodoEntryScreen
import com.rspkt.hippocampus.receiver.NetworkReceiver

class MainActivity : ComponentActivity() {
    // Penampung receiver buat pantau koneksi
    private val networkReceiver = NetworkReceiver()

    // Launcher buat minta izin notifikasi ke user
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // Izin sudah ditangani
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Cek & minta izin notifikasi pas app baru dibuka
        askNotificationPermission()
        setContent {
            HippocampusTheme {
                HippocampusApp()
            }
        }
    }

    // Fungsi buat todong user kasih izin notifikasi (khusus Android 13+)
    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // Mulai dengerin perubahan koneksi pas app aktif
        val intentFilter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        registerReceiver(networkReceiver, intentFilter)
    }

    override fun onStop() {
        super.onStop()
        // Cabut receiver biar gak boros batre pas app gak keliatan
        unregisterReceiver(networkReceiver)
    }
}

@Composable
fun HippocampusApp(
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
    navController: NavHostController = rememberNavController()
) {
    val userName by viewModel.userName.collectAsState()

    if (userName == null) {
        SetupScreen(onSaveName = { viewModel.saveUserName(it) })
    } else {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination?.route

        NavigationSuiteScaffold(
            navigationSuiteItems = {
                AppDestinations.entries.forEach { destination ->
                    item(
                        icon = {
                            Icon(
                                destination.icon,
                                contentDescription = destination.label
                            )
                        },
                        label = { Text(destination.label) },
                        selected = currentDestination == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(AppDestinations.HOME.route) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        ) {
            NavHost(
                navController = navController,
                startDestination = AppDestinations.HOME.route,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(AppDestinations.HOME.route) {
                    HomeScreen(onEditTodo = { todoId ->
                        navController.navigate("edit/$todoId")
                    })
                }
                composable(AppDestinations.NEW.route) {
                    TodoEntryScreen(onNavigateBack = {
                        navController.popBackStack()
                    })
                }
                composable(
                    route = "edit/{todoId}",
                    arguments = listOf(navArgument("todoId") { type = NavType.IntType })
                ) { backStackEntry ->
                    val todoId = backStackEntry.arguments?.getInt("todoId") ?: 0
                    TodoEntryScreen(
                        todoId = todoId,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
                composable(AppDestinations.ABOUT.route) {
                    AboutScreen()
                }
            }
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
    val route: String
) {
    HOME("Home", Icons.Default.Home, "home"),
    NEW("New", Icons.Default.Add, "new"),
    ABOUT("About", Icons.Default.Info, "about"),
}
