package com.example.vidyavahini.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vidyavahini.ui.components.BottomNavigationBar
import com.example.vidyavahini.ui.components.PingStatusCard
import com.example.vidyavahini.ui.theme.PrimaryBlue
import com.example.vidyavahini.ui.theme.SafeGreen
import com.example.vidyavahini.viewmodel.PingViewModel
import com.example.vidyavahini.viewmodel.RouteViewModel

@Composable
fun HomeScreen(
    pingViewModel: PingViewModel,
    routeViewModel: RouteViewModel,
    onGoToRoutes: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToRoutes: () -> Unit
) {
    // seed sample routes on first launch
    LaunchedEffect(Unit) {
        routeViewModel.seedDefaultRoutes()
    }

    val recentPings by pingViewModel.recentPings.collectAsState()
    var safeReachSent by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                currentRoute = "home",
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
            // Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryBlue),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🚌 Vidya-Vahini",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Your Student Commute Buddy",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onGoToRoutes,
                    modifier = Modifier
                        .weight(1f)
                        .height(72.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🗺️", fontSize = 18.sp)
                        Text("View Routes", fontSize = 12.sp)
                    }
                }
                Button(
                    onClick = {
                        safeReachSent = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(72.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (safeReachSent) SafeGreen else MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (safeReachSent) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
                        } else {
                            Text("✅", fontSize = 18.sp)
                        }
                        Text(
                            text = if (safeReachSent) "Notified!" else "Safe-Reach",
                            fontSize = 12.sp
                        )
                    }
                }
            }

            if (safeReachSent) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SafeGreen.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "✅  Safe-Reach notification sent to parents/friends!",
                        modifier = Modifier.padding(12.dp),
                        color = SafeGreen,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Recent Bus Updates",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (recentPings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📡", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No updates yet.", color = Color.Gray)
                        Text("Go to Routes and send a Ping!", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(recentPings) { ping ->
                        PingStatusCard(ping = ping)
                    }
                }
            }
        }
    }
}
