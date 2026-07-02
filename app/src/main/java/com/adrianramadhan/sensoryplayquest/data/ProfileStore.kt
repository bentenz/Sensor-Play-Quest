package com.adrianramadhan.sensoryplayquest.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

data class RecentScore(
    val gameId: String,
    val gameName: String,
    val score: Int,
    val maxScore: Int,
    val timestamp: Long
)

class ProfileStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("sensoryplay_profile", Context.MODE_PRIVATE)

    var playerName by mutableStateOf(prefs.getString("playerName", "Pemain") ?: "Pemain")
        private set

    var totalScore by mutableStateOf(prefs.getInt("totalScore", 0))
        private set

    var gamesPlayed by mutableStateOf(prefs.getInt("gamesPlayed", 0))
        private set

    var streak by mutableStateOf(prefs.getInt("streak", 0))
        private set

    var soundEnabled by mutableStateOf(prefs.getBoolean("soundEnabled", true))
        private set

    var darkMode by mutableStateOf(prefs.getString("darkMode", "system") ?: "system")
        private set

    var highScores by mutableStateOf(loadHighScores())
        private set

    var recentScores by mutableStateOf(loadRecentScores())
        private set

    fun updateName(name: String) {
        playerName = name
        prefs.edit().putString("playerName", name).apply()
    }

    fun toggleSound() {
        soundEnabled = !soundEnabled
        prefs.edit().putBoolean("soundEnabled", soundEnabled).apply()
    }

    fun updateDarkMode(mode: String) {
        darkMode = mode
        prefs.edit().putString("darkMode", mode).apply()
    }

    fun recordGame(gameId: String, gameName: String, score: Int, maxScore: Int) {
        val prev = highScores[gameId] ?: 0
        if (score > prev) {
            highScores = highScores + (gameId to score)
            saveHighScores()
        }
        totalScore += score
        gamesPlayed += 1
        prefs.edit()
            .putInt("totalScore", totalScore)
            .putInt("gamesPlayed", gamesPlayed)
            .apply()

        val newRecent = RecentScore(gameId, gameName, score, maxScore, System.currentTimeMillis())
        val updated = (listOf(newRecent) + recentScores).take(10)
        recentScores = updated
        saveRecentScores(updated)

        updateStreak()
    }

    fun resetProgress() {
        playerName = "Pemain"
        totalScore = 0
        gamesPlayed = 0
        streak = 0
        highScores = emptyMap()
        recentScores = emptyList()
        prefs.edit().clear().putString("playerName", "Pemain").apply()
    }

    private fun updateStreak() {
        val today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val lastDay = prefs.getInt("lastPlayDay", -1)
        val newStreak = when {
            lastDay == today -> streak
            lastDay == today - 1 -> streak + 1
            else -> 1
        }
        streak = newStreak
        prefs.edit()
            .putInt("lastPlayDay", today)
            .putInt("streak", newStreak)
            .apply()
    }

    private fun loadHighScores(): Map<String, Int> {
        val json = prefs.getString("highScores", "{}") ?: "{}"
        return try {
            val obj = JSONObject(json)
            obj.keys().asSequence().associate { it to obj.getInt(it) }
        } catch (e: Exception) { emptyMap() }
    }

    private fun saveHighScores() {
        val obj = JSONObject()
        highScores.forEach { (k, v) -> obj.put(k, v) }
        prefs.edit().putString("highScores", obj.toString()).apply()
    }

    private fun loadRecentScores(): List<RecentScore> {
        val json = prefs.getString("recentScores", "[]") ?: "[]"
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map {
                val o = arr.getJSONObject(it)
                RecentScore(
                    o.getString("gameId"), o.getString("gameName"),
                    o.getInt("score"), o.getInt("maxScore"), o.getLong("timestamp")
                )
            }
        } catch (e: Exception) { emptyList() }
    }

    private fun saveRecentScores(scores: List<RecentScore>) {
        val arr = JSONArray()
        scores.forEach {
            val o = JSONObject()
            o.put("gameId", it.gameId); o.put("gameName", it.gameName)
            o.put("score", it.score); o.put("maxScore", it.maxScore)
            o.put("timestamp", it.timestamp)
            arr.put(o)
        }
        prefs.edit().putString("recentScores", arr.toString()).apply()
    }
}
