package com.example.mahjongtracker.ui.tracksession

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mahjongtracker.R
import com.example.mahjongtracker.ui.AppViewModelProvider
import com.example.mahjongtracker.ui.theme.MahjongTrackerTheme

@Composable
fun TrackSessionScreen(
    onRecordClick: () -> Unit,
    onPlayerClick: (seat: Int) -> Unit,
    onHistoryClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TrackSessionViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TrackSessionLayout(
        players = uiState.players,
        onRecordClick = onRecordClick,
        onPlayerClick = onPlayerClick,
        onHistoryClick = onHistoryClick,
        onResetConfirm = viewModel::resetScores,
        modifier = modifier
    )
}

@Composable
fun TrackSessionLayout(
    players: List<PlayerScore>,
    onRecordClick: () -> Unit,
    onPlayerClick: (seat: Int) -> Unit,
    onHistoryClick: () -> Unit,
    onResetConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    if (showResetDialog) {
        ResetScoresDialog(
            onConfirm = {
                showResetDialog = false
                onResetConfirm()
            },
            onDismiss = { showResetDialog = false }
        )
    }

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(8.dp)
        ) {
            TextButton(onClick = onHistoryClick) {
                Text("History")
            }
            Spacer(modifier = Modifier.weight(1f))
            ResetButton(onClick = { showResetDialog = true })
        }
        if (players.size == 4) {
            PlayerCards(
                players = players,
                onPlayerClick = onPlayerClick
            )
        }
        Spacer(Modifier.size(100.dp))
        RecordButton(onClick = onRecordClick)
    }
}

@Composable
fun PlayerCards(
    players: List<PlayerScore>,
    onPlayerClick: (seat: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            PlayerCard(
                name = players[0].name,
                score = players[0].score,
                onPlayerClick = { onPlayerClick(players[0].seat) }
            )
        }
        Row(
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            PlayerCard(
                name = players[1].name,
                score = players[1].score,
                onPlayerClick = { onPlayerClick(players[1].seat) }
            )
            Spacer(modifier = Modifier.weight(1f))
            PlayerCard(
                name = players[2].name,
                score = players[2].score,
                onPlayerClick = { onPlayerClick(players[2].seat) }
            )
        }
        Row(
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            PlayerCard(
                name = players[3].name,
                score = players[3].score,
                onPlayerClick = { onPlayerClick(players[3].seat) }
            )
        }
    }
}

@Composable
fun PlayerCard(
    name: String,
    score: Int,
    onPlayerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onPlayerClick,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = name
            )
            Icon(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null
            )
            Text(
                text = score.toString()
            )
        }
    }
}

@Composable
fun RecordButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        content = { Text("Record Win", fontSize = 20.sp) },
    )
}

@Composable
fun ResetButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TextButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Text("Reset Scores")
    }
}

@Composable
fun ResetScoresDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reset all scores to 0?") },
        text = { Text("Every recorded hand in this session will be deleted. Player names are kept.") },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Reset") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun TrackSessionScreenPreview() {
    MahjongTrackerTheme {
        TrackSessionLayout(
            players = List(4) { PlayerScore(seat = it, name = "Player ${it + 1}", score = 0) },
            onRecordClick = {},
            onPlayerClick = {},
            onHistoryClick = {},
            onResetConfirm = {},
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        )
    }
}