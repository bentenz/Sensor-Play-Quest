package com.adrianramadhan.sensoryplayquest.ui.screens

import androidx.compose.runtime.Composable
import com.adrianramadhan.sensoryplayquest.data.ProfileStore
import com.adrianramadhan.sensoryplayquest.ui.games.*
import com.adrianramadhan.sensoryplayquest.util.TtsHelper

typealias OnFinished = (gameId: String, score: Int, maxScore: Int, gameName: String, duration: Int) -> Unit

@Composable
fun GameScreen(
    gameId: String,
    profileStore: ProfileStore,
    ttsHelper: TtsHelper,
    onFinished: OnFinished,
    onQuit: () -> Unit
) {
    when (gameId) {
        "color-match"    -> ColorMatchGame(onFinished, onQuit, profileStore, ttsHelper)
        "number-touch"   -> NumberTouchGame(onFinished, onQuit, profileStore, ttsHelper)
        "shape-finder"   -> ShapeFinderGame(onFinished, onQuit, profileStore, ttsHelper)
        "memory-cards"   -> MemoryCardsGame(onFinished, onQuit, profileStore)
        "voice-match"    -> VoiceMatchGame(onFinished, onQuit, profileStore, ttsHelper)
        "count-objects"  -> CountObjectsGame(onFinished, onQuit, profileStore, ttsHelper)
        "true-false"     -> TrueFalseGame(onFinished, onQuit, profileStore, ttsHelper)
        "reaction-speed" -> ReactionSpeedGame(onFinished, onQuit, profileStore)
        "word-category"  -> WordCategoryGame(onFinished, onQuit, profileStore, ttsHelper)
        "color-pattern"  -> ColorPatternGame(onFinished, onQuit, profileStore, ttsHelper)
    }
}
