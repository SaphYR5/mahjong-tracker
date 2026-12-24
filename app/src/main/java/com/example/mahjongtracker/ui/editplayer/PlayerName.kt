package com.example.mahjongtracker.ui.editplayer

const val MAX_NAME_LENGTH = 12

fun isValidName(name: String): Boolean = name.isNotBlank()

fun limitName(name: String): String = name.take(MAX_NAME_LENGTH)
