package com.adrianramadhan.sensoryplayquest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.adrianramadhan.sensoryplayquest.data.ProfileStore
import com.adrianramadhan.sensoryplayquest.ui.screens.*
import com.adrianramadhan.sensoryplayquest.ui.theme.SensoryPlayTheme
import com.adrianramadhan.sensoryplayquest.util.TtsHelper

/**
 * SensoryPlay Quest — Native Android
 * © 2026 Adrian Ramadhan. All rights reserved.
 */
class MainActivity : ComponentActivity() {

    private lateinit var profileStore: ProfileStore
    private lateinit var ttsHelper: TtsHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        profileStore = ProfileStore(this)
        ttsHelper = TtsHelper(this)

        setContent {
            val isDark = when (profileStore.darkMode) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }
            SensoryPlayTheme(darkTheme = isDark) {
                AppNavHost(profileStore, ttsHelper)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ttsHelper.shutdown()
    }
}

@Composable
fun AppNavHost(profileStore: ProfileStore, ttsHelper: TtsHelper) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "main") {
        composable("main") {
            MainTabsScreen(
                profileStore = profileStore,
                onPlayGame = { gameId -> navController.navigate("game/$gameId") }
            )
        }
        composable(
            route = "game/{gameId}",
            arguments = listOf(navArgument("gameId") { type = NavType.StringType })
        ) { backStackEntry ->
            val gameId = backStackEntry.arguments?.getString("gameId") ?: return@composable
            GameScreen(
                gameId = gameId,
                profileStore = profileStore,
                ttsHelper = ttsHelper,
                onFinished = { gameId2, score, maxScore, gameName, duration ->
                    profileStore.recordGame(gameId2, gameName, score, maxScore)
                    navController.navigate(
                        "results/$gameId2/$score/$maxScore/${gameName.encodeUrl()}/$duration"
                    ) { popUpTo("game/$gameId2") { inclusive = true } }
                },
                onQuit = { navController.popBackStack() }
            )
        }
        composable(
            route = "results/{gameId}/{score}/{maxScore}/{gameName}/{duration}",
            arguments = listOf(
                navArgument("gameId") { type = NavType.StringType },
                navArgument("score") { type = NavType.IntType },
                navArgument("maxScore") { type = NavType.IntType },
                navArgument("gameName") { type = NavType.StringType },
                navArgument("duration") { type = NavType.IntType },
            )
        ) { backStackEntry ->
            val args = backStackEntry.arguments!!
            ResultsScreen(
                gameId = args.getString("gameId")!!,
                score = args.getInt("score"),
                maxScore = args.getInt("maxScore"),
                gameName = args.getString("gameName")!!.decodeUrl(),
                duration = args.getInt("duration"),
                onPlayAgain = {
                    navController.navigate("game/${args.getString("gameId")}") {
                        popUpTo("results/${args.getString("gameId")}/${args.getInt("score")}/${args.getInt("maxScore")}/${args.getString("gameName")}/${args.getInt("duration")}") { inclusive = true }
                    }
                },
                onHome = { navController.navigate("main") { popUpTo("main") { inclusive = true } } }
            )
        }
    }
}

fun String.encodeUrl() = replace(" ", "_")
fun String.decodeUrl() = replace("_", " ")
