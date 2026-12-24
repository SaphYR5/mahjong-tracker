package com.example.mahjongtracker.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.mahjongtracker.ui.editplayer.EDIT_PLAYER_SEAT_ARG
import com.example.mahjongtracker.ui.editplayer.EditPlayerScreen
import com.example.mahjongtracker.ui.history.HistoryScreen
import com.example.mahjongtracker.ui.recordwin.RecordWinScreen
import com.example.mahjongtracker.ui.tracksession.TrackSessionScreen

enum class MahjongScreen() {
    TrackSession,
    RecordWin,
    EditPlayer,
    History,
}

@Composable
fun MahjongNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = MahjongScreen.TrackSession.name,
        modifier = modifier
    ) {
        composable(route = MahjongScreen.TrackSession.name) {
            TrackSessionScreen(
                onRecordClick = { navController.navigate(MahjongScreen.RecordWin.name) },
                onPlayerClick = { seat -> navController.navigate("${MahjongScreen.EditPlayer.name}/$seat") },
                onHistoryClick = { navController.navigate(MahjongScreen.History.name) },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            )
        }
        composable(route = MahjongScreen.RecordWin.name) {
            RecordWinScreen(
                onSaved = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            )
        }
        composable(
            route = "${MahjongScreen.EditPlayer.name}/{$EDIT_PLAYER_SEAT_ARG}",
            arguments = listOf(navArgument(EDIT_PLAYER_SEAT_ARG) { type = NavType.IntType })
        ) {
            EditPlayerScreen(
                onSaved = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            )
        }
        composable(route = MahjongScreen.History.name) {
            HistoryScreen(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            )
        }
    }
}