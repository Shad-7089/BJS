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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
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
    modifier: Modifier = Modifier, maxLines: Int = Int.MAX_VALUE, align: TextAlign? = null
) {
    Text(
        text, modifier = modifier, color = color, fontSize = size.sp, fontWeight = weight,
        maxLines = maxLines, overflow = TextOverflow.Ellipsis, textAlign = align, lineHeight = (size * 1.25f).sp
    )
}

@Composable
fun Sky(content: @Composable BoxScope.() -> Unit) {
    val p = LocalPal.current
    Box(
        Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(p.bg1, p.bg2, p.bg3), start = Offset(0f, 0f), end = Offset(900f, 2400f))
        )
    ) {
        Box(
            Modifier.align(Alignment.TopEnd).offset(x = 90.dp, y = (-80).dp).size(300.dp)
                .blur(90.dp, BlurredEdgeTreatment.Unbounded).background(p.blob1.copy(alpha = p.blobo), CircleShape)
        )
        Box(
            Modifier.align(Alignment.BottomStart).offset(x = (-120).dp, y = (-40).dp).size(340.dp)
                .blur(90.dp, BlurredEdgeTreatment.Unbounded).background(p.blob2.copy(alpha = p.blobo), CircleShape)
        )
        content()
    }
}

@Composable
fun Glass(
    modifier: Modifier = Modifier, radius: Dp = 28.dp, tint: Color? = null, pad: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalPal.current
    val shape = RoundedCornerShape(radius)
    var m = modifier.fillMaxWidth().clip(shape)
        .background(Brush.verticalGradient(listOf(p.glassHi, p.glass)))
    if (tint != null) m = m.background(Brush.linearGradient(listOf(tint.copy(alpha = 0.18f), Color.Transparent)))
    Column(
        m.border(1.dp, p.line, shape).padding(pad),
        verticalArrangement = Arrangement.spacedBy(14.dp), content = content
    )
}

@Composable
fun Label(text: String) {
    T(text.uppercase(), 12, FontWeight.Bold, LocalPal.current.muted, Modifier.padding(start = 4.dp, top = 6.dp))
}

@Composable
fun Pill(text: String) {
    val p = LocalPal.current
    Box(Modifier.clip(CircleShape).background(p.track).padding(horizontal = 12.dp, vertical = 6.dp)) {
        T(text, 13, FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
fun Glyph(subject: String, size: Dp) {
    val p = LocalPal.current
    val g = p.subj(subject)
    Box(
        Modifier.size(size).clip(RoundedCornerShape(size * 0.34f)).background(g.copy(alpha = 0.18f))
            .border(1.dp, g.copy(alpha = 0.35f), RoundedCornerShape(size * 0.34f)),
        contentAlignment = Alignment.Center
    ) { T(GLYPH.getValue(subject), (size.value * 0.42f).toInt(), FontWeight.Bold, g) }
}

@Composable
fun Ring(
    frac: Float, size: Dp, stroke: Dp, color: Color, modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalPal.current
    val f by animateFloatAsStateCompat(frac.coerceIn(0f, 1f))
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = stroke.toPx()
            val d = this.size.minDimension - s
            val tl = Offset(s / 2, s / 2)
            drawArc(p.track, 0f, 360f, false, tl, Size(d, d), style = Stroke(s))
            if (f > 0.004f) drawArc(color, -90f, 360f * f, false, tl, Size(d, d), style = Stroke(s, cap = StrokeCap.Round))
        }
        content()
    }
}

@Composable
fun animateFloatAsStateCompat(target: Float): State<Float> =
    androidx.compose.animation.core.animateFloatAsState(target, label = "f")

@Composable
fun Bar(frac: Float, color: Color, modifier: Modifier = Modifier, height: Dp = 8.dp) {
    val p = LocalPal.current
    Box(modifier.fillMaxWidth().height(height).clip(CircleShape).background(p.track)) {
        Box(Modifier.fillMaxWidth(frac.coerceIn(0f, 1f)).fillMaxHeight().background(color, CircleShape))
    }
}

@Composable
fun Seg(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val p = LocalPal.current
    Row(modifier.clip(CircleShape).background(p.track).padding(3.dp)) {
        options.forEachIndexed { i, o ->
            val sel = i == selected
            var m = Modifier.weight(1f).height(38.dp).clip(CircleShape)
            if (sel) m = m.background(p.glassHi).border(1.dp, p.line, CircleShape)
            Box(m.clickable { onSelect(i) }, contentAlignment = Alignment.Center) {
                T(o, 14, FontWeight.SemiBold, if (sel) p.ink else p.muted)
            }
        }
    }
}

fun accentBrush(p: Pal) = Brush.linearGradient(listOf(p.accent, p.accent2))

@Composable
fun RoundBtn(icon: String, primary: Boolean = false, active: Boolean = false, desc: String = "", onClick: () -> Unit) {
    val p = LocalPal.current
    val hi = primary || active
    var m = Modifier.size(46.dp).clip(CircleShape)
    m = if (hi) m.background(accentBrush(p)) else m.background(p.glassHi).border(1.dp, p.line, CircleShape)
    Box(m.clickable(onClickLabel = desc) { onClick() }, contentAlignment = Alignment.Center) {
        Ic(icon, 22.dp, if (hi) p.accentInk else p.ink)
    }
}

@Composable
fun GradBtn(text: String, icon: String?, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalPal.current
    Row(
        modifier.height(48.dp).clip(RoundedCornerShape(24.dp)).background(accentBrush(p)).clickable { onClick() },
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) { Ic(icon, 22.dp, p.accentInk); Spacer(Modifier.width(8.dp)) }
        T(text, 16, FontWeight.Bold, p.accentInk)
    }
}

@Composable
fun SoftBtn(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalPal.current
    Box(
        modifier.height(46.dp).clip(RoundedCornerShape(23.dp)).background(p.glassHi).border(1.dp, p.line, RoundedCornerShape(23.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) { T(text, 14, FontWeight.SemiBold) }
}

@Composable
fun NumField(value: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier) {
    val p = LocalPal.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        T(label, 12, color = p.muted)
        BasicTextField(
            value, { onChange(it.filter { c -> c.isDigit() }.take(3)) }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(color = p.ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
            cursorBrush = SolidColor(p.accent),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(p.track).padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@Composable
fun Expand(title: String, icon: String, content: @Composable ColumnScope.() -> Unit) {
    val p = LocalPal.current
    var open by remember { mutableStateOf(false) }
    Glass {
        Row(Modifier.fillMaxWidth().clickable { open = !open }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Ic(icon, 20.dp, p.muted)
            T(title, 16, FontWeight.SemiBold)
        }
        if (open) content()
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
            val a = Path().apply { addOval(Rect(o(12f, 12f), 8 * u)) }
            val b = Path().apply { addOval(Rect(o(16.5f, 9f), 7 * u)) }
            val r = Path.combine(PathOperation.Difference, a, b)
            drawPath(r, color)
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
