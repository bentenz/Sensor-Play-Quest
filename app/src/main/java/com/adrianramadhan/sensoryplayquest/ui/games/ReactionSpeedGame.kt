package com.adrianramadhan.sensoryplayquest.ui.games

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adrianramadhan.sensoryplayquest.data.ProfileStore
import com.adrianramadhan.sensoryplayquest.ui.screens.OnFinished
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private enum class ReactionPhase { WAIT, GO, TAPPED, TOO_EARLY }

@Composable
fun ReactionSpeedGame(onFinished: OnFinished, onQuit: () -> Unit, profile: ProfileStore) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val TOTAL = 6; val gameStart = remember { System.currentTimeMillis() }
    var round by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var phase by remember { mutableStateOf(ReactionPhase.WAIT) }
    var reactionTimes by remember { mutableStateOf(listOf<Long>()) }
    var goTime by remember { mutableLongStateOf(0L) }
    var lastReaction by remember { mutableLongStateOf(0L) }
    var msg by remember { mutableStateOf("Bersiap...") }

    val circleColor by animateColorAsState(
        targetValue = when (phase) {
            ReactionPhase.WAIT -> Color(0xFFEF4444)
            ReactionPhase.GO -> Color(0xFF10B981)
            ReactionPhase.TAPPED -> Color(0xFF3B82F6)
            ReactionPhase.TOO_EARLY -> Color(0xFFF97316)
        },
        animationSpec = tween(200),
        label = "circle"
    )

    fun startRound() {
        phase = ReactionPhase.WAIT; msg = "Tunggu warna HIJAU..."
        scope.launch {
            delay((1500L + Random.nextLong(2500L)))
            if (phase == ReactionPhase.WAIT) {
                phase = ReactionPhase.GO; goTime = System.currentTimeMillis(); msg = "SENTUH SEKARANG!"
                delay(2000L)
                if (phase == ReactionPhase.GO) {
                    vibrate(ctx, false)
                    phase = ReactionPhase.TOO_EARLY; msg = "Terlalu lambat!"
                    delay(1200L)
                    if (round >= TOTAL) {
                        val avgMs = if (reactionTimes.isEmpty()) 0L else reactionTimes.average().toLong()
                        val s = maxOf(0, 100 - (avgMs / 20).toInt())
                        onFinished("reaction-speed", s, 100, "Reaksi Cepat", ((System.currentTimeMillis() - gameStart) / 1000).toInt())
                    } else { round++; startRound() }
                }
            }
        }
    }

    LaunchedEffect(Unit) { startRound() }

    fun onTap() {
        when (phase) {
            ReactionPhase.WAIT -> {
                vibrate(ctx, false)
                phase = ReactionPhase.TOO_EARLY; msg = "Terlalu cepat! Tunggu hijau!"
                scope.launch {
                    delay(1200L)
                    if (round >= TOTAL) onFinished("reaction-speed", maxOf(0, score - 10), 100, "Reaksi Cepat", ((System.currentTimeMillis() - gameStart) / 1000).toInt())
                    else { round++; startRound() }
                }
            }
            ReactionPhase.GO -> {
                val rt = System.currentTimeMillis() - goTime
                lastReaction = rt
                reactionTimes = reactionTimes + rt
                val pts = maxOf(2, 20 - (rt / 100).toInt())
                score += pts; vibrate(ctx, true)
                phase = ReactionPhase.TAPPED; msg = "${rt}ms - +${pts} poin!"
                scope.launch {
                    delay(1200L)
                    if (round >= TOTAL) {
                        onFinished("reaction-speed", score, 100, "Reaksi Cepat", ((System.currentTimeMillis() - gameStart) / 1000).toInt())
                    } else { round++; startRound() }
                }
            }
            else -> {}
        }
    }

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).clickable { onTap() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameHeader("Reaksi Cepat", score, round, TOTAL, onQuit)
        Column(
            Modifier.fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(
                msg,
                fontSize = 22.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground
            )
            Box(
                Modifier.size(200.dp).clip(CircleShape).background(circleColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    when (phase) {
                        ReactionPhase.WAIT -> "Tunggu..."
                        ReactionPhase.GO -> "SENTUH!"
                        ReactionPhase.TAPPED -> if (lastReaction > 0) "${lastReaction}ms" else "Bagus!"
                        ReactionPhase.TOO_EARLY -> "Ops!"
                    },
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (reactionTimes.isNotEmpty()) {
                    Text("Rata-rata: ${reactionTimes.average().toLong()}ms", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Terbaik: ${reactionTimes.min()}ms", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                }
                Text("Sentuh layar kapan saja!", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
