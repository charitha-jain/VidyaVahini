package com.example.vidyavahini.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.vidyavahini.data.BusPing
import com.example.vidyavahini.ui.theme.AlertRed
import com.example.vidyavahini.ui.theme.SafeGreen
import com.example.vidyavahini.ui.theme.WarningAmber
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PingStatusCard(ping: BusPing) {
    val (color, emoji) = when (ping.pingType) {
        "ON_TIME"   -> Pair(SafeGreen, "🟢")
        "DELAYED"   -> Pair(WarningAmber, "🟡")
        "BREAKDOWN" -> Pair(AlertRed, "🔴")
        else        -> Pair(Color.Gray, "⚪")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$emoji  Bus spotted at ${ping.stopName}",
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                if (ping.note.isNotBlank()) {
                    Text(
                        text = ping.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
                Text(
                    text = SimpleDateFormat("hh:mm a, dd MMM", Locale.getDefault())
                        .format(Date(ping.timestamp)),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }
            Text(
                text = ping.pingType.replace("_", " "),
                style = MaterialTheme.typography.labelMedium,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
