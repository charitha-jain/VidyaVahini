package com.example.vidyavahini.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vidyavahini.ui.components.PingStatusCard
import com.example.vidyavahini.ui.theme.PrimaryBlue
import com.example.vidyavahini.ui.theme.SafeGreen
import com.example.vidyavahini.ui.theme.WarningAmber
import com.example.vidyavahini.ui.theme.AlertRed
import com.example.vidyavahini.viewmodel.PingViewModel
import com.example.vidyavahini.viewmodel.RouteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteDetailScreen(
    routeId: Int,
    pingViewModel: PingViewModel,
    routeViewModel: RouteViewModel,
    onBack: () -> Unit,
    onSendPing: () -> Unit
) {
    val routes by routeViewModel.allRoutes.collectAsState()
    val route = routes.find { it.id == routeId }
    val pings by pingViewModel.pingsForRoute(routeId).collectAsState()
    val latestPing by pingViewModel.latestPing(routeId).collectAsState()

    val stopList = route?.stops?.split(",")?.map { it.trim() } ?: emptyList()

    // Compute ETA if we have a latest ping
    val etaMinutes = if (latestPing != null && stopList.size > 1) {
        // Show ETA to last stop (college)
        pingViewModel.calculateEta(stopList, latestPing!!.stopName, stopList.last())
    } else -1

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(route?.name ?: "Route Detail") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ETA card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryBlue)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (latestPing == null) {
                            Text("📡  No pings yet for this route", color = Color.White)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Be the first to send a Ping!", color = Color.White.copy(0.8f), fontSize = 13.sp)
                        } else {
                            Text("Bus last seen at:", color = Color.White.copy(0.85f))
                            Text(
                                text = latestPing!!.stopName,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            if (etaMinutes > 0) {
                                Text(
                                    text = "⏱  ETA to College: ~$etaMinutes min",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            } else {
                                Text("🏫  Bus has reached College", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Route line / stop map
            if (stopList.isNotEmpty()) {
                item {
                    Text("Route Stops", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(stopList) { stop ->
                    val isBusHere = latestPing?.stopName?.trim() == stop
                    val isPassed = latestPing != null && stopList.indexOf(stop) < stopList.indexOf(latestPing!!.stopName.trim())
                    RouteStopRow(stopName = stop, isBusHere = isBusHere, isPassed = isPassed)
                }
            }

            // Ping button
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onSendPing,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Text("📣  Send Bus Ping", style = MaterialTheme.typography.titleMedium)
                }
            }

            // Ping history
            if (pings.isNotEmpty()) {
                item {
                    Text("Ping History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(pings.take(10)) { ping ->
                    PingStatusCard(ping = ping)
                }
            }
        }
    }
}

@Composable
fun RouteStopRow(stopName: String, isBusHere: Boolean, isPassed: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(if (isBusHere) 20.dp else 14.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isBusHere -> WarningAmber
                            isPassed  -> SafeGreen
                            else      -> Color.LightGray
                        }
                    )
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(20.dp)
                    .background(Color.LightGray)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stopName,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isBusHere) WarningAmber else if (isPassed) SafeGreen else Color.Gray,
                fontWeight = if (isBusHere) FontWeight.Bold else FontWeight.Normal
            )
            if (isBusHere) {
                Spacer(modifier = Modifier.width(8.dp))
                Text("🚌 HERE", color = WarningAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
