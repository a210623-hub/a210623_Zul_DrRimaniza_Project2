package com.example.a210623_zul_drrimaniza_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a210623_zul_drrimaniza_project2.ui.theme.SmartHygieneTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartHygieneTheme {
                Surface(color = MaterialTheme.colorScheme.surface) {
                    SmartHygieneApp()
                }
            }
        }
    }
}

// ── Routes ──────────────────────────────────────────────
object Routes {
    const val HOME = "home"
    const val ADD_REMINDER = "add_reminder?id={id}"
    const val REMINDER_DETAIL = "reminder_detail/{reminderId}"
    const val PROOF_CAPTURE = "proof_capture/{reminderId}"
    const val VALIDATION_HISTORY = "validation_history"
    const val VALIDATION_DETAIL = "validation_detail/{date}"
    const val REWARDS = "rewards"
    const val CERTIFICATE = "certificate"
    const val PROFILE = "profile"
    const val COMMUNITY_BOARD = "community_board"

    fun reminderDetail(id: Int) = "reminder_detail/$id"
    fun proofCapture(id: Int) = "proof_capture/$id"
    fun validationDetail(date: String) = "validation_detail/$date"
}

// ── Root Composable ─────────────────────────────────────
@Composable
fun SmartHygieneApp() {
    val navController = rememberNavController()
    val vm: HygieneViewModel = viewModel()

    val bottomNavScreens = listOf(Routes.HOME, Routes.REWARDS, Routes.CERTIFICATE, Routes.PROFILE)
    val currentEntry by navController.currentBackStackEntryAsState()
    val showBottomBar = currentEntry?.destination?.route in bottomNavScreens

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavigationBar(navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(navController = navController, vm = vm)
            }
            composable(
                route = Routes.ADD_REMINDER,
                arguments = listOf(navArgument("id") {
                    type = NavType.IntType
                    defaultValue = -1
                })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: -1
                AddReminderScreen(navController = navController, vm = vm, editingId = id)
            }
            composable(
                route = Routes.REMINDER_DETAIL,
                arguments = listOf(navArgument("reminderId") { type = NavType.IntType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("reminderId") ?: return@composable
                ReminderDetailScreen(navController = navController, vm = vm, reminderId = id)
            }
            composable(
                route = Routes.PROOF_CAPTURE,
                arguments = listOf(navArgument("reminderId") { type = NavType.IntType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("reminderId") ?: return@composable
                ProofCaptureScreen(navController = navController, vm = vm, reminderId = id)
            }
            composable(Routes.VALIDATION_HISTORY) {
                ValidationHistoryScreen(navController = navController, vm = vm)
            }
            composable(
                route = Routes.VALIDATION_DETAIL,
                arguments = listOf(navArgument("date") { type = NavType.StringType })
            ) { backStackEntry ->
                val date = backStackEntry.arguments?.getString("date") ?: return@composable
                ValidationDetailScreen(navController = navController, vm = vm, date = date)
            }
            composable(Routes.REWARDS) {
                RewardsScreen(navController = navController, vm = vm)
            }
            composable(Routes.CERTIFICATE) {
                CertificateScreen(navController = navController, vm = vm)
            }
            composable(Routes.PROFILE) {
                ProfileScreen(navController = navController, vm = vm)
            }
            composable(Routes.COMMUNITY_BOARD) {
                CommunityBoardScreen(navController = navController, vm = vm)
            }
        }
    }
}

// ── Bottom Navigation Bar ───────────────────────────────
@Composable
fun BottomNavigationBar(navController: NavController) {
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 4.dp,
        modifier = Modifier.height(70.dp)
    ) {
        NavigationBarItem(
            selected = currentRoute == Routes.HOME,
            onClick = { navController.navigate(Routes.HOME) { launchSingleTop = true } },
            icon = { Text("🏠") },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = currentRoute == Routes.REWARDS,
            onClick = { navController.navigate(Routes.REWARDS) { launchSingleTop = true } },
            icon = { Text("🎁") },
            label = { Text("Rewards") }
        )
        NavigationBarItem(
            selected = currentRoute == Routes.CERTIFICATE,
            onClick = { navController.navigate(Routes.CERTIFICATE) { launchSingleTop = true } },
            icon = { Text("📜") },
            label = { Text("Cert") }
        )
        NavigationBarItem(
            selected = currentRoute == Routes.PROFILE,
            onClick = { navController.navigate(Routes.PROFILE) { launchSingleTop = true } },
            icon = { Text("👤") },
            label = { Text("Profile") }
        )
    }
}
