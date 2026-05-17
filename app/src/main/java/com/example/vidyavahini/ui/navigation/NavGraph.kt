package com.example.vidyavahini.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.vidyavahini.data.VahiniRepository
import com.example.vidyavahini.ui.screens.*
import com.example.vidyavahini.viewmodel.*

@Composable
fun NavGraph(repository: VahiniRepository) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        composable(Screen.Splash.route) {
            SplashScreen(onFinished = {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }

        composable(Screen.Home.route) {
            val pingVM: PingViewModel = viewModel(factory = PingViewModelFactory(repository))
            val routeVM: RouteViewModel = viewModel(factory = RouteViewModelFactory(repository))
            HomeScreen(
                pingViewModel = pingVM,
                routeViewModel = routeVM,
                onGoToRoutes = { navController.navigate(Screen.RouteList.route) },
                onNavigateToHome = { /* already here */ },
                onNavigateToRoutes = { navController.navigate(Screen.RouteList.route) }
            )
        }

        composable(Screen.RouteList.route) {
            val routeVM: RouteViewModel = viewModel(factory = RouteViewModelFactory(repository))
            val pingVM: PingViewModel = viewModel(factory = PingViewModelFactory(repository))
            RouteListScreen(
                routeViewModel = routeVM,
                pingViewModel = pingVM,
                onRouteClick = { routeId -> navController.navigate(Screen.RouteDetail.createRoute(routeId)) },
                onNavigateToHome = { navController.navigate(Screen.Home.route) },
                onNavigateToRoutes = { /* already here */ }
            )
        }

        composable(
            route = Screen.RouteDetail.route,
            arguments = listOf(navArgument("routeId") { type = NavType.IntType })
        ) { back ->
            val routeId = back.arguments?.getInt("routeId") ?: return@composable
            val pingVM: PingViewModel = viewModel(factory = PingViewModelFactory(repository))
            val routeVM: RouteViewModel = viewModel(factory = RouteViewModelFactory(repository))
            RouteDetailScreen(
                routeId = routeId,
                pingViewModel = pingVM,
                routeViewModel = routeVM,
                onBack = { navController.popBackStack() },
                onSendPing = { navController.navigate(Screen.SendPing.createRoute(routeId)) }
            )
        }

        composable(
            route = Screen.SendPing.route,
            arguments = listOf(navArgument("routeId") { type = NavType.IntType })
        ) { back ->
            val routeId = back.arguments?.getInt("routeId") ?: return@composable
            val pingVM: PingViewModel = viewModel(factory = PingViewModelFactory(repository))
            val routeVM: RouteViewModel = viewModel(factory = RouteViewModelFactory(repository))
            SendPingScreen(
                routeId = routeId,
                pingViewModel = pingVM,
                routeViewModel = routeVM,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
