package com.example.mahjongtracker.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mahjongtracker.ui.AppViewModelProvider
import com.example.mahjongtracker.ui.theme.MahjongTrackerTheme

const val HISTORY_LIST_TAG = "historyList"

@Composable
fun HistoryScreen(
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HistoryLayout(
        hands = uiState.hands,
        onDeleteConfirm = viewModel::deleteHand,
        modifier = modifier
    )
}

@Composable
fun HistoryLayout(
    hands: List<HandItem>,
    onDeleteConfirm: (handId: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var handToDelete by rememberSaveable { mutableStateOf<Int?>(null) }

    handToDelete?.let { handId ->
        val number = hands.firstOrNull { it.handId == handId }?.number
        DeleteHandDialog(
            number = number,
            onConfirm = {
                handToDelete = null
                onDeleteConfirm(handId)
            },
            onDismiss = { handToDelete = null }
        )
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text("History", modifier = Modifier.padding(8.dp))
        if (hands.isEmpty()) {
            Text("No hands recorded yet.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(HISTORY_LIST_TAG)
            ) {
                items(hands, key = { it.handId }) { hand ->
                    HandRow(
                        hand = hand,
                        onDeleteClick = { handToDelete = hand.handId }
                    )
                }
            }
        }
    }
}

@Composable
fun HandRow(
    hand: HandItem,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("#${hand.number} ${hand.description}")
                Text(hand.changes)
            }
            TextButton(onClick = onDeleteClick) {
                Text("Delete")
            }
        }
    }
}

@Composable
fun DeleteHandDialog(
    number: Int?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (number != null) "Delete hand #$number?" else "Delete hand?") },
        text = { Text("Its points will be removed from every player's score.") },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Confirm Delete") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun HistoryScreenPreview() {
    MahjongTrackerTheme {
        HistoryLayout(
            hands = listOf(
                HandItem(2, 2, "Self-draw: Player 2, 10 faan", "Player 1 -128, Player 2 +384, Player 3 -128, Player 4 -128"),
                HandItem(1, 1, "Throw: Player 1 won off Player 3, 5 faan", "Player 1 +48, Player 3 -48")
            ),
            onDeleteConfirm = {},
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        )
    }
}
