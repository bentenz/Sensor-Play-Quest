package com.adrianramadhan.sensoryplayquest.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adrianramadhan.sensoryplayquest.data.ProfileStore
import com.adrianramadhan.sensoryplayquest.ui.screens.OnFinished
import com.adrianramadhan.sensoryplayquest.util.TtsHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class Statement(val text: String, val answer: Boolean)
private val STATEMENTS = listOf(
    Statement("Merah adalah warna", true),
    Statement("Kucing bisa terbang", false),
    Statement("2 + 2 = 4", true),
    Statement("Matahari terbenam di timur", false),
    Statement("Gajah lebih besar dari semut", true),
    Statement("Air membeku saat panas", false),
    Statement("Bumi berbentuk bulat", true),
    Statement("Ikan hidup di darat", false),
    Statement("Siang hari lebih terang dari malam", true),
    Statement("Pohon tumbuh dari bawah ke atas", true),
    Statement("Salju berwarna hitam", false),
    Statement("Bunga tumbuh dari biji", true),
    Statement("Angka 5 lebih besar dari 8", false),
    Statement("Burung bisa bernyanyi", true),
    Statement("Kucing adalah ikan", false),
    Statement("Langit berwarna biru", true),
    Statement("Anjing bisa menggonggong", true),
    Statement("Api terasa dingin", false),
    Statement("Nasi terbuat dari padi", true),
    Statement("Bulan adalah bintang", false),
)

@Composable
fun TrueFalseGame(onFinished: OnFinished, onQuit: () -> Unit, profile: ProfileStore, tts: TtsHelper) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val TOTAL = 10; val gameStart = remember { System.currentTimeMillis() }
    val pool = remember { STATEMENTS.shuffled().take(TOTAL) }
    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf(FeedbackState.None) }
    var locked by remember { mutableStateOf(false) }
    val current = pool.getOrNull(round) ?: pool.last()

    LaunchedEffect(round) {
        feedback = FeedbackState.None; locked = false
        if (profile.soundEnabled) tts.speak(current.text)
    }

    fun onAnswer(ans: Boolean) {
        if (locked) return; locked = true
        val correct = ans == current.answer
        val newScore = score + if (correct) 10 else 0
        score = newScore
        if (correct) { vibrate(ctx, true); feedback = FeedbackState.Correct }
        else { vibrate(ctx, false); feedback = FeedbackState.Wrong }
        scope.launch {
            delay(800)
            val nr = round + 1
            if (nr >= TOTAL) onFinished("true-false", newScore, 100, "Benar atau Salah", ((System.currentTimeMillis() - gameStart) / 1000).toInt())
            else round = nr
        }
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize()) {
            GameHeader("Benar atau Salah", score, round + 1, TOTAL, onQuit)
            Column(
                Modifier.fillMaxSize().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Text(
                        current.text,
                        modifier = Modifier.padding(32.dp).fillMaxWidth(),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(
                        Modifier.weight(1f).height(90.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF10B981))
                            .clickable { onAnswer(true) },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(28.dp))
                            Text("BENAR", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    }
                    Box(
                        Modifier.weight(1f).height(90.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFEF4444))
                            .clickable { onAnswer(false) },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Close, null, tint = Color.White, modifier = Modifier.size(28.dp))
                            Text("SALAH", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    }
                }
            }
        }
        FeedbackOverlay(feedback)
    }
}
