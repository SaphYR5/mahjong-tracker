package com.example.mahjongtracker.data.session

import androidx.room.Embedded
import androidx.room.Relation
import com.example.mahjongtracker.data.player.Player

data class SessionWithPlayers(
    @Embedded
    val session: Session,
    @Relation(parentColumn = "sessionId", entityColumn = "sessionId")
    val players: List<Player>
)
