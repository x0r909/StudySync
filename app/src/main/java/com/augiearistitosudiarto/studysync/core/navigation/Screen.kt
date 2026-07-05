package com.augiearistitosudiarto.studysync.core.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object GroupList : Screen("group_list")
    data object CreateGroup : Screen("create_group")
    data object JoinGroup : Screen("join_group")
    data object Board : Screen("board/{groupId}") {
        fun createRoute(groupId: String) = "board/$groupId"
    }
    data object TaskDetail : Screen("task/{groupId}/{columnId}/{taskId}") {
        fun createRoute(groupId: String, columnId: String, taskId: String) =
            "task/$groupId/$columnId/$taskId"
    }
    data object Profile : Screen("profile")
    data object Members : Screen("members/{groupId}") {
        fun createRoute(groupId: String) = "members/$groupId"
    }
}
