package com.adrianramadhan.sensoryplayquest.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adrianramadhan.sensoryplayquest.data.GAMES
import com.adrianramadhan.sensoryplayquest.data.ProfileStore
import java.util.Calendar

@Composable
fun HomeScreen(profileStore: ProfileStore, onPlayGame: (String) -> Unit) {
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greeting = when {
        hour < 12 -> "Selamat pagi"
        hour < 17 -> "Selamat siang"
        else -> "Selamat malam"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            // Header card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "$greeting,",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp
                        )
                        Text(
                            text = "${profileStore.playerName}!",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFCD34D), modifier = Modifier.size(20.dp))
                            Text(
                                text = "${profileStore.totalScore}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            // Stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard("Dimainkan", "${profileStore.gamesPlayed}", Color(0xFF3B82F6), Modifier.weight(1f))
                StatCard("Streak", "${profileStore.streak} hari", Color(0xFFF97316), Modifier.weight(1f))
                StatCard("Terbaik", "${profileStore.highScores.values.sum()}", Color(0xFFFCD34D), Modifier.weight(1f))
            }
        }

        item {
            Text("Main Sekarang", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        }

        item {
            // Quick play grid - 2 columns
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GAMES.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { game ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(game.cardColor)
                                    .clickable { onPlayGame(game.id) }
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(text = gameEmoji(game.id), fontSize = 28.sp)
                                    Text(
                                        text = game.name,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        if (profileStore.recentScores.isNotEmpty()) {
            item {
                Text("Skor Terakhir", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        profileStore.recentScores.take(3).forEachIndexed { i, score ->
                            val game = GAMES.find { it.id == score.gameId }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
                                        .background((game?.cardColor ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) { Text(gameEmoji(score.gameId), fontSize = 20.sp) }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(score.gameName, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        "${score.score}/${score.maxScore} poin",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (i < profileStore.recentScores.take(3).size - 1)
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = color)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

fun gameEmoji(id: String) = when(id) {
    "color-match"    -> "\uD83C\uDFA8"
    "number-touch"   -> "\uD83D\uDD22"
    "shape-finder"   -> "\uD83D\uDD37"
    "memory-cards"   -> "\uD83E\uDDE0"
    "voice-match"    -> "\uD83C\uDFA4"
    "count-objects"  -> "\uD83D\uDCCA"
    "true-false"     -> "✅"
    "reaction-speed" -> "⚡"
    "word-category"  -> "\uD83D\uDCDA"
    "color-pattern"  -> "\uD83C\uDF08"
    else -> "\uD83C\uDFAE"
}
