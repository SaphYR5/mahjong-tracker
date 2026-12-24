package com.example.mahjongtracker.data.session

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.mahjongtracker.data.player.Player
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Transaction
    @Query("SELECT * FROM sessions ORDER BY lastAccessed DESC, sessionId DESC")
    fun getSessions(): Flow<List<SessionWithPlayers>>

    @Query("SELECT name FROM sessions WHERE sessionId = :sessionId")
    fun getName(sessionId: Int): Flow<String>

    @Insert
    suspend fun insertSession(session: Session): Long

    @Insert
    suspend fun insertPlayers(players: List<Player>)

    @Query("UPDATE sessions SET name = :name WHERE sessionId = :sessionId")
    suspend fun updateName(sessionId: Int, name: String)

    @Query("UPDATE sessions SET lastAccessed = :lastAccessed WHERE sessionId = :sessionId")
    suspend fun updateLastAccessed(sessionId: Int, lastAccessed: Long)

    // A blank name becomes "Session #n"
    suspend fun renameSession(sessionId: Int, name: String) {
        updateName(sessionId, name.ifBlank { "Session #$sessionId" })
    }

    // Adds a session with 4 players
    @Transaction
    suspend fun createSession(name: String, timestamp: Long): Int {
        val sessionId = insertSession(Session(name = name, lastAccessed = timestamp)).toInt()
        renameSession(sessionId, name)
        insertPlayers(List(4) { seat -> Player(sessionId, seat, "Player ${seat + 1}") })
        return sessionId
    }
}
