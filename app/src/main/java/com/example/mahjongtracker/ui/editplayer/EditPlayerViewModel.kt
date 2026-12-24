package com.example.mahjongtracker.ui.editplayer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahjongtracker.data.player.PlayerDao
import kotlinx.coroutines.launch

class EditPlayerViewModel(
    savedStateHandle: SavedStateHandle,
    private val playerDao: PlayerDao
) : ViewModel() {

    val seat: Int = checkNotNull(savedStateHandle[EDIT_PLAYER_SEAT_ARG])

    var name by mutableStateOf("")
        private set

    init {
        viewModelScope.launch {
            name = playerDao.getPlayer(seat)?.name ?: ""
        }
    }

    fun updateName(newName: String) {
        name = limitName(newName)
    }

    suspend fun save() {
        playerDao.updateName(seat, name.trim())
    }
}

const val EDIT_PLAYER_SEAT_ARG = "seat"
