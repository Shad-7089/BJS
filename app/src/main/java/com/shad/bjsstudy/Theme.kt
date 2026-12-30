package com.shad.bjsstudy

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

// order: bg, surface, surface2, ink, muted, math, bangla, english
class PalDef(val name: String, val dark: Boolean, val c: List<String>)

val PALS: LinkedHashMap<String, PalDef> = linkedMapOf(
    "night" to PalDef("Night", true, listOf("#121315", "#1C1D21", "#272830", "#F2F1EE", "#8D8D95", "#AAB8FF", "#A8E6B8", "#FFC9A0")),
    "paper" to PalDef("Paper", false, listOf("#F2EFE9", "#FFFFFF", "#E7E2D8", "#17171A", "#77736A", "#9FB0FF", "#8FDCAA", "#FFBE8A")),
    "ocean" to PalDef("Ocean", true, listOf("#0C1A20", "#12262E", "#1B343E", "#E8F3F5", "#7F9CA5", "#8FC2FF", "#7FE3C6", "#FFD28A")),
    "berry" to PalDef("Berry", true, listOf("#1A1020", "#251730", "#302040", "#F6EBFA", "#A08FB0", "#B9A7FF", "#8FE0C0", "#FF9FB4")),
    "forest" to PalDef("Forest", true, listOf("#0F1A14", "#16261D", "#1F3427", "#E9F3EC", "#86A392", "#A3C4FF", "#B8F07A", "#FFC56E")),
    "sand" to PalDef("Sand", false, listOf("#F7F0E4", "#FFFAF1", "#ECDFC9", "#2A2118", "#8A7A63", "#8AA0E8", "#7CC79A", "#F0A860"))
)

fun hex(s: String): Color = Color(android.graphics.Color.parseColor(s))

class Pal(
    val dark: Boolean, val bg: Color, val surface: Color, val surface2: Color, val ink: Color, val muted: Color,
    val math: Color, val bangla: Color, val english: Color
) {
    val onBlock = Color(0xFF15161A)
    fun subj(s: String): Color = when (s) { "Math" -> math; "Bangla" -> bangla; else -> english }
}

fun buildPal(key: String): Pal {
    val d = PALS[key] ?: PALS.getValue("night")
    val c = d.c.map { hex(it) }
    return Pal(d.dark, c[0], c[1], c[2], c[3], c[4], c[5], c[6], c[7])
}

fun fontOf(key: String): FontFamily = when (key) { "sans" -> FontFamily.SansSerif; "mono" -> FontFamily.Monospace; else -> FontFamily.Serif }

val LocalPal = staticCompositionLocalOf<Pal> { error("no palette") }
val LocalNumFont = staticCompositionLocalOf<FontFamily> { FontFamily.Serif }
