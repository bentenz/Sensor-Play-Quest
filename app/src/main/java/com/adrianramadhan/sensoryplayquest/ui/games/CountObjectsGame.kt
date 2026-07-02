package com.adrianramadhan.sensoryplayquest.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adrianramadhan.sensoryplayquest.data.ProfileStore
import com.adrianramadhan.sensoryplayquest.ui.screens.OnFinished
import com.adrianramadhan.sensoryplayquest.util.TtsHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class ObjectDef(val emoji: String, val name: String)
private val OBJECTS = listOf(
    ObjectDef("⭐","bintang"), ObjectDef("🔴","lingkaran merah"), ObjectDef("🔵","lingkaran biru"),
    ObjectDef("🟡","lingkaran kuning"), ObjectDef("❤️","hati"), ObjectDef("🟢","lingkaran hijau"),
    ObjectDef("🔷","berlian"), ObjectDef("⬛","kotak hitam"),
)

@Composable
fun CountObjectsGame(onFinished: OnFinished, onQuit: () -> Unit, profile: ProfileStore, tts: TtsHelper) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val TOTAL = 10; val gameStart = remember { System.currentTimeMillis() }
    var round by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var obj by remember { mutableStateOf(OBJECTS[0]) }
    var options by remember { mutableStateOf(listOf<Int>()) }
    var feedback by remember { mutableStateOf(FeedbackState.None) }
    var locked by remember { mutableStateOf(false) }

    fun setup() {
        val cnt = (3..9).random()
        val o = OBJECTS.random()
        obj = o; correctCount = cnt
        val wrongs = (1..9).filter { it != cnt }.shuffled().take(3)
        options = (listOf(cnt) + wrongs).shuffled()
        feedback = FeedbackState.None; locked = false
        if (profile.soundEnabled) tts.speak("Hitung ${o.name}")
    }
    LaunchedEffect(Unit) { setup() }

    fun onAnswer(n: Int) {
        if (locked) return; locked = true
        val correct = n == correctCount
        if (correct) { score += 10; vibrate(ctx, true); feedback = FeedbackState.Correct }
        else { vibrate(ctx, false); feedback = FeedbackState.Wrong }
        scope.launch {
            delay(700)
            if (round >= TOTAL) onFinished("count-objects", score, 100, "Hitung Benda", ((System.currentTimeMillis() - gameStart) / 1000).toInt())
            else { round++; setup() }
        }
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize()) {
            GameHeader("Hitung Benda", score, round, TOTAL, onQuit)
            Column(
                Modifier.fillMaxSize().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Ada berapa?", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    // Display objects in rows
                    val rows = (0 until correctCount).chunked(4)
                    rows.forEach { rowItems ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowItems.forEach { _ ->
                                Text(obj.emoji, fontSize = 34.sp)
                            }
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    options.chunked(2).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            row.forEach { n ->
                                Box(
                                    Modifier.weight(1f).height(72.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                                        .clickable { onAnswer(n) },
                                    contentAlignment = Alignment.Center
                                ) { Text("$n", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) }
                            }
                        }
                    }
                }
            }
        }
        FeedbackOverlay(feedback)
    }
}
