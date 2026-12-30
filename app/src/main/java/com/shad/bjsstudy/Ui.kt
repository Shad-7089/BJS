package com.shad.bjsstudy

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun T(
    text: String, size: Int = 14, weight: FontWeight = FontWeight.Normal, color: Color = LocalPal.current.ink,
    modifier: Modifier = Modifier, maxLines: Int = Int.MAX_VALUE, align: TextAlign? = null, spacing: Float = 0f
) {
    Text(
        text, modifier = modifier, color = color, fontSize = size.sp, fontWeight = weight,
        maxLines = maxLines, overflow = TextOverflow.Ellipsis, textAlign = align, lineHeight = (size * 1.25f).sp,
        letterSpacing = spacing.sp
    )
}

/** Big numerals in the chosen number font. */
@Composable
fun N(text: String, size: Int, color: Color = LocalPal.current.ink, modifier: Modifier = Modifier, family: FontFamily = LocalNumFont.current) {
    Text(
        text, modifier = modifier, color = color, fontSize = size.sp, fontWeight = FontWeight.Bold, fontFamily = family,
        maxLines = 1, lineHeight = (size * 1.05f).sp, letterSpacing = (-size * 0.02f).sp
    )
}

@Composable
fun Block(
    color: Color, modifier: Modifier = Modifier, fill: Boolean = true, radius: Dp = 28.dp, pad: Dp = 18.dp, gap: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    var m = modifier
    if (fill) m = m.fillMaxWidth()
    Column(m.clip(RoundedCornerShape(radius)).background(color).padding(pad), verticalArrangement = Arrangement.spacedBy(gap), content = content)
}

@Composable
fun Label(text: String, color: Color = LocalPal.current.muted) {
    T(text.uppercase(), 12, FontWeight.Bold, color, spacing = 1.2f)
}

@Composable
fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    val p = LocalPal.current
    Box(
        Modifier.clip(CircleShape).background(if (selected) p.ink else p.surface2).clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) { T(text, 14, FontWeight.SemiBold, if (selected) p.bg else p.ink, maxLines = 1) }
}

@Composable
fun Bar(frac: Float, fill: Color, track: Color, modifier: Modifier = Modifier, height: Dp = 8.dp) {
    Box(modifier.fillMaxWidth().height(height).clip(CircleShape).background(track)) {
        Box(Modifier.fillMaxWidth(frac.coerceIn(0f, 1f)).fillMaxHeight().background(fill, CircleShape))
    }
}

@Composable
fun DarkBtn(text: String, icon: String?, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalPal.current
    Row(
        modifier.height(52.dp).clip(CircleShape).background(p.onBlock).clickable { onClick() },
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) { Ic(icon, 20.dp, Color.White); Spacer(Modifier.width(8.dp)) }
        T(text, 16, FontWeight.Bold, Color.White)
    }
}

@Composable
fun InkBtn(text: String, modifier: Modifier = Modifier, outline: Boolean = false, onClick: () -> Unit) {
    val p = LocalPal.current
    var m = modifier.height(50.dp).clip(CircleShape)
    m = if (outline) m.background(p.surface2) else m.background(p.ink)
    Box(m.clickable { onClick() }, contentAlignment = Alignment.Center) {
        T(text, 15, FontWeight.Bold, if (outline) p.ink else p.bg, maxLines = 1)
    }
}

@Composable
fun CircleBtn(icon: String, bg: Color, fg: Color, desc: String = "", onClick: () -> Unit) {
    Box(Modifier.size(52.dp).clip(CircleShape).background(bg).clickable(onClickLabel = desc) { onClick() }, contentAlignment = Alignment.Center) {
        Ic(icon, 22.dp, fg)
    }
}

@Composable
fun NumField(value: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier, dark: Boolean = false) {
    val p = LocalPal.current
    val fg = if (dark) p.onBlock else p.ink
    val bg = if (dark) Color.Black.copy(alpha = 0.10f) else p.surface2
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        T(label, 12, color = fg.copy(alpha = 0.65f))
        BasicTextField(
            value, { onChange(it.filter { c -> c.isDigit() }.take(3)) }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(color = fg, fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
            cursorBrush = SolidColor(fg),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(bg).padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@Composable
fun Expand(title: String, icon: String, content: @Composable ColumnScope.() -> Unit) {
    val p = LocalPal.current
    var open by remember { mutableStateOf(false) }
    Block(p.surface) {
        Row(Modifier.fillMaxWidth().clickable { open = !open }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Ic(icon, 20.dp, p.muted)
            T(title, 16, FontWeight.SemiBold)
        }
        if (open) content()
    }
}

@Composable
fun Glyph(subject: String, size: Dp, onBlock: Boolean = false) {
    val p = LocalPal.current
    val g = p.subj(subject)
    val bg = if (onBlock) Color.Black.copy(alpha = 0.12f) else g.copy(alpha = 0.18f)
    val fg = if (onBlock) p.onBlock else g
    Box(Modifier.size(size).clip(RoundedCornerShape(size * 0.3f)).background(bg), contentAlignment = Alignment.Center) {
        T(GLYPH.getValue(subject), (size.value * 0.42f).toInt(), FontWeight.Bold, fg)
    }
}

@Composable
fun Ic(kind: String, size: Dp, color: Color) {
    Canvas(Modifier.size(size)) { drawIcon(kind, color) }
}

private fun DrawScope.drawIcon(kind: String, color: Color) {
    val u = size.minDimension / 24f
    val st = Stroke(width = 2.2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
    fun o(x: Float, y: Float) = Offset(x * u, y * u)
    when (kind) {
        "check" -> drawPath(Path().apply { moveTo(5 * u, 12.5f * u); lineTo(9.5f * u, 17 * u); lineTo(19 * u, 7.5f * u) }, color, style = st)
        "play" -> drawPath(Path().apply { moveTo(8 * u, 5 * u); lineTo(19 * u, 12 * u); lineTo(8 * u, 19 * u); close() }, color)
        "home" -> drawPath(Path().apply {
            moveTo(4 * u, 11 * u); lineTo(12 * u, 4 * u); lineTo(20 * u, 11 * u); lineTo(20 * u, 20 * u); lineTo(14 * u, 20 * u)
            lineTo(14 * u, 14 * u); lineTo(10 * u, 14 * u); lineTo(10 * u, 20 * u); lineTo(4 * u, 20 * u); close()
        }, color, style = st)
        "chart" -> {
            drawLine(color, o(4f, 20f), o(4f, 10f), st.width, StrokeCap.Round)
            drawLine(color, o(10f, 20f), o(10f, 4f), st.width, StrokeCap.Round)
            drawLine(color, o(16f, 20f), o(16f, 13f), st.width, StrokeCap.Round)
            drawLine(color, o(22f, 20f), o(2f, 20f), st.width, StrokeCap.Round)
        }
        "bell" -> {
            drawArc(color, 180f, 180f, false, o(6f, 3f), Size(12 * u, 12 * u), style = st)
            drawLine(color, o(6f, 9f), o(6f, 16f), st.width, StrokeCap.Round)
            drawLine(color, o(18f, 9f), o(18f, 16f), st.width, StrokeCap.Round)
            drawLine(color, o(4f, 16f), o(20f, 16f), st.width, StrokeCap.Round)
            drawArc(color, 0f, 180f, false, o(10f, 18f), Size(4 * u, 4 * u), style = st)
        }
        "palette" -> {
            drawCircle(color, 9 * u, o(12f, 12f), style = st)
            drawArc(color, 90f, 180f, true, o(3f, 3f), Size(18 * u, 18 * u))
        }
        "sliders" -> {
            drawLine(color, o(4f, 7f), o(14f, 7f), st.width, StrokeCap.Round)
            drawLine(color, o(18f, 7f), o(20f, 7f), st.width, StrokeCap.Round)
            drawLine(color, o(4f, 17f), o(6f, 17f), st.width, StrokeCap.Round)
            drawLine(color, o(10f, 17f), o(20f, 17f), st.width, StrokeCap.Round)
            drawCircle(color, 2 * u, o(16f, 7f), style = st)
            drawCircle(color, 2 * u, o(8f, 17f), style = st)
        }
        "moon" -> {
            val a = Path().apply { addOval(androidx.compose.ui.geometry.Rect(o(12f, 12f), 8 * u)) }
            val b = Path().apply { addOval(androidx.compose.ui.geometry.Rect(o(16.5f, 9f), 7 * u)) }
            drawPath(Path.combine(PathOperation.Difference, a, b), color)
        }
        "plus" -> {
            drawLine(color, o(12f, 5f), o(12f, 19f), st.width, StrokeCap.Round)
            drawLine(color, o(5f, 12f), o(19f, 12f), st.width, StrokeCap.Round)
        }
        "list" -> {
            drawLine(color, o(8f, 6f), o(20f, 6f), st.width, StrokeCap.Round)
            drawLine(color, o(8f, 12f), o(20f, 12f), st.width, StrokeCap.Round)
            drawLine(color, o(8f, 18f), o(20f, 18f), st.width, StrokeCap.Round)
            drawCircle(color, 1.2f * u, o(4f, 6f))
            drawCircle(color, 1.2f * u, o(4f, 12f))
            drawCircle(color, 1.2f * u, o(4f, 18f))
        }
    }
}
