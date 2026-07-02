package com.adrianramadhan.sensoryplayquest.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import kotlin.random.Random

private data class NumItem(val v: Int, val x: Float, val y: Float, var done: Boolean = false, var wrong: Boolean = false)

@Composable
fun NumberTouchGame(onFinished: OnFinished, onQuit: () -> Unit, profile: ProfileStore, tts: TtsHelper) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val gameStart = remember { System.currentTimeMillis() }

    var nums by remember {
        mutableStateOf((1..9).shuffled().mapIndexed { i, v ->
            NumItem(v, Random.nextFloat() * 0.7f, Random.nextFloat() * 0.65f)
        })
    }
    var next by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(100) }
    var elapsed by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (profile.soundEnabled) tts.speak("Sentuh angka satu sampai sembilan!")
        while (!done) {
            delay(500)
            elapsed++
            score = maxOf(0, 100 - elapsed * 1)
        }
    }

    fun onTap(v: Int) {
        if (done) return
        if (v == next) {
            vibrate(ctx, true)
            if (profile.soundEnabled) tts.speak("$v")
            nums = nums.map { if (it.v == v) it.copy(done = true) else it }
            if (next == 9) {
                done = true
                val finalScore = maxOf(10, 100 - elapsed)
                scope.launch {
                    delay(600)
                    onFinished("number-touch", finalScore, 100, "Sentuh Angka", elapsed)
                }
            } else next++
        } else {
            vibrate(ctx, false)
            nums = nums.map { if (it.v == v) it.copy(wrong = true) else it }
            score = maxOf(0, score - 10)
            scope.launch { delay(400); nums = nums.map { if (it.v == v) it.copy(wrong = false) else it } }
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GameHeader("Sentuh Angka", score, onQuit = onQuit)
        Surface(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
            Row(
                Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val mm = (elapsed / 60).toString().padStart(2, '0')
                val ss = (elapsed % 60).toString().padStart(2, '0')
                Text("$mm:$ss  |  Sentuh: $next", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val w = constraints.maxWidth.toFloat()
            val h = constraints.maxHeight.toFloat()
            nums.forEach { n ->
                Box(
                    Modifier
                        .offset((n.x * (w - 200)).dp / 3f, (n.y * (h - 200)).dp / 3f)
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                n.done -> Color(0xFF10B981).copy(alpha = 0.3f)
                                n.wrong -> Color(0xFFEF4444)
                                n.v == next -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.surface
                            }
                        )
                        .clickable { onTap(n.v) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "${n.v}",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            n.done -> Color(0xFF10B981)
                            n.wrong -> Color.White
                            n.v == next -> Color.White
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
        }
    }
}
