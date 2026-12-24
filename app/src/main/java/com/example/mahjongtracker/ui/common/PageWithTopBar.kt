package com.example.mahjongtracker.ui.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

// Puts a back button, and a home button if needed, above a page
@Composable
fun PageWithTopBar(
    onBackClick: () -> Unit,
    onHomeClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = onBackClick) {
                Text("Back")
            }
            Spacer(modifier = Modifier.weight(1f))
            if (onHomeClick != null) {
                TextButton(onClick = onHomeClick) {
                    Text("Home")
                }
            }
        }
        content()
    }
}
