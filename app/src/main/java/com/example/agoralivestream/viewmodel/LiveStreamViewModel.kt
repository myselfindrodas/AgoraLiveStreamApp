package com.example.agoralivestream.viewmodel

import android.app.Application
import android.widget.FrameLayout
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.agoralivestream.AgoraManager
import com.example.agoralivestream.model.ConnectionState
import com.example.agoralivestream.model.LiveStreamState
import com.example.agoralivestream.model.UserState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class LiveStreamViewModel(application: Application) : AndroidViewModel(application) {

    // ⭐ Pass application context to AgoraManager
    private val agoraManager = AgoraManager(application.applicationContext)

    private val _uiState = MutableStateFlow(LiveStreamState())
    val uiState: StateFlow<LiveStreamState> = _uiState.asStateFlow()

    init {
        // Initialize Agora Engine
        agoraManager.initializeEngine()

        // Observe Agora state changes
        viewModelScope.launch {
            combine(
                agoraManager.connectionState,
                agoraManager.remoteUserIds,
                agoraManager.localUserUid,
                agoraManager.errorMessage,
                agoraManager.userCount
            ) { connectionState, remoteUsers, localUid, error, userCount ->
                _uiState.value.copy(
                    connectionState = connectionState,
                    isJoined = connectionState == ConnectionState.CONNECTED,
                    localUserUid = localUid,
                    remoteUsers = remoteUsers.map { UserState(it) },
                    errorMessage = error,
                    userCount = userCount
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    fun joinChannel() {
        agoraManager.joinChannel()
    }

    fun leaveChannel() {
        agoraManager.leaveChannel()
        _uiState.value = _uiState.value.copy(
            isLocalVideoEnabled = true,
            isLocalAudioEnabled = true
        )
    }

    fun setupLocalVideo(container: FrameLayout) {
        agoraManager.setupLocalVideo(container)
    }

    fun setupRemoteVideo(uid: Int, container: FrameLayout) {
        agoraManager.setupRemoteVideo(uid, container)
    }

    fun toggleLocalVideo() {
        val newState = !_uiState.value.isLocalVideoEnabled
        agoraManager.toggleLocalVideo(newState)
        _uiState.value = _uiState.value.copy(isLocalVideoEnabled = newState)
    }

    fun toggleLocalAudio() {
        val newState = !_uiState.value.isLocalAudioEnabled
        agoraManager.toggleLocalAudio(newState)
        _uiState.value = _uiState.value.copy(isLocalAudioEnabled = newState)
    }

    fun switchCamera() {
        agoraManager.switchCamera()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    override fun onCleared() {
        super.onCleared()
        agoraManager.destroy()
    }
}
