package com.example.mahjongtracker.ui.tracksession

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mahjongtracker.data.session.Wind
import com.example.mahjongtracker.ui.theme.MahjongTrackerTheme

@Composable
fun PrevailingWind(
    wind: Wind,
    onWindSelect: (Wind) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clickable { expanded = true }
                .padding(8.dp)
        ) {
            Text(
                text = wind.symbol,
                style = MaterialTheme.typography.displayMedium
            )
            Text(
                text = wind.label,
                style = MaterialTheme.typography.labelSmall
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            Wind.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text("${option.symbol} ${option.label}") },
                    onClick = {
                        onWindSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PrevailingWindPreview() {
    MahjongTrackerTheme {
        PrevailingWind(
            wind = Wind.EAST,
            onWindSelect = {}
        )
    }
}
