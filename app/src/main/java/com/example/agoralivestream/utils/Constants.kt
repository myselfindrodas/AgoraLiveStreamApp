package com.example.agoralivestream.utils

object Constants {
    // Replace with your Agora App ID from https://console.agora.io/
//    const val AGORA_APP_ID = "502082815c42455faab4464c0350cb55"
    const val AGORA_APP_ID = "aab8b8f5a8cd4469a63042fcfafe7063"

    // Hardcoded channel name as per requirements
    const val CHANNEL_NAME = "test_channel_4users"

    // Maximum users allowed in the channel
    const val MAX_USERS = 4

    // Token (null for testing, use token server in production)
    val TOKEN: String? = null

    // User ID (0 means Agora will assign automatically)
    const val USER_ID = 0
}
