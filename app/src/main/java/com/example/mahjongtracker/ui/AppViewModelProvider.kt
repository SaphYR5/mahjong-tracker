package com.example.mahjongtracker.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mahjongtracker.MahjongApplication
import com.example.mahjongtracker.ui.editplayer.EditPlayerViewModel
import com.example.mahjongtracker.ui.faancalculator.FaanCalculatorViewModel
import com.example.mahjongtracker.ui.history.HistoryViewModel
import com.example.mahjongtracker.ui.recordwin.RecordWinViewModel
import com.example.mahjongtracker.ui.sessions.SessionsViewModel
import com.example.mahjongtracker.ui.tracksession.TrackSessionViewModel

// Creates every ViewModel in the app
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            val container = mahjongApplication().container
            SessionsViewModel(container.sessionDao)
        }
        initializer {
            val container = mahjongApplication().container
            TrackSessionViewModel(
                createSavedStateHandle(),
                container.sessionDao,
                container.playerDao,
                container.handDao
            )
        }
        initializer {
            val container = mahjongApplication().container
            RecordWinViewModel(createSavedStateHandle(), container.playerDao, container.handDao)
        }
        initializer {
            val container = mahjongApplication().container
            EditPlayerViewModel(createSavedStateHandle(), container.playerDao)
        }
        initializer {
            val container = mahjongApplication().container
            FaanCalculatorViewModel(createSavedStateHandle(), container.sessionDao, container.playerDao)
        }
        initializer {
            val container = mahjongApplication().container
            HistoryViewModel(createSavedStateHandle(), container.playerDao, container.handDao)
        }
    }
}

fun CreationExtras.mahjongApplication(): MahjongApplication =
    this[AndroidViewModelFactory.APPLICATION_KEY] as MahjongApplication
