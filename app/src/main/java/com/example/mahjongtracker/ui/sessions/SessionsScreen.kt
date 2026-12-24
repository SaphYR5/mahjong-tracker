package com.example.mahjongtracker.ui.sessions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.mahjongtracker.ui.common.SessionNameDialog
import com.example.mahjongtracker.ui.theme.MahjongTrackerTheme
import kotlinx.coroutines.launch

const val SESSIONS_LIST_TAG = "sessionsList"

@Composable
fun SessionsScreen(
    onSessionClick: (sessionId: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SessionsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()

    SessionsLayout(
        sessions = uiState.sessions,
        onSessionClick = onSessionClick,
        onCreateConfirm = { name ->
            coroutineScope.launch {
                onSessionClick(viewModel.createSession(name))
            }
        },
        onRenameConfirm = viewModel::renameSession,
        onDeleteConfirm = viewModel::deleteSession,
        modifier = modifier
    )
}

@Composable
fun SessionsLayout(
    sessions: List<SessionItem>,
    onSessionClick: (sessionId: Int) -> Unit,
    onCreateConfirm: (name: String) -> Unit,
    onRenameConfirm: (sessionId: Int, name: String) -> Unit,
    onDeleteConfirm: (sessionId: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    var sessionToRename by rememberSaveable { mutableStateOf<Int?>(null) }
    var sessionToDelete by rememberSaveable { mutableStateOf<Int?>(null) }

    if (showCreateDialog) {
        SessionNameDialog(
            title = "New session",
            confirmText = "Create",
            onConfirm = { name ->
                showCreateDialog = false
                onCreateConfirm(name)
            },
            onDismiss = { showCreateDialog = false }
        )
    }

    sessions.firstOrNull { it.sessionId == sessionToRename }?.let { session ->
        SessionNameDialog(
            title = "Rename session",
            confirmText = "Rename",
            onConfirm = { name ->
                sessionToRename = null
                onRenameConfirm(session.sessionId, name)
            },
            onDismiss = { sessionToRename = null },
            initialName = session.name
        )
    }

    sessions.firstOrNull { it.sessionId == sessionToDelete }?.let { session ->
        DeleteSessionDialog(
            name = session.name,
            onConfirm = {
                sessionToDelete = null
                onDeleteConfirm(session.sessionId)
            },
            onDismiss = { sessionToDelete = null }
        )
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Text(
            text = "Sessions",
            style = MaterialTheme.typography.headlineMedium
        )
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag(SESSIONS_LIST_TAG)
        ) {
            items(sessions, key = { it.sessionId }) { session ->
                SessionCard(
                    session = session,
                    onClick = { onSessionClick(session.sessionId) },
                    onRenameClick = { sessionToRename = session.sessionId },
                    onDeleteClick = { sessionToDelete = session.sessionId }
                )
            }
        }
        Button(
            onClick = { showCreateDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Create new game")
        }
    }
}

@Composable
fun SessionCard(
    session: SessionItem,
    onClick: () -> Unit,
    onRenameClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text("Last accessed: ${session.lastAccessed}")
                Text(session.players)
            }
            Column {
                TextButton(onClick = onRenameClick) {
                    Text("R")
                }
                TextButton(onClick = onDeleteClick) {
                    Text("D")
                }
            }
        }
    }
}

@Composable
fun DeleteSessionDialog(
    name: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { Text("Are you sure you want to delete '$name'?") },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Delete") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun SessionsScreenPreview() {
    MahjongTrackerTheme {
        SessionsLayout(
            sessions = listOf(
                SessionItem(2, "Christmas", "25 Dec 2026", "Player 1, Player 2, Player 3, Player 4"),
                SessionItem(1, "Session #1", "24 Dec 2026", "Player 1, Player 2, Player 3, Player 4")
            ),
            onSessionClick = {},
            onCreateConfirm = {},
            onRenameConfirm = { _, _ -> },
            onDeleteConfirm = {},
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        )
    }
}
