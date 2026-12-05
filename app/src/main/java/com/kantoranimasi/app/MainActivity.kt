package com.kantoranimasi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kantoranimasi.app.data.StudioStore
import com.kantoranimasi.app.ui.AnalyticsScreen
import com.kantoranimasi.app.ui.EpisodesScreen
import com.kantoranimasi.app.ui.FinanceScreen
import com.kantoranimasi.app.ui.HomeScreen
import com.kantoranimasi.app.ui.KantorAnimasiTheme
import com.kantoranimasi.app.ui.KantorScreen
import com.kantoranimasi.app.ui.PostingScreen
import com.kantoranimasi.app.ui.ReportsScreen
import com.kantoranimasi.app.ui.TasksScreen

data class BottomNavItem(val route: String, val label: String, val icon: ImageVector)

val bottomNavItems = listOf(
    BottomNavItem("beranda", "Beranda", Icons.Filled.Home),
    BottomNavItem("tugas", "Tugas", Icons.Filled.Assignment),
    BottomNavItem("episode", "Episode", Icons.Filled.Description),
    BottomNavItem("laporan", "Laporan", Icons.Filled.Inbox),
    BottomNavItem("keuangan", "Keuangan", Icons.Filled.Savings)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = StudioStore(applicationContext)
        setContent {
            KantorAnimasiTheme {
                val navController = rememberNavController()
                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            val current by navController.currentBackStackEntryAsState()
                            val currentRoute = current?.destination?.route
                            bottomNavItems.forEach { item ->
                                NavigationBarItem(
                                    selected = currentRoute == item.route,
                                    onClick = {
                                        navController.navigate(item.route) { launchSingleTop = true }
                                    },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label) }
                                )
                            }
                        }
                    }
                ) { padding ->
                    NavHost(
                        navController = navController,
                        startDestination = "beranda",
                        modifier = Modifier.padding(padding)
                    ) {
                        composable("beranda") { HomeScreen(store, navController) }
                        composable("kantor") { KantorScreen(store, navController) }
                        composable("tugas") { TasksScreen(store) }
                        composable("episode") { EpisodesScreen() }
                        composable("laporan") { ReportsScreen(store) }
                        composable("posting") { PostingScreen() }
                        composable("keuangan") { FinanceScreen(store) }
                        composable("analitik") { AnalyticsScreen() }
                    }
                }
            }
        }
    }
}
