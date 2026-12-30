package com.shad.bjsstudy

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

class PalDef(val name: String, val l: List<String>, val d: List<String>)
class Frost(val l: Float, val d: Float)

// order: bg1,bg2,bg3, blob1,blob2, accent,accent2, accentInk, math,bangla,english
val PALS: LinkedHashMap<String, PalDef> = linkedMapOf(
    "mist" to PalDef("Mist",
        listOf("#e9f1f4", "#e4eaf2", "#e3f0ec", "#b9dcd8", "#bccbe8", "#8fbfc4", "#93aed2", "#17333a", "#5f7fb8", "#5d9b86", "#b98f58"),
        listOf("#17232a", "#1a2233", "#172a27", "#3f8a8a", "#4a5f9a", "#8cc4c8", "#92b0d8", "#10282c", "#9db4e0", "#8fc7ae", "#d8b886")),
    "dusk" to PalDef("Dusk",
        listOf("#f5eee8", "#ece6ef", "#e5ece7", "#ecc9b6", "#cfc6e2", "#d9ac98", "#cfa3ae", "#3a2528", "#6f86b8", "#6e9e86", "#be9560"),
        listOf("#211c2b", "#1b2630", "#272220", "#a9745e", "#5f5690", "#dcb09d", "#cda4b0", "#2e1f22", "#9eb0d6", "#94c2a9", "#d9b886")),
    "sage" to PalDef("Sage",
        listOf("#eef0e6", "#e6eddf", "#e4ede8", "#cfdcb2", "#b9d6c8", "#a3b886", "#86b3a0", "#223025", "#6d84b0", "#5c9a6c", "#bb9660"),
        listOf("#1c221a", "#1a2620", "#222419", "#5f7d43", "#3f7a66", "#b4c99a", "#92c2ae", "#1d2a1a", "#a3b4dc", "#98cc9e", "#dcb98a")),
    "rose" to PalDef("Rose",
        listOf("#f6e9e9", "#f1e4ec", "#f4ece4", "#efc3c9", "#dcc7e6", "#e0a7b0", "#d6a8c4", "#3b2127", "#7f86c0", "#6fa58f", "#c8935d"),
        listOf("#2a1b22", "#271a2c", "#2b2019", "#a35565", "#7a5a9c", "#e6b1ba", "#d6aecb", "#33191f", "#aab0e0", "#98cdb4", "#e0b88a")),
    "lavender" to PalDef("Lavender",
        listOf("#eeeaf6", "#e6e6f4", "#e8eef2", "#cfc4ec", "#b8c7ea", "#a99bd6", "#93a6d8", "#1f1b3a", "#6a7bc4", "#5f9e8f", "#b8935f"),
        listOf("#1b1830", "#181d33", "#201c2b", "#5b4aa5", "#3f5aa0", "#b9acea", "#9fb2ea", "#1a1633", "#a3b2ec", "#92cab9", "#dcb98a")),
    "honey" to PalDef("Honey",
        listOf("#f7efdf", "#f4e8dc", "#eef0df", "#f0d49c", "#e9c3a8", "#e2b66b", "#d9a07a", "#3a2610", "#6f84b4", "#66985f", "#b8812f"),
        listOf("#26201a", "#2a1f1d", "#232318", "#a8782f", "#9a5a45", "#e8c27d", "#dba98a", "#2e1e0b", "#a2b4dc", "#9acb86", "#e2bb7c"))
)
val FROSTS = mapOf("soft" to Frost(0.36f, 0.045f), "medium" to Frost(0.50f, 0.065f), "strong" to Frost(0.66f, 0.105f))
val ACCS = listOf("#8fbfc4", "#e0a7b0", "#a99bd6", "#a3b886", "#e2b66b", "#d9a07a")

fun hex(s: String): Color = Color(android.graphics.Color.parseColor(s))

class Pal(
    val dark: Boolean,
    val bg1: Color, val bg2: Color, val bg3: Color, val blob1: Color, val blob2: Color, val blobo: Float,
    val accent: Color, val accent2: Color, val accentInk: Color,
    val math: Color, val bangla: Color, val english: Color,
    val ink: Color, val muted: Color, val glass: Color, val glassHi: Color, val line: Color, val track: Color,
    val warn: Color, val warnBg: Color
) {
    fun subj(s: String): Color = when (s) { "Math" -> math; "Bangla" -> bangla; else -> english }
}

fun buildPal(palette: String, mode: String, accent: String, frost: String, systemDark: Boolean): Pal {
    val dark = mode == "dark" || (mode == "auto" && systemDark)
    val def = PALS[palette] ?: PALS.getValue("mist")
    val c = (if (dark) def.d else def.l).map { hex(it) }
    val f = FROSTS[frost] ?: FROSTS.getValue("medium")
    var acc = c[5]; var acc2 = c[6]; var ink = c[7]
    if (accent.isNotEmpty()) {
        acc = hex(accent); acc2 = lerp(acc, Color.White, 0.38f)
        ink = if (acc.luminance() > 0.35f) Color(0xFF26202A) else Color.White
    }
    val a = if (dark) f.d else f.l
    return Pal(
        dark, c[0], c[1], c[2], c[3], c[4], if (dark) 0.28f else 0.5f, acc, acc2, ink, c[8], c[9], c[10],
        if (dark) Color(0xFFECF0F3) else Color(0xFF2B3238), if (dark) Color(0xFF9BA6AE) else Color(0xFF6D7881),
        Color.White.copy(alpha = a), Color.White.copy(alpha = minOf(1f, a + 0.12f)),
        Color.White.copy(alpha = if (dark) 0.13f else 0.75f),
        if (dark) Color.White.copy(alpha = 0.10f) else Color(0xFF283C50).copy(alpha = 0.09f),
        if (dark) Color(0xFFE6CFA8) else Color(0xFF85613A),
        if (dark) Color(0xFFDCB478).copy(alpha = 0.14f) else Color(0xFFE7CDAA).copy(alpha = 0.45f)
    )
}

val LocalPal = staticCompositionLocalOf<Pal> { error("no palette") }
