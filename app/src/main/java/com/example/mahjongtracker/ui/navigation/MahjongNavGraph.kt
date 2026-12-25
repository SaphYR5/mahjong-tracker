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
import com.example.mahjongtracker.ui.common.PageWithTopBar
import com.example.mahjongtracker.ui.editplayer.EDIT_PLAYER_SEAT_ARG
import com.example.mahjongtracker.ui.editplayer.EditPlayerScreen
import com.example.mahjongtracker.ui.faancalculator.FaanCalculatorScreen
import com.example.mahjongtracker.ui.history.HistoryScreen
import com.example.mahjongtracker.ui.home.HomeScreen
import com.example.mahjongtracker.ui.recordwin.RecordWinScreen
import com.example.mahjongtracker.ui.sessions.SessionsScreen
import com.example.mahjongtracker.ui.settings.SettingsScreen
import com.example.mahjongtracker.ui.tracksession.TrackSessionScreen

enum class MahjongScreen() {
    Home,
    Settings,
    Sessions,
    TrackSession,
    RecordWin,
    FaanCalculator,
    EditPlayer,
    History,
}

private val trackSessionRoute = "${MahjongScreen.TrackSession.name}/{$SESSION_ID_ARG}"
private val recordWinRoute = "${MahjongScreen.RecordWin.name}/{$SESSION_ID_ARG}"

private val sessionIdArg = navArgument(SESSION_ID_ARG) { type = NavType.IntType }

private fun NavBackStackEntry.sessionId(): Int = checkNotNull(arguments).getInt(SESSION_ID_ARG)

@Composable
fun MahjongNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val backToHome: () -> Unit = { navController.popBackStack(MahjongScreen.Home.name, inclusive = false) }
    val backToSessions: () -> Unit = { navController.popBackStack(MahjongScreen.Sessions.name, inclusive = false) }
    val backToSession: () -> Unit = { navController.popBackStack(trackSessionRoute, inclusive = false) }
    val backToRecordWin: () -> Unit = { navController.popBackStack(recordWinRoute, inclusive = false) }

    NavHost(
        navController = navController,
        startDestination = MahjongScreen.Home.name,
        modifier = modifier
    ) {
        composable(route = MahjongScreen.Home.name) {
            HomeScreen(
                onSettingsClick = { navController.navigate(MahjongScreen.Settings.name) },
                onSessionsClick = { navController.navigate(MahjongScreen.Sessions.name) },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            )
        }
        composable(route = MahjongScreen.Settings.name) {
            PageWithTopBar(onBackClick = backToHome) {
                SettingsScreen(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                )
            }
        }
        composable(route = MahjongScreen.Sessions.name) {
            PageWithTopBar(onBackClick = backToHome) {
                SessionsScreen(
                    onSessionClick = { sessionId ->
                        navController.navigate("${MahjongScreen.TrackSession.name}/$sessionId")
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                )
            }
        }
        composable(
            route = trackSessionRoute,
            arguments = listOf(sessionIdArg)
        ) { entry ->
            val sessionId = entry.sessionId()
            PageWithTopBar(
                onBackClick = backToSessions,
                onHomeClick = backToHome
            ) {
                TrackSessionScreen(
                    onRecordClick = { navController.navigate("${MahjongScreen.RecordWin.name}/$sessionId") },
                    onPlayerClick = { seat -> navController.navigate("${MahjongScreen.EditPlayer.name}/$sessionId/$seat") },
                    onHistoryClick = { navController.navigate("${MahjongScreen.History.name}/$sessionId") },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                )
            }
        }
        composable(
            route = recordWinRoute,
            arguments = listOf(sessionIdArg)
        ) { entry ->
            val sessionId = entry.sessionId()
            PageWithTopBar(onBackClick = backToSession) {
                RecordWinScreen(
                    onSaved = backToSession,
                    onCalculateFaanClick = {
                        navController.navigate("${MahjongScreen.FaanCalculator.name}/$sessionId")
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                )
            }
        }
        composable(
            route = "${MahjongScreen.FaanCalculator.name}/{$SESSION_ID_ARG}",
            arguments = listOf(sessionIdArg)
        ) {
            PageWithTopBar(onBackClick = backToRecordWin) {
                FaanCalculatorScreen(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                )
            }
        }
        composable(
            route = "${MahjongScreen.EditPlayer.name}/{$SESSION_ID_ARG}/{$EDIT_PLAYER_SEAT_ARG}",
            arguments = listOf(
                sessionIdArg,
                navArgument(EDIT_PLAYER_SEAT_ARG) { type = NavType.IntType }
            )
        ) {
            PageWithTopBar(onBackClick = backToSession) {
                EditPlayerScreen(
                    onSaved = backToSession,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                )
            }
        }
        composable(
            route = "${MahjongScreen.History.name}/{$SESSION_ID_ARG}",
            arguments = listOf(sessionIdArg)
        ) {
            PageWithTopBar(onBackClick = backToSession) {
                HistoryScreen(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                )
            }
        }
    }
}
