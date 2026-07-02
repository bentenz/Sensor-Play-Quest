package com.adrianramadhan.sensoryplayquest.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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

private data class WordItem(val word: String, val category: String)
private val WORD_POOL = listOf(
    WordItem("Merah","Warna"), WordItem("Biru","Warna"), WordItem("Kuning","Warna"),
    WordItem("Hijau","Warna"), WordItem("Ungu","Warna"),
    WordItem("Lingkaran","Bentuk"), WordItem("Kotak","Bentuk"), WordItem("Bintang","Bentuk"),
    WordItem("Satu","Angka"), WordItem("Dua","Angka"), WordItem("Tiga","Angka"),
    WordItem("Empat","Angka"), WordItem("Lima","Angka"),
    WordItem("Kucing","Hewan"), WordItem("Anjing","Hewan"), WordItem("Burung","Hewan"),
    WordItem("Ikan","Hewan"), WordItem("Kuda","Hewan"),
)

@Composable
fun VoiceMatchGame(onFinished: OnFinished, onQuit: () -> Unit, profile: ProfileStore, tts: TtsHelper) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val TOTAL = 10; val gameStart = remember { System.currentTimeMillis() }
    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var target by remember { mutableStateOf<WordItem?>(null) }
    var options by remember { mutableStateOf(listOf<WordItem>()) }
    var phase by remember { mutableStateOf("speaking") } // speaking | answering | feedback
    var feedback by remember { mutableStateOf(FeedbackState.None) }

    fun setup(currentScore: Int, currentRound: Int) {
        val tgt = WORD_POOL.random()
        val distractors = WORD_POOL.filter { it.word != tgt.word }.shuffled().take(3)
        target = tgt; options = (listOf(tgt) + distractors).shuffled()
        phase = "speaking"; feedback = FeedbackState.None
        if (profile.soundEnabled) tts.speak(tgt.word) { phase = "answering" }
        else phase = "answering"
    }
    LaunchedEffect(Unit) { setup(0, 0) }

    fun onAnswer(opt: WordItem) {
        if (phase != "answering" || target == null) return
        phase = "feedback"
        val correct = opt.word == target!!.word
        val newScore = score + if (correct) 10 else 0
        score = newScore
        if (correct) { vibrate(ctx, true); feedback = FeedbackState.Correct }
        else { vibrate(ctx, false); feedback = FeedbackState.Wrong }
        scope.launch {
            delay(800)
            val nr = round + 1
            if (nr >= TOTAL) onFinished("voice-match", newScore, 100, "Tirukan Kata", ((System.currentTimeMillis() - gameStart) / 1000).toInt())
            else { round = nr; setup(newScore, nr) }
        }
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize()) {
            GameHeader("Tirukan Kata", score, round + 1, TOTAL, onQuit)
            Column(
                Modifier.fillMaxSize().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        if (phase == "speaking") "Dengarkan baik-baik..." else "Kata apa yang diucapkan?",
                        style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Box(
                        Modifier.size(100.dp).clip(CircleShape)
                            .background(if (phase == "speaking") MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface)
                            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                            .clickable {
                                if (target != null) { phase = "speaking"; tts.speak(target!!.word) { phase = "answering" } }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (phase == "speaking") Icons.Filled.VolumeUp else Icons.Filled.Refresh,
                            contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(46.dp)
                        )
                    }
                    target?.let {
                        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                            Text(it.category, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    options.chunked(2).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { opt ->
                                val isAnswer = phase == "feedback" && opt.word == target?.word
                                Box(
                                    Modifier.weight(1f).height(68.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isAnswer) Color(0xFF10B981).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface)
                                        .border(if (isAnswer) 2.dp else 1.5.dp, if (isAnswer) Color(0xFF10B981) else MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                                        .clickable(enabled = phase == "answering") { onAnswer(opt) },
                                    contentAlignment = Alignment.Center
                                ) { Text(opt.word, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) }
                            }
                        }
                    }
                }
            }
        }
        FeedbackOverlay(feedback)
    }
}
