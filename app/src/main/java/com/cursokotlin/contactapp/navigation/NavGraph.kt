package com.cursokotlin.contactapp

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cursokotlin.contactapp.screens.ContactDetailScreen
import com.cursokotlin.contactapp.screens.ContactFormScreen
import com.cursokotlin.contactapp.screens.ContactListScreen
import com.cursokotlin.contactapp.screens.EditContactScreen
import com.cursokotlin.contactapp.viewmodel.ContactViewModel

@Composable
fun AppNavigation(viewModel: ContactViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            ContactListScreen(
                navController = navController,
                viewModel = viewModel
            )
        }

        composable("form") {
            ContactFormScreen(
                navController = navController,
                viewModel = viewModel
            )
        }

        composable(
            route = "detail/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            ContactDetailScreen(
                navController = navController,
                viewModel = viewModel,
                contactId = id
            )
        }

        composable(
            route = "edit/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            EditContactScreen(
                navController = navController,
                viewModel = viewModel,
                contactId = id
            )
        }
    }
}