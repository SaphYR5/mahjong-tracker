package com.example.mahjongtracker

import android.content.Context
import com.example.mahjongtracker.data.SessionDatabase
import com.example.mahjongtracker.data.hand.HandDao
import com.example.mahjongtracker.data.player.PlayerDao

// Holds the app's single database and its DAOs
class AppContainer(context: Context) {
    private val database: SessionDatabase by lazy { SessionDatabase.getDatabase(context) }

    val playerDao: PlayerDao by lazy { database.playerDao() }
    val handDao: HandDao by lazy { database.handDao() }
}
