package com.example.vidyavahini.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vidyavahini.data.BusPing
import com.example.vidyavahini.ui.components.BottomNavigationBar
import com.example.vidyavahini.ui.theme.AlertRed
import com.example.vidyavahini.ui.theme.PrimaryBlue
import com.example.vidyavahini.ui.theme.SafeGreen
import com.example.vidyavahini.ui.theme.WarningAmber
import com.example.vidyavahini.viewmodel.PingViewModel
import com.example.vidyavahini.viewmodel.RouteViewModel

@Composable
fun RouteListScreen(
    routeViewModel: RouteViewModel,
    pingViewModel: PingViewModel,
    onRouteClick: (Int) -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToRoutes: () -> Unit
) {
    val routes by routeViewModel.allRoutes.collectAsState()

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                currentRoute = "route_list",
                onNavigateToHome = onNavigateToHome,
                onNavigateToRoutes = onNavigateToRoutes
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Select Your Route",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (routes.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🚌", fontSize = 48.sp)
                        Text("Loading routes...", color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(routes) { route ->
                        val latestPing by pingViewModel.latestPing(route.id).collectAsState()
                        RouteCard(
                            routeName = route.name,
                            latestPing = latestPing,
                            onClick = { onRouteClick(route.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RouteCard(routeName: String, latestPing: BusPing?, onClick: () -> Unit) {
    val (statusColor, statusText, statusEmoji) = when (latestPing?.pingType) {
        "ON_TIME"   -> Triple(SafeGreen, "On Time", "🟢")
        "DELAYED"   -> Triple(WarningAmber, "Delayed", "🟡")
        "BREAKDOWN" -> Triple(AlertRed, "Breakdown", "🔴")
        else        -> Triple(Color.Gray, "No Update", "⚪")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "🚌  $routeName",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                if (latestPing != null) {
                    Text(
                        text = "Last seen: ${latestPing.stopName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                } else {
                    Text(
                        text = "Tap to view or send a ping",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(statusEmoji, fontSize = 22.sp)
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
