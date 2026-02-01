package com.example.agoralivestream.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.agoralivestream.ui.components.*
import com.example.agoralivestream.ui.theme.DarkBackground
import com.example.agoralivestream.viewmodel.LiveStreamViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveStreamScreen(
    viewModel: LiveStreamViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Show error snackbar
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Agora Live Stream") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(DarkBackground)
        ) {
            // Connection Status
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                ConnectionStatus(
                    connectionState = uiState.connectionState,
                    userCount = uiState.userCount
                )
            }

            // Video Grid
            VideoGrid(
                localUserUid = uiState.localUserUid,
                remoteUsers = uiState.remoteUsers,
                isLocalVideoEnabled = uiState.isLocalVideoEnabled,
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

            // Control Buttons
            ControlButtons(
                isJoined = uiState.isJoined,
                isVideoEnabled = uiState.isLocalVideoEnabled,
                isAudioEnabled = uiState.isLocalAudioEnabled,
                onJoinLeave = {
                    if (uiState.isJoined) {
                        viewModel.leaveChannel()
                    } else {
                        viewModel.joinChannel()
                    }
                },
                onToggleVideo = { viewModel.toggleLocalVideo() },
                onToggleAudio = { viewModel.toggleLocalAudio() },
                onSwitchCamera = { viewModel.switchCamera() }
            )
        }
    }
}
