package com.example.chat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun MessageBubble(role: String, text: String) {
    val bg: Color = when (role) {
        "assistant" -> Color(0xFFE3F2FD)
        "user" -> Color(0xFFC8E6C9)
        "system" -> Color(0xFFFFECB3)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    Column(
        Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(role.uppercase(), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
