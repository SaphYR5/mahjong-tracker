package com.example.mahjongtracker

import android.app.Application

class MahjongApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
