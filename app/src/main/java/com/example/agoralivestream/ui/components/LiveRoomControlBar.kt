package com.example.agoralivestream.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.agoralivestream.ui.theme.*

@Composable
fun LiveRoomControlBar(
    isAudioEnabled: Boolean,
    isVideoEnabled: Boolean,
    onToggleAudio: () -> Unit,
    onToggleVideo: () -> Unit,
    onSwitchCamera: () -> Unit,
    onLeaveRoom: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(DarkBackground)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LiveRoomControlButton(
            icon = if (isAudioEnabled) Icons.Default.Mic else Icons.Default.MicOff,
            contentDescription = if (isAudioEnabled) "Mute" else "Unmute",
            containerColor = if (isAudioEnabled) LiveRoomControlBg else LiveRoomControlHighlight,
            iconTint = if (isAudioEnabled) Color.White else Color.Black,
            onClick = onToggleAudio
        )

        LiveRoomControlButton(
            icon = if (isVideoEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
            contentDescription = if (isVideoEnabled) "Video Off" else "Video On",
            containerColor = if (isVideoEnabled) LiveRoomControlBg else LiveRoomControlHighlight,
            iconTint = if (isVideoEnabled) Color.White else Color.Black,
            onClick = onToggleVideo
        )

        LiveRoomControlButton(
            icon = Icons.Default.Cameraswitch,
            contentDescription = "Switch Camera",
            containerColor = LiveRoomControlBg,
            iconTint = Color.White,
            onClick = onSwitchCamera
        )

        LiveRoomControlButton(
            icon = Icons.Default.ExitToApp,
            contentDescription = "Leave Room",
            containerColor = DisconnectedRed,
            iconTint = Color.White,
            onClick = onLeaveRoom
        )
    }
}

@Composable
private fun LiveRoomControlButton(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    iconTint: Color = Color.White,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(56.dp)
            .background(containerColor, CircleShape)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(28.dp)
        )
    }
}
