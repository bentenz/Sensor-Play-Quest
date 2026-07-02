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

private data class CategoryQuestion(val word: String, val correct: String, val options: List<String>)
private val CAT_QUESTIONS = listOf(
    CategoryQuestion("Merah", "Warna", listOf("Warna","Hewan","Angka","Buah")),
    CategoryQuestion("Kucing", "Hewan", listOf("Warna","Hewan","Kendaraan","Makanan")),
    CategoryQuestion("Lima", "Angka", listOf("Angka","Buah","Hewan","Warna")),
    CategoryQuestion("Apel", "Buah", listOf("Warna","Kendaraan","Buah","Angka")),
    CategoryQuestion("Mobil", "Kendaraan", listOf("Kendaraan","Hewan","Buah","Angka")),
    CategoryQuestion("Biru", "Warna", listOf("Makanan","Warna","Hewan","Angka")),
    CategoryQuestion("Anjing", "Hewan", listOf("Angka","Buah","Hewan","Kendaraan")),
    CategoryQuestion("Sepeda", "Kendaraan", listOf("Kendaraan","Warna","Buah","Hewan")),
    CategoryQuestion("Nanas", "Buah", listOf("Buah","Angka","Kendaraan","Warna")),
    CategoryQuestion("Delapan", "Angka", listOf("Warna","Angka","Makanan","Hewan")),
    CategoryQuestion("Hijau", "Warna", listOf("Angka","Warna","Kendaraan","Buah")),
    CategoryQuestion("Pisang", "Buah", listOf("Hewan","Kendaraan","Buah","Angka")),
    CategoryQuestion("Pesawat", "Kendaraan", listOf("Buah","Kendaraan","Angka","Hewan")),
    CategoryQuestion("Tiga", "Angka", listOf("Hewan","Buah","Kendaraan","Angka")),
    CategoryQuestion("Ikan", "Hewan", listOf("Warna","Hewan","Angka","Kendaraan")),
)

private val CAT_COLORS = mapOf(
    "Warna" to Color(0xFFEF4444),
    "Hewan" to Color(0xFF10B981),
    "Angka" to Color(0xFF3B82F6),
    "Buah" to Color(0xFFF59E0B),
    "Kendaraan" to Color(0xFF8B5CF6),
    "Makanan" to Color(0xFFF97316),
)

@Composable
fun WordCategoryGame(onFinished: OnFinished, onQuit: () -> Unit, profile: ProfileStore, tts: TtsHelper) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val TOTAL = 10; val gameStart = remember { System.currentTimeMillis() }
    val pool = remember { CAT_QUESTIONS.shuffled().take(TOTAL) }
    var round by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf(FeedbackState.None) }
    var locked by remember { mutableStateOf(false) }
    val current = pool.getOrNull(round) ?: pool.last()

    LaunchedEffect(round) {
        feedback = FeedbackState.None; locked = false
        if (profile.soundEnabled) tts.speak("${current.word} — termasuk kategori apa?")
    }

    fun onAnswer(cat: String) {
        if (locked) return; locked = true
        val correct = cat == current.correct
        val newScore = score + if (correct) 10 else 0
        score = newScore
        if (correct) { vibrate(ctx, true); feedback = FeedbackState.Correct }
        else { vibrate(ctx, false); feedback = FeedbackState.Wrong }
        scope.launch {
            delay(800)
            val nr = round + 1
            if (nr >= TOTAL) onFinished("word-category", newScore, 100, "Pilih Kategori", ((System.currentTimeMillis() - gameStart) / 1000).toInt())
            else round = nr
        }
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize()) {
            GameHeader("Pilih Kategori", score, round + 1, TOTAL, onQuit)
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
                    Column(
                        Modifier.padding(28.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Kata:", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(current.word, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
                        Text("masuk kategori apa?", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    current.options.chunked(2).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { cat ->
                                val catColor = CAT_COLORS[cat] ?: MaterialTheme.colorScheme.primary
                                val isCorrect = feedback != FeedbackState.None && cat == current.correct
                                Box(
                                    Modifier.weight(1f).height(68.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isCorrect) catColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface)
                                        .border(if (isCorrect) 2.dp else 1.5.dp, if (isCorrect) catColor else MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                                        .clickable(enabled = !locked) { onAnswer(cat) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(cat, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (isCorrect) catColor else MaterialTheme.colorScheme.onSurface)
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
