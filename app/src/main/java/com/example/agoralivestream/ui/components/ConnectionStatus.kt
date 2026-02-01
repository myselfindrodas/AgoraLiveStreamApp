package com.example.agoralivestream.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.agoralivestream.model.ConnectionState
import com.example.agoralivestream.ui.theme.*

@Composable
fun ConnectionStatus(
    connectionState: ConnectionState,
    userCount: Int,
    modifier: Modifier = Modifier
) {
    val (statusText, statusColor) = when (connectionState) {
        ConnectionState.DISCONNECTED -> "Disconnected" to DisconnectedRed
        ConnectionState.CONNECTING -> "Connecting..." to WarningOrange
        ConnectionState.CONNECTED -> "Connected" to ConnectedGreen
        ConnectionState.RECONNECTING -> "Reconnecting..." to WarningOrange
        ConnectionState.FAILED -> "Failed" to DisconnectedRed
    }

    Row(
        modifier = modifier
            .background(
                color = statusColor.copy(alpha = 0.2f),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(statusColor, shape = androidx.compose.foundation.shape.CircleShape)
        )

        Text(
            text = statusText,
            color = Color.White,
            fontSize = 14.sp,
            style = MaterialTheme.typography.bodyMedium
        )

        if (connectionState == ConnectionState.CONNECTED) {
            Text(
                text = "• $userCount/4 users",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp
            )
        }
    }
}
