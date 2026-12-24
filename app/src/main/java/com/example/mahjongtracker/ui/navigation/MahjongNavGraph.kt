package com.example.mahjongtracker.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.mahjongtracker.ui.editplayer.EDIT_PLAYER_SEAT_ARG
import com.example.mahjongtracker.ui.editplayer.EditPlayerScreen
import com.example.mahjongtracker.ui.history.HistoryScreen
import com.example.mahjongtracker.ui.recordwin.RecordWinScreen
import com.example.mahjongtracker.ui.sessions.SessionsScreen
import com.example.mahjongtracker.ui.tracksession.TrackSessionScreen

enum class MahjongScreen() {
    Sessions,
    TrackSession,
    RecordWin,
    EditPlayer,
    History,
}

private val sessionIdArg = navArgument(SESSION_ID_ARG) { type = NavType.IntType }

private fun NavBackStackEntry.sessionId(): Int = checkNotNull(arguments).getInt(SESSION_ID_ARG)

@Composable
fun MahjongNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = MahjongScreen.Sessions.name,
        modifier = modifier
    ) {
        composable(route = MahjongScreen.Sessions.name) {
            SessionsScreen(
                onSessionClick = { sessionId ->
                    navController.navigate("${MahjongScreen.TrackSession.name}/$sessionId")
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            )
        }
        composable(
            route = "${MahjongScreen.TrackSession.name}/{$SESSION_ID_ARG}",
            arguments = listOf(sessionIdArg)
        ) { entry ->
            val sessionId = entry.sessionId()
            TrackSessionScreen(
                onRecordClick = { navController.navigate("${MahjongScreen.RecordWin.name}/$sessionId") },
                onPlayerClick = { seat -> navController.navigate("${MahjongScreen.EditPlayer.name}/$sessionId/$seat") },
                onHistoryClick = { navController.navigate("${MahjongScreen.History.name}/$sessionId") },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            )
        }
        composable(
            route = "${MahjongScreen.RecordWin.name}/{$SESSION_ID_ARG}",
            arguments = listOf(sessionIdArg)
        ) {
            RecordWinScreen(
                onSaved = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            )
        }
        composable(
            route = "${MahjongScreen.EditPlayer.name}/{$SESSION_ID_ARG}/{$EDIT_PLAYER_SEAT_ARG}",
            arguments = listOf(
                sessionIdArg,
                navArgument(EDIT_PLAYER_SEAT_ARG) { type = NavType.IntType }
            )
        ) {
            EditPlayerScreen(
                onSaved = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            )
        }
        composable(
            route = "${MahjongScreen.History.name}/{$SESSION_ID_ARG}",
            arguments = listOf(sessionIdArg)
        ) {
            HistoryScreen(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            )
        }
    }
}