package com.example.agoralivestream.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.agoralivestream.ui.theme.*

@Composable
fun LiveRoomHeader(
    channelName: String,
    roomElapsedSeconds: Int,
    userCount: Int,
    maxUsers: Int,
    modifier: Modifier = Modifier
) {
    val elapsedFormatted = remember(roomElapsedSeconds) {
        val h = roomElapsedSeconds / 3600
        val m = (roomElapsedSeconds % 3600) / 60
        val s = roomElapsedSeconds % 60
        "%02d:%02d:%02d".format(h, m, s)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(DarkBackground)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Channel ID ",
                color = Color.White,
                fontSize = 14.sp
            )
            Text(
                text = channelName,
                color = JoinTitleYellow,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
        ) {
            Row(
                modifier = Modifier
                    .border(1.dp, JoinAccentBlue.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    .background(JoinPillBackground, RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = JoinAccentBlue,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = elapsedFormatted,
                    color = Color.White,
                    fontSize = 13.sp
                )
            }

            Row(
                modifier = Modifier
                    .border(1.dp, JoinAccentBlue.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    .background(JoinPillBackground, RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = JoinAccentBlue,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "$userCount/$maxUsers users",
                    color = Color.White,
                    fontSize = 13.sp
                )
            }
        }
    }
}
