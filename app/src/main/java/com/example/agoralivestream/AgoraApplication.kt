package com.example.agoralivestream

import android.app.Application
import android.util.Log

class AgoraApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        Log.d("AgoraApplication", "✅ Application created")
        Log.d("AgoraApplication", "   Context: ${applicationContext.javaClass.simpleName}")
    }
}
