package com.example.agoralivestream

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.SurfaceView
import android.widget.FrameLayout
import io.agora.rtc2.ChannelMediaOptions
import io.agora.rtc2.Constants as AgoraConstants
import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.RtcEngine
import io.agora.rtc2.RtcEngineConfig
import io.agora.rtc2.video.VideoCanvas
import com.example.agoralivestream.model.ConnectionState
import com.example.agoralivestream.utils.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AgoraManager(context: Context) {

    /** Use application context so engine survives activity re-creation and matches Agora requirements. */
    private val appContext: Context = context.applicationContext

    private var rtcEngine: RtcEngine? = null
    private var localSurfaceView: SurfaceView? = null
    private val remoteSurfaceViews = mutableMapOf<Int, SurfaceView>()
    private var isJoining = false
    private var isInitialized = false

    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _remoteUserIds = MutableStateFlow<List<Int>>(emptyList())
    val remoteUserIds: StateFlow<List<Int>> = _remoteUserIds.asStateFlow()

    private val _localUserUid = MutableStateFlow(0)
    val localUserUid: StateFlow<Int> = _localUserUid.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _userCount = MutableStateFlow(0)
    val userCount: StateFlow<Int> = _userCount.asStateFlow()

    companion object {
        private const val TAG = "AgoraManager"
    }

    private val rtcEventHandler = object : IRtcEngineEventHandler() {
        override fun onJoinChannelSuccess(channel: String?, uid: Int, elapsed: Int) {
            Log.d(TAG, "✅ Join channel SUCCESS: channel=$channel, uid=$uid, elapsed=$elapsed")
            isJoining = false
            _localUserUid.value = uid
            _connectionState.value = ConnectionState.CONNECTED
            _errorMessage.value = null
            updateUserCount()
        }

        override fun onUserJoined(uid: Int, elapsed: Int) {
            Log.d(TAG, "👤 Remote user joined: uid=$uid")
            val currentUsers = _remoteUserIds.value.toMutableList()

            if (currentUsers.size + 1 >= Constants.MAX_USERS) {
                Log.w(TAG, "⚠️ Maximum user limit reached. Cannot add user: $uid")
                _errorMessage.value = "Maximum 4 users allowed in channel"
                return
            }

            if (!currentUsers.contains(uid)) {
                currentUsers.add(uid)
                _remoteUserIds.value = currentUsers
                updateUserCount()
            }
        }

        override fun onUserOffline(uid: Int, reason: Int) {
            Log.d(TAG, "👋 Remote user offline: uid=$uid, reason=$reason")
            val currentUsers = _remoteUserIds.value.toMutableList()
            currentUsers.remove(uid)
            _remoteUserIds.value = currentUsers
            remoteSurfaceViews.remove(uid)
            updateUserCount()
            _errorMessage.value = null
        }

        override fun onConnectionStateChanged(state: Int, reason: Int) {
            Log.d(TAG, "🔄 Connection state changed: state=$state, reason=$reason")

            when (reason) {
                AgoraConstants.CONNECTION_CHANGED_INVALID_APP_ID -> {
                    _errorMessage.value = "❌ Invalid App ID. Please check your Agora App ID."
                    Log.e(TAG, "INVALID APP ID!")
                }
                AgoraConstants.CONNECTION_CHANGED_INVALID_CHANNEL_NAME -> {
                    _errorMessage.value = "❌ Invalid channel name"
                    Log.e(TAG, "INVALID CHANNEL NAME!")
                }
                AgoraConstants.CONNECTION_CHANGED_INVALID_TOKEN -> {
                    _errorMessage.value = "❌ Invalid or expired token"
                    Log.e(TAG, "INVALID TOKEN!")
                }
                AgoraConstants.CONNECTION_CHANGED_REJECTED_BY_SERVER -> {
                    _errorMessage.value = "❌ Rejected by server"
                    Log.e(TAG, "REJECTED BY SERVER!")
                }
            }

            _connectionState.value = when (state) {
                AgoraConstants.CONNECTION_STATE_DISCONNECTED -> {
                    isJoining = false
                    ConnectionState.DISCONNECTED
                }
                AgoraConstants.CONNECTION_STATE_CONNECTING -> ConnectionState.CONNECTING
                AgoraConstants.CONNECTION_STATE_CONNECTED -> ConnectionState.CONNECTED
                AgoraConstants.CONNECTION_STATE_RECONNECTING -> ConnectionState.RECONNECTING
                AgoraConstants.CONNECTION_STATE_FAILED -> {
                    isJoining = false
                    if (_errorMessage.value == null) {
                        _errorMessage.value = "Connection failed. Please check your network."
                    }
                    ConnectionState.FAILED
                }
                else -> ConnectionState.DISCONNECTED
            }
        }

        override fun onConnectionLost() {
            Log.w(TAG, "⚠️ Connection lost")
            _connectionState.value = ConnectionState.RECONNECTING
            _errorMessage.value = "Connection lost. Reconnecting..."
        }

        override fun onError(err: Int) {
            Log.e(TAG, "❌ Agora error code: $err")
            isJoining = false

            val errorMsg = when (err) {
                AgoraConstants.ERR_INVALID_APP_ID -> "Invalid App ID"
                AgoraConstants.ERR_INVALID_CHANNEL_NAME -> "Invalid channel name"
                AgoraConstants.ERR_REFUSED -> "Request refused"
                AgoraConstants.ERR_NOT_INITIALIZED -> "SDK not initialized"
                else -> "Error occurred: $err"
            }
            _errorMessage.value = errorMsg
        }

        override fun onNetworkQuality(uid: Int, txQuality: Int, rxQuality: Int) {
            if (txQuality >= 4 || rxQuality >= 4) {
                Log.w(TAG, "⚠️ Poor network quality: tx=$txQuality, rx=$rxQuality")
            }
        }
    }

    private fun updateUserCount() {
        _userCount.value = 1 + _remoteUserIds.value.size
    }

    fun initializeEngine(): Boolean {
        if (isInitialized && rtcEngine != null) {
            Log.d(TAG, "✅ RTC Engine already initialized")
            return true
        }

        return try {
            // Validate App ID
            if (Constants.AGORA_APP_ID.isEmpty() ||
                Constants.AGORA_APP_ID == "YOUR_AGORA_APP_ID_HERE") {
                Log.e(TAG, "❌ App ID is not configured!")
                _errorMessage.value = "Please configure your Agora App ID"
                return false
            }

            Log.d(TAG, "🚀 Initializing RTC Engine...")
            Log.d(TAG, "   App ID: ${Constants.AGORA_APP_ID}")
            Log.d(TAG, "   Context: ${appContext.javaClass.simpleName}")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                Log.d(TAG, "   ABIs: ${Build.SUPPORTED_ABIS.joinToString()}")
            }

            val config = RtcEngineConfig().apply {
                mContext = appContext
                mAppId = Constants.AGORA_APP_ID
                mEventHandler = rtcEventHandler
            }

            Log.d(TAG, "📦 Creating RTC Engine...")
            val holder = arrayOfNulls<RtcEngine>(1)
            val onMainThread = Looper.myLooper() == Looper.getMainLooper()
            if (onMainThread) {
                holder[0] = RtcEngine.create(config)
            } else {
                val lock = Object()
                Handler(Looper.getMainLooper()).post {
                    try {
                        holder[0] = RtcEngine.create(config)
                    } finally {
                        synchronized(lock) { lock.notifyAll() }
                    }
                }
                synchronized(lock) { lock.wait(10_000) }
            }
            rtcEngine = holder[0]

            if (rtcEngine == null) {
                Log.e(TAG, "❌ RtcEngine.create() returned null (often due to native lib load failure)")
                Log.e(TAG, "   Ensure device/emulator ABI is supported: armeabi-v7a, arm64-v8a, x86, x86_64")
                _errorMessage.value = "Failed to initialize Agora SDK. Check device ABI and try a real device."
                return false
            }

            Log.d(TAG, "✅ RTC Engine created: ${rtcEngine?.javaClass?.simpleName}")

            // Configure the engine
            Log.d(TAG, "⚙️ Configuring RTC Engine...")

            rtcEngine?.enableVideo()
            Log.d(TAG, "   ✓ Video enabled")

            rtcEngine?.setChannelProfile(AgoraConstants.CHANNEL_PROFILE_LIVE_BROADCASTING)
            Log.d(TAG, "   ✓ Channel profile set to LIVE_BROADCASTING")

            rtcEngine?.setClientRole(AgoraConstants.CLIENT_ROLE_BROADCASTER)
            Log.d(TAG, "   ✓ Client role set to BROADCASTER")

            rtcEngine?.enableAudio()
            Log.d(TAG, "   ✓ Audio enabled")

            isInitialized = true
            Log.d(TAG, "✅ RTC Engine initialized successfully")
            true

        } catch (e: Throwable) {
            // ⭐ FIXED: Catch Throwable to handle UnsatisfiedLinkError (native lib failure)
            Log.e(TAG, "❌ Failed to initialize RTC Engine", e)
            Log.e(TAG, "   Exception type: ${e.javaClass.simpleName}")
            Log.e(TAG, "   Message: ${e.message}")
            e.printStackTrace()
            _errorMessage.value = "Failed to initialize: ${e.message}"
            isInitialized = false
            false
        }
    }

    fun joinChannel(): Boolean {
        // Prevent multiple join attempts
        if (isJoining) {
            Log.w(TAG, "⚠️ Already joining channel, ignoring duplicate request")
            return false
        }

        if (_connectionState.value == ConnectionState.CONNECTED) {
            Log.w(TAG, "⚠️ Already connected to channel")
            return false
        }

        // Ensure engine is initialized
        if (!isInitialized || rtcEngine == null) {
            Log.e(TAG, "❌ RTC Engine not initialized, initializing now...")
            if (!initializeEngine()) {
                Log.e(TAG, "❌ Failed to initialize engine")
                return false
            }
        }

        return try {
            // Check user limit
            if (_remoteUserIds.value.size >= Constants.MAX_USERS - 1) {
                _errorMessage.value = "Channel is full. Maximum 4 users allowed."
                return false
            }

            isJoining = true
            _connectionState.value = ConnectionState.CONNECTING

            val options = ChannelMediaOptions().apply {
                channelProfile = AgoraConstants.CHANNEL_PROFILE_LIVE_BROADCASTING
                clientRoleType = AgoraConstants.CLIENT_ROLE_BROADCASTER
                autoSubscribeAudio = true
                autoSubscribeVideo = true
                publishCameraTrack = true
                publishMicrophoneTrack = true
            }

            Log.d(TAG, "🔗 Attempting to join channel...")
            Log.d(TAG, "   Channel: ${Constants.CHANNEL_NAME}")
            Log.d(TAG, "   App ID: ${Constants.AGORA_APP_ID}")
            Log.d(TAG, "   Token: ${Constants.TOKEN ?: "null (testing mode)"}")
            Log.d(TAG, "   User ID: ${Constants.USER_ID}")

            val result = rtcEngine?.joinChannel(
                Constants.TOKEN,
                Constants.CHANNEL_NAME,
                Constants.USER_ID,
                options
            )

            Log.d(TAG, "📊 Join channel API result: $result")

            when {
                result == null -> {
                    Log.e(TAG, "❌ joinChannel returned NULL - RTC Engine issue")
                    isJoining = false
                    _connectionState.value = ConnectionState.FAILED
                    _errorMessage.value = "SDK Error: joinChannel returned null"
                    return false
                }
                result != 0 -> {
                    Log.e(TAG, "❌ joinChannel failed with error code: $result")
                    isJoining = false
                    _connectionState.value = ConnectionState.FAILED
                    _errorMessage.value = "Failed to join channel. Error code: $result"
                    return false
                }
                else -> {
                    Log.d(TAG, "✅ joinChannel API call successful, waiting for callback...")
                    return true
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Exception while joining channel", e)
            isJoining = false
            _errorMessage.value = "Failed to join: ${e.message}"
            _connectionState.value = ConnectionState.FAILED
            false
        }
    }

    fun leaveChannel() {
        try {
            isJoining = false
            rtcEngine?.leaveChannel()
            _connectionState.value = ConnectionState.DISCONNECTED
            _remoteUserIds.value = emptyList()
            _localUserUid.value = 0
            _userCount.value = 0
            _errorMessage.value = null
            localSurfaceView = null
            remoteSurfaceViews.clear()
            Log.d(TAG, "✅ Left channel successfully")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to leave channel", e)
        }
    }

    fun setupLocalVideo(container: FrameLayout): SurfaceView? {
        return try {
            if (rtcEngine == null) {
                Log.e(TAG, "❌ Cannot setup local video - RTC Engine is null")
                return null
            }

            val surfaceView = RtcEngine.CreateRendererView(appContext)
            surfaceView.setZOrderMediaOverlay(true)
            container.addView(surfaceView)

            rtcEngine?.setupLocalVideo(VideoCanvas(
                surfaceView,
                VideoCanvas.RENDER_MODE_HIDDEN,
                0
            ))

            rtcEngine?.startPreview()
            localSurfaceView = surfaceView
            Log.d(TAG, "✅ Local video setup complete")
            surfaceView
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to setup local video", e)
            null
        }
    }

    fun setupRemoteVideo(uid: Int, container: FrameLayout): SurfaceView? {
        return try {
            if (rtcEngine == null) {
                Log.e(TAG, "❌ Cannot setup remote video - RTC Engine is null")
                return null
            }

            val surfaceView = RtcEngine.CreateRendererView(appContext)
            container.addView(surfaceView)

            rtcEngine?.setupRemoteVideo(VideoCanvas(
                surfaceView,
                VideoCanvas.RENDER_MODE_HIDDEN,
                uid
            ))

            remoteSurfaceViews[uid] = surfaceView
            Log.d(TAG, "✅ Remote video setup for uid: $uid")
            surfaceView
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to setup remote video for uid: $uid", e)
            null
        }
    }

    fun toggleLocalVideo(enable: Boolean) {
        rtcEngine?.enableLocalVideo(enable)
        if (enable) {
            rtcEngine?.startPreview()
        } else {
            rtcEngine?.stopPreview()
        }
        Log.d(TAG, "📹 Local video ${if (enable) "enabled" else "disabled"}")
    }

    fun toggleLocalAudio(enable: Boolean) {
        rtcEngine?.enableLocalAudio(enable)
        Log.d(TAG, "🎤 Local audio ${if (enable) "enabled" else "disabled"}")
    }

    fun switchCamera() {
        rtcEngine?.switchCamera()
        Log.d(TAG, "🔄 Camera switched")
    }

    fun destroy() {
        try {
            isJoining = false
            isInitialized = false
            rtcEngine?.stopPreview()
            rtcEngine?.leaveChannel()
            RtcEngine.destroy()
            rtcEngine = null
            localSurfaceView = null
            remoteSurfaceViews.clear()
            Log.d(TAG, "🗑️ RTC Engine destroyed")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to destroy RTC Engine", e)
        }
    }
}