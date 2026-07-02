package com.adrianramadhan.sensoryplayquest.ui.games

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.adrianramadhan.sensoryplayquest.data.ProfileStore
import com.adrianramadhan.sensoryplayquest.ui.screens.OnFinished
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val CARD_COLORS = listOf(
    Color(0xFFEF4444), Color(0xFF3B82F6), Color(0xFFFBBF24),
    Color(0xFF10B981), Color(0xFF8B5CF6), Color(0xFFF97316)
)

private data class Card(val id: Int, val colorIdx: Int, var flipped: Boolean = false, var matched: Boolean = false)

@Composable
fun MemoryCardsGame(onFinished: OnFinished, onQuit: () -> Unit, profile: ProfileStore) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val gameStart = remember { System.currentTimeMillis() }

    var cards by remember {
        mutableStateOf(
            (0..5).flatMap { listOf(it, it) }.shuffled().mapIndexed { i, c -> Card(i, c) }
        )
    }
    var selected by remember { mutableStateOf(listOf<Int>()) }
    var matches by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var checking by remember { mutableStateOf(false) }

    fun onCardTap(idx: Int) {
        if (checking || cards[idx].matched || cards[idx].flipped || selected.size >= 2) return
        vibrate(ctx, true)
        cards = cards.mapIndexed { i, c -> if (i == idx) c.copy(flipped = true) else c }
        val newSel = selected + idx
        selected = newSel
        if (newSel.size == 2) {
            checking = true
            val (a, b) = newSel
            if (cards[a].colorIdx == cards[b].colorIdx) {
                val m = matches + 1
                val pts = score + 20
                vibrate(ctx, true)
                cards = cards.mapIndexed { i, c -> if (i == a || i == b) c.copy(matched = true) else c }
                matches = m; score = pts; selected = listOf(); checking = false
                if (m == 6) scope.launch {
                    delay(500)
                    onFinished("memory-cards", pts, 120, "Kartu Memori", ((System.currentTimeMillis() - gameStart) / 1000).toInt())
                }
            } else {
                vibrate(ctx, false)
                scope.launch {
                    delay(900)
                    cards = cards.mapIndexed { i, c -> if (i == a || i == b) c.copy(flipped = false) else c }
                    selected = listOf(); checking = false
                }
            }
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GameHeader("Kartu Memori", score, onQuit = onQuit)
        Surface(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface) {
            Text(
                "Pasangan: $matches / 6",
                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(cards.size) { idx ->
                val card = cards[idx]
                Box(
                    Modifier.aspectRatio(0.75f).clip(RoundedCornerShape(10.dp))
                        .background(
                            if (card.flipped || card.matched) CARD_COLORS[card.colorIdx]
                            else MaterialTheme.colorScheme.surface
                        )
                        .clickable { onCardTap(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    if (card.matched) Icon(Icons.Filled.Check, null, tint = Color.White)
                    else if (!card.flipped) Icon(Icons.Filled.QuestionMark, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
