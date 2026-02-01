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

    private val agoraManager = AgoraManager(application.applicationContext)

    private val _uiState = MutableStateFlow(LiveStreamState())
    val uiState: StateFlow<LiveStreamState> = _uiState.asStateFlow()

    init {
        agoraManager.initializeEngine()
        viewModelScope.launch {
            combine(
                agoraManager.connectionState,
                agoraManager.remoteUserIds,
                agoraManager.localUserUid,
                agoraManager.errorMessage,
                agoraManager.userCount,
                agoraManager.remoteUserAudioMuted,
                agoraManager.remoteUserVideoOn
            ) { values ->
                val connectionState = values[0] as ConnectionState
                @Suppress("UNCHECKED_CAST")
                val remoteUserIds = values[1] as List<Int>
                val localUid = values[2] as Int
                val error = values[3] as String?
                val userCount = values[4] as Int
                @Suppress("UNCHECKED_CAST")
                val remoteMuted = values[5] as Map<Int, Boolean>
                @Suppress("UNCHECKED_CAST")
                val remoteVideoOn = values[6] as Map<Int, Boolean>
                val remoteUsers = remoteUserIds.map { uid ->
                    UserState(
                        uid = uid,
                        isVideoEnabled = remoteVideoOn.getOrDefault(uid, true),
                        isAudioEnabled = !remoteMuted.getOrDefault(uid, false)
                    )
                }
                _uiState.value.copy(
                    connectionState = connectionState,
                    isJoined = connectionState == ConnectionState.CONNECTED,
                    localUserUid = localUid,
                    remoteUsers = remoteUsers,
                    errorMessage = error,
                    userCount = userCount,
                    localDisplayName = _uiState.value.localDisplayName,
                    joinTimeMillis = _uiState.value.joinTimeMillis
                )
            }.collect { newState ->
                val prev = _uiState.value
                val joinTime = when {
                    newState.isJoined && !prev.isJoined -> System.currentTimeMillis()
                    !newState.isJoined -> null
                    else -> prev.joinTimeMillis
                }
                _uiState.value = newState.copy(joinTimeMillis = joinTime)
            }
        }
    }

    fun setLocalDisplayName(name: String?) {
        _uiState.value = _uiState.value.copy(localDisplayName = name?.takeIf { it.isNotBlank() })
    }

    fun joinChannel() {
        agoraManager.joinChannel()
    }

    fun leaveChannel() {
        agoraManager.leaveChannel()
        _uiState.value = _uiState.value.copy(
            isLocalVideoEnabled = true,
            isLocalAudioEnabled = true,
            joinTimeMillis = null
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
