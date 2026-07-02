package com.adrianramadhan.sensoryplayquest.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

private data class PatternColor(val name: String, val color: Color)
private val PAT_COLORS = listOf(
    PatternColor("Merah", Color(0xFFEF4444)),
    PatternColor("Biru", Color(0xFF3B82F6)),
    PatternColor("Kuning", Color(0xFFFBBF24)),
    PatternColor("Hijau", Color(0xFF10B981)),
    PatternColor("Ungu", Color(0xFF8B5CF6)),
)

private fun generatePattern(): Pair<List<PatternColor>, PatternColor> {
    val c1 = PAT_COLORS.random()
    val c2 = PAT_COLORS.filter { it.name != c1.name }.random()
    val patterns = listOf(
        listOf(c1, c2, c1, c2) to c1,
        listOf(c1, c1, c2, c1, c1) to c2,
        listOf(c1, c2, c2, c1, c2, c2) to c1,
    )
    val (seq, next) = patterns.random()
    return seq to next
}

@Composable
fun ColorPatternGame(onFinished: OnFinished, onQuit: () -> Unit, profile: ProfileStore, tts: TtsHelper) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val TOTAL = 8; val gameStart = remember { System.currentTimeMillis() }
    var round by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var pattern by remember { mutableStateOf(listOf<PatternColor>()) }
    var answer by remember { mutableStateOf(PAT_COLORS[0]) }
    var options by remember { mutableStateOf(listOf<PatternColor>()) }
    var feedback by remember { mutableStateOf(FeedbackState.None) }
    var locked by remember { mutableStateOf(false) }

    fun setup() {
        val (pat, ans) = generatePattern()
        pattern = pat; answer = ans
        val others = PAT_COLORS.filter { it.name != ans.name }.shuffled().take(3)
        options = (listOf(ans) + others).shuffled()
        feedback = FeedbackState.None; locked = false
        if (profile.soundEnabled) tts.speak("Warna apa berikutnya?")
    }
    LaunchedEffect(Unit) { setup() }

    fun onAnswer(c: PatternColor) {
        if (locked) return; locked = true
        val correct = c.name == answer.name
        if (correct) { score += 10; vibrate(ctx, true); feedback = FeedbackState.Correct }
        else { vibrate(ctx, false); feedback = FeedbackState.Wrong }
        scope.launch {
            delay(800)
            if (round >= TOTAL) onFinished("color-pattern", score, 80, "Pola Warna", ((System.currentTimeMillis() - gameStart) / 1000).toInt())
            else { round++; setup() }
        }
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize()) {
            GameHeader("Pola Warna", score, round, TOTAL, onQuit)
            Column(
                Modifier.fillMaxSize().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Warna apa yang berikutnya?", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    // Pattern display
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        pattern.forEach { pc ->
                            Box(
                                Modifier.size(48.dp).clip(CircleShape).background(pc.color),
                                contentAlignment = Alignment.Center
                            ) {}
                        }
                        Box(
                            Modifier.size(52.dp).clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.QuestionMark, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    options.chunked(2).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { opt ->
                                Box(
                                    Modifier.weight(1f).height(80.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(opt.color)
                                        .clickable { onAnswer(opt) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(opt.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        FeedbackOverlay(feedback)
    }
}
