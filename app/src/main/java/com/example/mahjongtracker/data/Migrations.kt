package com.example.mahjongtracker.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Adds the prevailing wind to existing sessions
internal val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE sessions ADD COLUMN prevailingWind TEXT NOT NULL DEFAULT 'EAST'")
    }
}

// Adds the dealer to existing sessions, starting with player 1
internal val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE sessions ADD COLUMN dealerSeat INTEGER NOT NULL DEFAULT 0")
    }
}
