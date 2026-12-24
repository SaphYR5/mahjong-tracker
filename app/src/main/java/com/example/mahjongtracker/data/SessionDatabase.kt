package com.example.mahjongtracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.mahjongtracker.data.hand.Hand
import com.example.mahjongtracker.data.hand.HandDao
import com.example.mahjongtracker.data.player.Player
import com.example.mahjongtracker.data.player.PlayerDao
import com.example.mahjongtracker.data.session.Session
import com.example.mahjongtracker.data.session.SessionDao

@Database(entities = [Session::class, Player::class, Hand::class], version = 3, exportSchema = false)
abstract class SessionDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao
    abstract fun playerDao(): PlayerDao
    abstract fun handDao(): HandDao

    companion object {
        @Volatile
        private var Instance: SessionDatabase? = null

        fun getDatabase(context: Context): SessionDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, SessionDatabase::class.java, "session_database")
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
