package com.augiearistitosudiarto.studysync.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.augiearistitosudiarto.studysync.ui.auth.LoginScreen
import com.augiearistitosudiarto.studysync.ui.auth.RegisterScreen
import com.augiearistitosudiarto.studysync.ui.auth.SplashScreen
import com.augiearistitosudiarto.studysync.ui.board.KanbanBoardScreen
import com.augiearistitosudiarto.studysync.ui.group.CreateGroupSheet
import com.augiearistitosudiarto.studysync.ui.group.GroupListScreen
import com.augiearistitosudiarto.studysync.ui.group.JoinGroupScreen
import com.augiearistitosudiarto.studysync.ui.profile.MembersScreen
import com.augiearistitosudiarto.studysync.ui.profile.ProfileScreen
import com.augiearistitosudiarto.studysync.ui.task.TaskDetailScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    var showCreateGroup by remember { mutableStateOf(false) }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToGroupList = {
                    navController.navigate(Screen.GroupList.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onLoginSuccess = {
                    navController.navigate(Screen.GroupList.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onNavigateToLogin = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate(Screen.GroupList.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
            )
        }

        composable(Screen.GroupList.route) {
            GroupListScreen(
                onNavigateToBoard = { groupId ->
                    navController.navigate(Screen.Board.createRoute(groupId))
                },
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                onNavigateToJoinGroup = { navController.navigate(Screen.JoinGroup.route) },
                onShowCreateGroup = { showCreateGroup = true },
            )
            if (showCreateGroup) {
                CreateGroupSheet(
                    onDismiss = { showCreateGroup = false },
                    onGroupCreated = { groupId ->
                        showCreateGroup = false
                        navController.navigate(Screen.Board.createRoute(groupId))
                    },
                )
            }
        }

        composable(Screen.JoinGroup.route) {
            JoinGroupScreen(
                onNavigateBack = { navController.popBackStack() },
                onJoined = { groupId ->
                    navController.navigate(Screen.Board.createRoute(groupId)) {
                        popUpTo(Screen.GroupList.route)
                    }
                },
            )
        }

        composable(
            route = Screen.Board.route,
            arguments = listOf(navArgument("groupId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getString("groupId").orEmpty()
            KanbanBoardScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToMembers = {
                    navController.navigate(Screen.Members.createRoute(groupId))
                },
                onNavigateToTaskDetail = { columnId, taskId ->
                    navController.navigate(Screen.TaskDetail.createRoute(groupId, columnId, taskId))
                },
            )
        }

        composable(
            route = Screen.TaskDetail.route,
            arguments = listOf(
                navArgument("groupId") { type = NavType.StringType },
                navArgument("columnId") { type = NavType.StringType },
                navArgument("taskId") { type = NavType.StringType },
            ),
        ) {
            TaskDetailScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onLoggedOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }

        composable(
            route = Screen.Members.route,
            arguments = listOf(navArgument("groupId") { type = NavType.StringType }),
        ) {
            MembersScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
