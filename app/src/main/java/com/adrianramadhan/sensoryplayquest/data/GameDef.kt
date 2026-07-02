package com.adrianramadhan.sensoryplayquest.data

import androidx.compose.ui.graphics.Color

data class GameDef(
    val id: String,
    val name: String,
    val description: String,
    val iconName: String,
    val difficulty: String,
    val category: String,
    val maxScore: Int,
    val cardColor: Color
)

val GAMES = listOf(
    GameDef("color-match",    "Tebak Warna",      "Sentuh warna yang cocok!",                    "palette",        "Mudah",  "warna",   100, Color(0xFFF472B6)),
    GameDef("number-touch",   "Sentuh Angka",     "Sentuh angka 1 hingga 9 berurutan!",           "123",            "Mudah",  "angka",   100, Color(0xFF60A5FA)),
    GameDef("shape-finder",   "Cari Bentuk",      "Temukan bentuk yang benar!",                   "shapes",         "Mudah",  "bentuk",  100, Color(0xFF34D399)),
    GameDef("memory-cards",   "Kartu Memori",     "Temukan semua pasangan kartu!",                "grid_view",      "Sedang", "memori",  120, Color(0xFFA78BFA)),
    GameDef("voice-match",    "Tirukan Kata",     "Dengarkan dan pilih kata yang tepat!",         "mic",            "Mudah",  "suara",   100, Color(0xFFF59E0B)),
    GameDef("count-objects",  "Hitung Benda",     "Hitung jumlah benda di layar!",                "apps",           "Mudah",  "angka",   100, Color(0xFF06B6D4)),
    GameDef("true-false",     "Benar atau Salah", "Tentukan apakah pernyataan benar atau salah!", "check_circle",   "Mudah",  "logika",  100, Color(0xFF10B981)),
    GameDef("reaction-speed", "Reaksi Cepat",     "Sentuh lingkaran saat berubah warna!",         "bolt",           "Mudah",  "refleks", 100, Color(0xFFEF4444)),
    GameDef("word-category",  "Pilih Kategori",   "Tentukan kategori dari kata yang ditampilkan!","list",           "Sedang", "bahasa",  100, Color(0xFF8B5CF6)),
    GameDef("color-pattern",  "Pola Warna",       "Temukan warna berikutnya dalam pola!",         "filter",         "Sulit",  "logika",  100, Color(0xFFF97316)),
)
