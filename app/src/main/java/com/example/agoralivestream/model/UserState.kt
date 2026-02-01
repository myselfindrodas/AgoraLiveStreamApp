package com.example.agoralivestream.model

data class UserState(
    val uid: Int,
    val isVideoEnabled: Boolean = true,
    val isAudioEnabled: Boolean = true
)

data class LiveStreamState(
    val isJoined: Boolean = false,
    val connectionState: ConnectionState = ConnectionState.DISCONNECTED,
    val localUserUid: Int = 0,
    val localDisplayName: String? = null,
    val remoteUsers: List<UserState> = emptyList(),
    val isLocalVideoEnabled: Boolean = true,
    val isLocalAudioEnabled: Boolean = true,
    val errorMessage: String? = null,
    val userCount: Int = 0,
    val joinTimeMillis: Long? = null
)
