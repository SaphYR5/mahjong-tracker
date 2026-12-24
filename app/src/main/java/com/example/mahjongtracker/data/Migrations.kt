package com.example.mahjongtracker.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Adds the prevailing wind to existing sessions
internal val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE sessions ADD COLUMN prevailingWind TEXT NOT NULL DEFAULT 'EAST'")
    }
}
