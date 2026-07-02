package com.adrianramadhan.sensoryplayquest.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adrianramadhan.sensoryplayquest.data.ProfileStore
import com.adrianramadhan.sensoryplayquest.ui.screens.OnFinished
import com.adrianramadhan.sensoryplayquest.util.TtsHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class GameColor(val name: String, val color: Color)
private val COLORS = listOf(
    GameColor("Merah", Color(0xFFEF4444)),
    GameColor("Biru", Color(0xFF3B82F6)),
    GameColor("Kuning", Color(0xFFFBBF24)),
    GameColor("Hijau", Color(0xFF10B981)),
    GameColor("Ungu", Color(0xFF8B5CF6)),
    GameColor("Oranye", Color(0xFFF97316)),
)

@Composable
fun ColorMatchGame(onFinished: OnFinished, onQuit: () -> Unit, profile: ProfileStore, tts: TtsHelper) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val TOTAL = 10
    var round by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var target by remember { mutableStateOf(COLORS[0]) }
    var options by remember { mutableStateOf(COLORS.take(4)) }
    var feedback by remember { mutableStateOf(FeedbackState.None) }
    var locked by remember { mutableStateOf(false) }
    val startTime = remember { System.currentTimeMillis() }
    val gameStart = remember { System.currentTimeMillis() }

    fun setup() {
        val tgt = COLORS.random()
        val others = COLORS.filter { it.name != tgt.name }.shuffled().take(3)
        target = tgt; options = (listOf(tgt) + others).shuffled()
        feedback = FeedbackState.None; locked = false
        if (profile.soundEnabled) tts.speak("Sentuh warna ${tgt.name}")
    }
    LaunchedEffect(Unit) { setup() }

    fun onTap(c: GameColor) {
        if (locked) return; locked = true
        val correct = c.name == target.name
        val bonus = if (correct && (System.currentTimeMillis() - startTime) < 1500) 5 else 0
        if (correct) { score += 10 + bonus; vibrate(ctx, true); feedback = FeedbackState.Correct }
        else { vibrate(ctx, false); feedback = FeedbackState.Wrong }
        scope.launch {
            delay(700)
            if (round >= TOTAL) onFinished("color-match", score, 100, "Tebak Warna", ((System.currentTimeMillis() - gameStart) / 1000).toInt())
            else { round++; setup() }
        }
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize()) {
            GameHeader("Tebak Warna", score, round, TOTAL, onQuit)
            FeedbackOverlay(feedback)
            Column(
                Modifier.fillMaxSize().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Sentuh warna:", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Box(
                        Modifier.size(120.dp).shadow(8.dp, CircleShape).clip(CircleShape).background(target.color)
                    )
                    Text(target.name, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    options.chunked(2).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            row.forEach { opt ->
                                Box(
                                    Modifier.weight(1f).height(72.dp).clip(RoundedCornerShape(14.dp))
                                        .background(opt.color).clickable { onTap(opt) },
                                    contentAlignment = Alignment.Center
                                ) { Text(opt.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                            }
                        }
                    }
                }
            }
        }
        FeedbackOverlay(feedback)
    }
}
