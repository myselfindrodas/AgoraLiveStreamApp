package com.example.agoralivestream.ui.components

import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.agoralivestream.model.UserState
import com.example.agoralivestream.ui.theme.*

@Composable
fun VideoGrid(
    localUserUid: Int,
    remoteUsers: List<UserState>,
    isLocalVideoEnabled: Boolean,
    onSetupLocalVideo: (FrameLayout) -> Unit,
    onSetupRemoteVideo: (Int, FrameLayout) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalUsers = 1 + remoteUsers.size

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        when {
            totalUsers == 1 -> {
                // Only local user - full screen
                VideoView(
                    uid = localUserUid,
                    isLocal = true,
                    isVideoEnabled = isLocalVideoEnabled,
                    onSetupVideo = onSetupLocalVideo,
                    modifier = Modifier.fillMaxSize()
                )
            }
            totalUsers == 2 -> {
                // 2 users - split screen vertically
                Column(modifier = Modifier.fillMaxSize()) {
                    VideoView(
                        uid = localUserUid,
                        isLocal = true,
                        isVideoEnabled = isLocalVideoEnabled,
                        onSetupVideo = onSetupLocalVideo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )

                    remoteUsers.firstOrNull()?.let { user ->
                        RemoteVideoView(
                            user = user,
                            onSetupVideo = onSetupRemoteVideo,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            }
            totalUsers in 3..4 -> {
                // 3-4 users - 2x2 grid
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)) {
                        VideoView(
                            uid = localUserUid,
                            isLocal = true,
                            isVideoEnabled = isLocalVideoEnabled,
                            onSetupVideo = onSetupLocalVideo,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )

                        remoteUsers.getOrNull(0)?.let { user ->
                            RemoteVideoView(
                                user = user,
                                onSetupVideo = onSetupRemoteVideo,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }

                    Row(modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)) {
                        remoteUsers.getOrNull(1)?.let { user ->
                            RemoteVideoView(
                                user = user,
                                onSetupVideo = onSetupRemoteVideo,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        } ?: Spacer(modifier = Modifier.weight(1f))

                        remoteUsers.getOrNull(2)?.let { user ->
                            RemoteVideoView(
                                user = user,
                                onSetupVideo = onSetupRemoteVideo,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        } ?: Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoView(
    uid: Int,
    isLocal: Boolean,
    isVideoEnabled: Boolean,
    onSetupVideo: (FrameLayout) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(VideoPlaceholder)
            .border(2.dp, PrimaryBlue.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
    ) {
        if (isVideoEnabled) {
            AndroidView(
                factory = { context ->
                    FrameLayout(context).apply {
                        onSetupVideo(this)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Video disabled placeholder
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.VideocamOff,
                    contentDescription = "Video Off",
                    tint = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isLocal) "You" else "User $uid",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp
                )
            }
        }

        // User label
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isLocal) "You (ID: $uid)" else "User $uid",
                    color = Color.White,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun RemoteVideoView(
    user: UserState,
    onSetupVideo: (Int, FrameLayout) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(VideoPlaceholder)
            .border(2.dp, ConnectedGreen.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
    ) {
        AndroidView(
            factory = { context ->
                FrameLayout(context).apply {
                    onSetupVideo(user.uid, this)
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // User label
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = ConnectedGreen,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "User ${user.uid}",
                    color = Color.White,
                    fontSize = 12.sp
                )
            }
        }
    }
}
