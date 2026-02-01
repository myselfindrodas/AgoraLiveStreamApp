package com.example.agoralivestream.ui.components

import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.agoralivestream.model.UserState
import com.example.agoralivestream.ui.theme.*

@Composable
fun VideoGrid(
    localUserUid: Int,
    localDisplayName: String?,
    remoteUsers: List<UserState>,
    isLocalVideoEnabled: Boolean,
    isLocalAudioEnabled: Boolean,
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
                VideoView(
                    uid = localUserUid,
                    displayName = localDisplayName,
                    isLocal = true,
                    isVideoEnabled = isLocalVideoEnabled,
                    isAudioEnabled = isLocalAudioEnabled,
                    onSetupVideo = onSetupLocalVideo,
                    modifier = Modifier.fillMaxSize()
                )
            }
            totalUsers == 2 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    VideoView(
                        uid = localUserUid,
                        displayName = localDisplayName,
                        isLocal = true,
                        isVideoEnabled = isLocalVideoEnabled,
                        isAudioEnabled = isLocalAudioEnabled,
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
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)) {
                        VideoView(
                            uid = localUserUid,
                            displayName = localDisplayName,
                            isLocal = true,
                            isVideoEnabled = isLocalVideoEnabled,
                            isAudioEnabled = isLocalAudioEnabled,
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
    displayName: String?,
    isLocal: Boolean,
    isVideoEnabled: Boolean,
    isAudioEnabled: Boolean,
    onSetupVideo: (FrameLayout) -> Unit,
    modifier: Modifier = Modifier
) {
    val userName = when {
        isLocal && !displayName.isNullOrBlank() -> displayName
        isLocal -> "You"
        else -> "User $uid"
    }
    Box(
        modifier = modifier
            .padding(4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isVideoEnabled) VideoPlaceholder else LiveRoomVideoOffBg)
            .border(2.dp, JoinAccentBlue.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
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
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Video Off",
                    tint = JoinAccentBlue.copy(alpha = 0.8f),
                    modifier = Modifier.size(56.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = userName,
                color = Color.White,
                fontSize = 12.sp
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
        ) {
            Icon(
                imageVector = if (isAudioEnabled) Icons.Default.Mic else Icons.Default.MicOff,
                contentDescription = if (isAudioEnabled) "Speaking" else "Muted",
                tint = if (isAudioEnabled) LiveRoomSpeakingIcon else Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun RemoteVideoView(
    user: UserState,
    onSetupVideo: (Int, FrameLayout) -> Unit,
    modifier: Modifier = Modifier
) {
    val userName = "User ${user.uid}"
    Box(
        modifier = modifier
            .padding(4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (user.isVideoEnabled) VideoPlaceholder else LiveRoomVideoOffBg)
            .border(2.dp, JoinAccentBlue.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
    ) {
        if (user.isVideoEnabled) {
            AndroidView(
                factory = { context ->
                    FrameLayout(context).apply {
                        onSetupVideo(user.uid, this)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Video Off",
                    tint = JoinAccentBlue.copy(alpha = 0.8f),
                    modifier = Modifier.size(56.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = userName,
                color = Color.White,
                fontSize = 12.sp
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
        ) {
            Icon(
                imageVector = if (user.isAudioEnabled) Icons.Default.Mic else Icons.Default.MicOff,
                contentDescription = if (user.isAudioEnabled) "Speaking" else "Muted",
                tint = if (user.isAudioEnabled) LiveRoomSpeakingIcon else Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
