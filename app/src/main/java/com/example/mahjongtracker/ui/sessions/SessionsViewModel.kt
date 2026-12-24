package com.example.mahjongtracker.ui.sessions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahjongtracker.data.session.SessionDao
import com.example.mahjongtracker.data.session.SessionWithPlayers
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SessionItem(
    val sessionId: Int,
    val name: String,
    val lastAccessed: String,
    val players: String
)

data class SessionsUiState(
    val sessions: List<SessionItem> = emptyList()
)

class SessionsViewModel(
    private val sessionDao: SessionDao,
    private val clock: () -> Long = System::currentTimeMillis
) : ViewModel() {

    val uiState: StateFlow<SessionsUiState> = sessionDao.getSessions()
        .map(::toSessionsUiState)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SessionsUiState()
        )

    suspend fun createSession(name: String): Int =
        sessionDao.createSession(name.trim(), clock())

    fun renameSession(sessionId: Int, name: String) {
        viewModelScope.launch {
            sessionDao.renameSession(sessionId, name.trim())
        }
    }

    fun deleteSession(sessionId: Int) {
        viewModelScope.launch {
            sessionDao.deleteSession(sessionId)
        }
    }
}

fun toSessionsUiState(sessions: List<SessionWithPlayers>): SessionsUiState =
    SessionsUiState(
        sessions = sessions.map { (session, players) ->
            SessionItem(
                sessionId = session.sessionId,
                name = session.name,
                lastAccessed = formatDate(session.lastAccessed),
                players = players.sortedBy { it.seat }.joinToString(", ") { it.name }
            )
        }
    )

fun formatDate(timestamp: Long): String =
    SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(timestamp))
