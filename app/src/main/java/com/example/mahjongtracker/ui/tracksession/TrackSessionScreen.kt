package com.example.mahjongtracker.ui.tracksession

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.mahjongtracker.data.session.Wind
import com.example.mahjongtracker.ui.AppViewModelProvider
import com.example.mahjongtracker.ui.common.SessionNameDialog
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
        sessionName = uiState.sessionName,
        prevailingWind = uiState.prevailingWind,
        dealerSeat = uiState.dealerSeat,
        players = uiState.players,
        onRecordClick = onRecordClick,
        onPlayerClick = onPlayerClick,
        onHistoryClick = onHistoryClick,
        onRenameConfirm = viewModel::renameSession,
        onWindSelect = viewModel::updatePrevailingWind,
        onDealerSelect = viewModel::updateDealer,
        onResetConfirm = viewModel::resetSession,
        modifier = modifier
    )
}

@Composable
fun TrackSessionLayout(
    sessionName: String,
    prevailingWind: Wind,
    dealerSeat: Int,
    players: List<PlayerScore>,
    onRecordClick: () -> Unit,
    onPlayerClick: (seat: Int) -> Unit,
    onHistoryClick: () -> Unit,
    onRenameConfirm: (name: String) -> Unit,
    onWindSelect: (Wind) -> Unit,
    onDealerSelect: (seat: Int) -> Unit,
    onResetConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showRenameDialog by rememberSaveable { mutableStateOf(false) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    if (showRenameDialog) {
        SessionNameDialog(
            title = "Rename session",
            confirmText = "Rename",
            onConfirm = { name ->
                showRenameDialog = false
                onRenameConfirm(name)
            },
            onDismiss = { showRenameDialog = false },
            initialName = sessionName
        )
    }

    if (showResetDialog) {
        ResetSessionDialog(
            onConfirm = {
                showResetDialog = false
                onResetConfirm()
            },
            onDismiss = { showResetDialog = false }
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TextButton(onClick = { showRenameDialog = true }) {
            Text(
                text = sessionName,
                style = MaterialTheme.typography.headlineMedium
            )
        }
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f)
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
                    prevailingWind = prevailingWind,
                    dealerSeat = dealerSeat,
                    onPlayerClick = onPlayerClick,
                    onWindSelect = onWindSelect,
                    onDealerSelect = onDealerSelect
                )
            }
            Spacer(Modifier.size(24.dp))
            RecordButton(onClick = onRecordClick)
        }
    }
}

@Composable
fun PlayerCards(
    players: List<PlayerScore>,
    prevailingWind: Wind,
    dealerSeat: Int,
    onPlayerClick: (seat: Int) -> Unit,
    onWindSelect: (Wind) -> Unit,
    onDealerSelect: (seat: Int) -> Unit,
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
                isDealer = players[0].seat == dealerSeat,
                onPlayerClick = { onPlayerClick(players[0].seat) },
                onDealerClick = { onDealerSelect(players[0].seat) }
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            PlayerCard(
                name = players[1].name,
                score = players[1].score,
                isDealer = players[1].seat == dealerSeat,
                onPlayerClick = { onPlayerClick(players[1].seat) },
                onDealerClick = { onDealerSelect(players[1].seat) }
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.width(128.dp)
            ) {
                PrevailingWind(
                    wind = prevailingWind,
                    onWindSelect = onWindSelect
                )
            }
            PlayerCard(
                name = players[3].name,
                score = players[3].score,
                isDealer = players[3].seat == dealerSeat,
                onPlayerClick = { onPlayerClick(players[3].seat) },
                onDealerClick = { onDealerSelect(players[3].seat) }
            )
        }
        Row(
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            PlayerCard(
                name = players[2].name,
                score = players[2].score,
                isDealer = players[2].seat == dealerSeat,
                onPlayerClick = { onPlayerClick(players[2].seat) },
                onDealerClick = { onDealerSelect(players[2].seat) }
            )
        }
    }
}

@Composable
fun PlayerCard(
    name: String,
    score: Int,
    isDealer: Boolean,
    onPlayerClick: () -> Unit,
    onDealerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onPlayerClick,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = name
            )
            Icon(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = score.toString()
            )
            FilterChip(
                selected = isDealer,
                onClick = onDealerClick,
                label = { Text("Dealer") }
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
        Text("Reset Session")
    }
}

@Composable
fun ResetSessionDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reset session?") },
        text = { Text("Every recorded hand in this session will be deleted.") },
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
            sessionName = "Session #1",
            prevailingWind = Wind.EAST,
            dealerSeat = 0,
            players = List(4) { PlayerScore(seat = it, name = "Player ${it + 1}", score = 0) },
            onRecordClick = {},
            onPlayerClick = {},
            onHistoryClick = {},
            onRenameConfirm = {},
            onWindSelect = {},
            onDealerSelect = {},
            onResetConfirm = {},
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        )
    }
}