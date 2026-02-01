package com.example.agoralivestream.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.agoralivestream.ui.theme.*

@Composable
fun ControlButtons(
    isJoined: Boolean,
    isVideoEnabled: Boolean,
    isAudioEnabled: Boolean,
    onJoinLeave: () -> Unit,
    onToggleVideo: () -> Unit,
    onToggleAudio: () -> Unit,
    onSwitchCamera: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SurfaceColor)
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Main Join/Leave Button
        Button(
            onClick = onJoinLeave,
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isJoined) DisconnectedRed else ConnectedGreen
            ),
            shape = MaterialTheme.shapes.medium
        ) {
            Icon(
                imageVector = if (isJoined) Icons.Default.ExitToApp else Icons.Default.VideoCall,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isJoined) "Leave Channel" else "Join Channel",
                fontSize = 16.sp,
                style = MaterialTheme.typography.labelLarge
            )
        }

        // Control Buttons Row
        if (isJoined) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ControlButton(
                    icon = if (isVideoEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                    label = if (isVideoEnabled) "Camera On" else "Camera Off",
                    isActive = isVideoEnabled,
                    onClick = onToggleVideo
                )

                ControlButton(
                    icon = if (isAudioEnabled) Icons.Default.Mic else Icons.Default.MicOff,
                    label = if (isAudioEnabled) "Unmuted" else "Muted",
                    isActive = isAudioEnabled,
                    onClick = onToggleAudio
                )

                ControlButton(
                    icon = Icons.Default.Cameraswitch,
                    label = "Switch",
                    isActive = true,
                    onClick = onSwitchCamera
                )
            }
        }
    }
}

@Composable
private fun ControlButton(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(56.dp)
                .background(
                    color = if (isActive) ButtonBackground else DisconnectedRed.copy(alpha = 0.8f),
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }

        Text(
            text = label,
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 12.sp,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
