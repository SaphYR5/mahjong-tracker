package com.example.mahjongtracker.ui.navigation

import androidx.lifecycle.SavedStateHandle

const val SESSION_ID_ARG = "sessionId"

fun SavedStateHandle.sessionId(): Int = checkNotNull(this[SESSION_ID_ARG])
