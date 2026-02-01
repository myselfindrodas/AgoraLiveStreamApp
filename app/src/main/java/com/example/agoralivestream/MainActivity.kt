package com.example.agoralivestream

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.agoralivestream.ui.LiveStreamScreen
import com.example.agoralivestream.ui.theme.AgoraLiveStreamAppTheme
import com.example.agoralivestream.utils.RequestPermissions
import com.example.agoralivestream.viewmodel.LiveStreamViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LiveStreamViewModel by lazy {
        ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    @Suppress("UNCHECKED_CAST")
                    return LiveStreamViewModel(application) as T
                }
            }
        )[LiveStreamViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AgoraLiveStreamAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var permissionsGranted by remember { mutableStateOf(false) }

                    RequestPermissions(
                        onPermissionsGranted = {
                            permissionsGranted = true
                        },
                        onPermissionsDenied = {
                            Toast.makeText(
                                this@MainActivity,
                                "Camera and Microphone permissions are required",
                                Toast.LENGTH_LONG
                            ).show()
                            finish()
                        }
                    )

                    if (permissionsGranted) {
                        LiveStreamScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
