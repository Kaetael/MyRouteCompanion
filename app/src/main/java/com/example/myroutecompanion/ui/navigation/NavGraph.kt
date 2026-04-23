package com.example.myroutecompanion.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.myroutecompanion.ui.screens.*
import com.example.myroutecompanion.viewmodel.WorkEntryViewModel

@Composable
fun AppNavigation(viewModel: WorkEntryViewModel) {

    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "reports") {

        // 📋 LISTA DE INFORMES
        composable("reports") {
            ReportListScreen(navController, viewModel)
        }

        // 📊 DETALLE DE INFORME
        composable(
            "report/{reportId}",
            arguments = listOf(navArgument("reportId") { type = NavType.IntType })
        ) { backStackEntry ->

            val reportId = backStackEntry.arguments?.getInt("reportId") ?: 0

            ReportScreen(viewModel, navController, reportId)
        }

        // ➕ CREAR REGISTRO
        composable(
            "create/{reportId}",
            arguments = listOf(navArgument("reportId") { type = NavType.IntType })
        ) { backStackEntry ->

            val reportId = backStackEntry.arguments?.getInt("reportId") ?: 0

            CreateWorkEntryScreen(viewModel, navController, reportId)
        }

        // AJUSTES
        composable("settings") {
            SettingsScreen(viewModel)
        }
    }
}