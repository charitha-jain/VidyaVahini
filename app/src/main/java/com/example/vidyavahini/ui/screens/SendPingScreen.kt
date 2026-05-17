package com.example.vidyavahini.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.vidyavahini.ui.theme.AlertRed
import com.example.vidyavahini.ui.theme.SafeGreen
import com.example.vidyavahini.ui.theme.WarningAmber
import com.example.vidyavahini.viewmodel.PingViewModel
import com.example.vidyavahini.viewmodel.RouteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendPingScreen(
    routeId: Int,
    pingViewModel: PingViewModel,
    routeViewModel: RouteViewModel,
    onBack: () -> Unit
) {
    val routes by routeViewModel.allRoutes.collectAsState()
    val route = routes.find { it.id == routeId }
    val stopList = route?.stops?.split(",")?.map { it.trim() } ?: emptyList()

    var selectedStop by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("ON_TIME") }
    var note by remember { mutableStateOf("") }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Send Bus Ping") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "📍 Where did you see the bus?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // Stop selector
            if (stopList.isEmpty()) {
                Text("Loading stops...", color = Color.Gray)
            } else {
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedStop.ifEmpty { "Select a stop" },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Bus Stop") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        stopList.forEach { stop ->
                            DropdownMenuItem(
                                text = { Text(stop) },
                                onClick = {
                                    selectedStop = stop
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            Text(
                text = "🚦 Bus Status",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // Status toggle row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PingTypeButton(
                    label = "🟢 On Time",
                    selected = selectedType == "ON_TIME",
                    selectedColor = SafeGreen,
                    modifier = Modifier.weight(1f)
                ) { selectedType = "ON_TIME" }

                PingTypeButton(
                    label = "🟡 Delayed",
                    selected = selectedType == "DELAYED",
                    selectedColor = WarningAmber,
                    modifier = Modifier.weight(1f)
                ) { selectedType = "DELAYED" }

                PingTypeButton(
                    label = "🔴 Breakdown",
                    selected = selectedType == "BREAKDOWN",
                    selectedColor = AlertRed,
                    modifier = Modifier.weight(1f)
                ) { selectedType = "BREAKDOWN" }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                placeholder = { Text("e.g. Bus just crossed the bridge") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (selectedStop.isBlank()) {
                        Toast.makeText(context, "Please select a stop", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    pingViewModel.sendPing(
                        routeId = routeId,
                        stopName = selectedStop,
                        pingType = selectedType,
                        note = note,
                        onComplete = {
                            Toast.makeText(context, "Ping sent! 📡 All students on this route are notified.", Toast.LENGTH_LONG).show()
                            onBack()
                        }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("📣  Send Ping to All Students", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
fun PingTypeButton(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) selectedColor else Color.LightGray.copy(alpha = 0.4f),
            contentColor = if (selected) Color.White else Color.DarkGray
        )
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}
