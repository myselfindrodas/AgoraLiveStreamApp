package com.example.agoralivestream.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.agoralivestream.model.ConnectionState
import com.example.agoralivestream.ui.components.*
import com.example.agoralivestream.ui.theme.DarkBackground
import com.example.agoralivestream.utils.Constants
import com.example.agoralivestream.viewmodel.LiveStreamViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveStreamScreen(
    viewModel: LiveStreamViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (!uiState.isJoined) {
                var showUsernameDialog by remember { mutableStateOf(false) }
                JoinChannelScreen(
                    channelName = "Public Chat Group",
                    userCount = uiState.userCount.coerceAtLeast(0),
                    maxUsers = Constants.MAX_USERS,
                    isConnecting = uiState.connectionState == ConnectionState.CONNECTING,
                    onJoinChannel = { showUsernameDialog = true }
                )
                if (showUsernameDialog) {
                    JoinChannelDialog(
                        roomName = "Agora_public_room",
                        onDismiss = { showUsernameDialog = false },
                        onEnter = { name ->
                            viewModel.setLocalDisplayName(name)
                            viewModel.joinChannel()
                            showUsernameDialog = false
                        }
                    )
                }
            } else {
                var roomElapsedSeconds by remember { mutableIntStateOf(0) }
                var showExitDialog by remember { mutableStateOf(false) }
                val joinTime = uiState.joinTimeMillis
                LaunchedEffect(joinTime) {
                    if (joinTime != null) {
                        roomElapsedSeconds = ((System.currentTimeMillis() - joinTime) / 1000).toInt()
                        while (true) {
                            delay(1000L)
                            roomElapsedSeconds = ((System.currentTimeMillis() - joinTime) / 1000).toInt()
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DarkBackground)
                ) {
                    LiveRoomHeader(
                        channelName = Constants.CHANNEL_NAME,
                        roomElapsedSeconds = roomElapsedSeconds,
                        userCount = uiState.userCount,
                        maxUsers = Constants.MAX_USERS
                    )

                    VideoGrid(
                        localUserUid = uiState.localUserUid,
                        localDisplayName = uiState.localDisplayName,
                        remoteUsers = uiState.remoteUsers,
                        isLocalVideoEnabled = uiState.isLocalVideoEnabled,
                        isLocalAudioEnabled = uiState.isLocalAudioEnabled,
                        onSetupLocalVideo = { container ->
                            viewModel.setupLocalVideo(container)
                        },
                        onSetupRemoteVideo = { uid, container ->
                            viewModel.setupRemoteVideo(uid, container)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )

                    LiveRoomControlBar(
                        isAudioEnabled = uiState.isLocalAudioEnabled,
                        isVideoEnabled = uiState.isLocalVideoEnabled,
                        onToggleAudio = { viewModel.toggleLocalAudio() },
                        onToggleVideo = { viewModel.toggleLocalVideo() },
                        onSwitchCamera = { viewModel.switchCamera() },
                        onLeaveRoom = { showExitDialog = true }
                    )
                }

                if (showExitDialog) {
                    ExitRoomDialog(
                        roomName = "Agora_public_room",
                        onDismiss = { showExitDialog = false },
                        onCancel = { showExitDialog = false },
                        onConfirm = {
                            viewModel.leaveChannel()
                            showExitDialog = false
                        }
                    )
                }
            }
        }
    }
}
