package com.example.vidyavahini.ui.navigation

sealed class Screen(val route: String) {
    object Splash     : Screen("splash")
    object Home       : Screen("home")
    object RouteList  : Screen("route_list")
    object RouteDetail : Screen("route_detail/{routeId}") {
        fun createRoute(routeId: Int) = "route_detail/$routeId"
    }
    object SendPing   : Screen("send_ping/{routeId}") {
        fun createRoute(routeId: Int) = "send_ping/$routeId"
    }
}
