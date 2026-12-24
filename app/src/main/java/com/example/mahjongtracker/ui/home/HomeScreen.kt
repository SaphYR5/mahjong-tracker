package com.example.mahjongtracker.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mahjongtracker.ui.theme.MahjongTrackerTheme

@Composable
fun HomeScreen(
    onSettingsClick: () -> Unit,
    onSessionsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Text(
            text = "Mahjong\nTracker",
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Button(
            onClick = onSettingsClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Settings")
        }
        Button(
            onClick = onSessionsClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sessions")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    MahjongTrackerTheme {
        HomeScreen(
            onSettingsClick = {},
            onSessionsClick = {},
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        )
    }
}
