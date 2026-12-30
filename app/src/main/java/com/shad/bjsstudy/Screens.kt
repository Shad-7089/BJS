package com.shad.bjsstudy

import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.util.Locale

private fun fmtTime(m: Int): String = String.format(Locale.US, "%d:%02d %s", ((m / 60 + 11) % 12) + 1, m % 60, if (m / 60 < 12) "AM" else "PM")
private fun hm(m: Int): String = if (m >= 60) "${m / 60}h ${"%02d".format(m % 60)}m" else "${m}m"
private fun dateLine(): String = LocalDate.now().let {
    "${it.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault())} ${it.dayOfMonth} ${it.month.getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault())}"
}

private fun subjFrac(t: Totals, s: String): Float {
    val bs = BOOKS.filter { it.subj == s }
    return bs.sumOf { t.done.getValue(it.id) }.toFloat() / bs.sumOf { it.pages }
}

@Composable
fun Page(title: String, content: @Composable ColumnScope.() -> Unit) {
    val p = LocalPal.current
    Column(
        Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.padding(horizontal = 4.dp, vertical = 6.dp)) {
            T(dateLine().uppercase(), 12, FontWeight.Bold, p.muted, spacing = 1.2f)
            T(title, 32, FontWeight.Bold)
        }
        content()
    }
}

@Composable
fun Banner(text: String) {
    val p = LocalPal.current
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(p.surface2).padding(14.dp, 12.dp)) { T(text, 14, FontWeight.Medium) }
}

@Composable
fun LogRow(l: LogE, store: Store) {
    val p = LocalPal.current
    val b = bookById(l.b) ?: return
    val d = LocalDate.parse(l.d)
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Glyph(b.subj, 42.dp)
        Column(Modifier.weight(1f)) {
            T("pp. ${l.f}–${l.t} · ${b.name}", 14, FontWeight.SemiBold, maxLines = 1)
            T("${d.dayOfMonth} ${d.month.getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault())} · ${hm(l.m)}", 12, color = p.muted)
        }
        Box(Modifier.clip(CircleShape).clickable { store.removeLog(l.id) }.padding(horizontal = 10.dp, vertical = 6.dp)) { T("Remove", 13, color = p.muted) }
    }
}

@Composable
fun Hero(plan: Plan, store: Store) {
    val p = LocalPal.current
    val ink = p.onBlock
    val b = bookById(plan.book)!!
    var open by remember(plan) { mutableStateOf(false) }
    var toS by remember(plan) { mutableStateOf(plan.to.toString()) }
    var minS by remember(plan) { mutableStateOf(plan.minutes.toString()) }
    fun toVal() = (toS.toIntOrNull() ?: plan.to).coerceIn(plan.from, b.pages)
    val range = if (plan.pages == 1) "${plan.from}" else "${plan.from}–${plan.to}"
    Block(p.subj(plan.subject), pad = 22.dp, gap = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Glyph(plan.subject, 48.dp, true)
            Column(Modifier.weight(1f)) {
                T(plan.subject.uppercase(), 12, FontWeight.Bold, ink.copy(alpha = 0.65f), spacing = 1.2f)
                T(if (plan.label.isNotEmpty()) plan.label else b.name, 14, FontWeight.SemiBold, ink, maxLines = 1)
            }
            Box(Modifier.clip(CircleShape).background(Color.Black.copy(alpha = 0.12f)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                T("~${plan.minutes} min", 13, FontWeight.Bold, ink, maxLines = 1)
            }
        }
        Row(verticalAlignment = Alignment.Bottom) {
            N(range, if (range.length > 5) 58 else 80, ink)
            Spacer(Modifier.width(8.dp))
            T(if (plan.pages == 1) "page" else "pages", 16, FontWeight.SemiBold, ink.copy(alpha = 0.65f), Modifier.padding(bottom = 10.dp))
        }
        Bar((plan.from - 1f) / b.pages, ink, ink.copy(alpha = 0.15f))
        if (open) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NumField(toS, { toS = it }, "Up to page", Modifier.weight(1f), dark = true)
            NumField(minS, { minS = it }, "Minutes", Modifier.weight(1f), dark = true)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DarkBtn("Start session", "play", Modifier.weight(1f)) { store.startFocus(plan, toVal()) }
            CircleBtn("check", Color.Black.copy(alpha = 0.12f), ink, "Mark done") {
                store.addLog(plan.book, plan.from, toVal(), (minS.toIntOrNull() ?: plan.minutes).coerceAtLeast(5))
            }
            CircleBtn("sliders", Color.Black.copy(alpha = 0.12f), ink, "Adjust") { open = !open }
        }
    }
}

@Composable
fun NextRow(plan: Plan, store: Store) {
    val p = LocalPal.current
    val b = bookById(plan.book)!!
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(p.surface).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Glyph(plan.subject, 46.dp)
        Column(Modifier.weight(1f)) {
            T(plan.subject, 15, FontWeight.Bold, p.subj(plan.subject))
            T(b.name, 13, color = p.muted, maxLines = 1)
        }
        Column(horizontalAlignment = Alignment.End) {
            N(if (plan.pages == 1) "${plan.from}" else "${plan.from}–${plan.to}", 22)
            T("~${plan.minutes} min", 12, color = p.muted)
        }
        CircleBtn("check", p.surface2, p.ink, "Done") { store.addLog(plan.book, plan.from, plan.to, plan.minutes) }
    }
}

@Composable
fun TodayScreen(store: Store) {
    val p = LocalPal.current
    val t0 = todayStr()
    val tt = remember(store.logs) { totals(store.logs) }
    val sug = remember(store.logs, store.len, store.low) { suggest(store.logs, t0, store.len, store.low, 3) }
    val todayLogs = store.logs.filter { it.d == t0 }
    val mins = todayLogs.sumOf { it.m }
    val week = remember(store.logs) { dayStrip(store.logs, t0, 7) }
    val hr = java.time.LocalTime.now().hour
    val greet = if (hr < 12) "Good morning" else if (hr < 18) "Good afternoon" else "Good evening"
    Page(greet) {
        val now = java.time.LocalTime.now()
        val dow = LocalDate.now().dayOfWeek.value % 7
        if (mins == 0 && dow in store.days && now.hour * 60 + now.minute >= store.start && store.logs.isNotEmpty())
            Banner("Nothing logged yet today. One session is enough.")
        val ng = neglected(store.logs, t0)
        if (ng.isNotEmpty()) Banner(ng.joinToString("   ") { (s, d) -> if (d == null) "$s not started" else "$s · ${d} days ago" })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf(60, 75, 90).forEach { v -> Chip("${v}m", store.len == v) { store.len = v; store.save() } }
            Spacer(Modifier.weight(1f))
            Chip("Low energy", store.low) { store.low = !store.low; store.save() }
        }
        if (sug.isEmpty()) Block(p.surface) { T("All five books done", 20, FontWeight.Bold); T("Next up: Class 7–8 and SSC math, plus composition practice.", 14, color = p.muted) }
        else Hero(sug[0], store)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Block(p.surface, Modifier.weight(1f), fill = false) {
                Label("Today")
                Row(verticalAlignment = Alignment.Bottom) { N("$mins", 44); Spacer(Modifier.width(6.dp)); T("min", 14, color = p.muted, modifier = Modifier.padding(bottom = 8.dp)) }
                Bar(mins / store.len.toFloat(), p.ink, p.surface2)
            }
            Block(p.surface, Modifier.weight(1f), fill = false) {
                Label("This week")
                Row(verticalAlignment = Alignment.Bottom) { N("${week.count { it > 0 }}", 44); Spacer(Modifier.width(6.dp)); T("of 7 days", 14, color = p.muted, modifier = Modifier.padding(bottom = 8.dp)) }
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    week.forEach { Box(Modifier.size(12.dp).clip(CircleShape).background(if (it > 0) p.ink else p.surface2)) }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SUBJECTS.forEach { s ->
                Block(p.subj(s), Modifier.weight(1f), fill = false, radius = 24.dp, pad = 16.dp, gap = 6.dp) {
                    Glyph(s, 34.dp, true)
                    N("${(subjFrac(tt, s) * 100).toInt()}%", 30, p.onBlock)
                    T(s, 13, FontWeight.SemiBold, p.onBlock.copy(alpha = 0.7f))
                }
            }
        }
        if (sug.size > 1) { Label("Then"); sug.drop(1).forEach { NextRow(it, store) } }
        Expand("Log something else", "plus") {
            var book by remember { mutableStateOf(BOOKS[0].id) }
            var pages by remember { mutableStateOf("3") }
            var minutes by remember { mutableStateOf("60") }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BOOKS.forEach { b -> Chip(b.name, book == b.id) { book = b.id } }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                NumField(pages, { pages = it }, "Pages", Modifier.weight(1f))
                NumField(minutes, { minutes = it }, "Minutes", Modifier.weight(1f))
                InkBtn("Log", Modifier.width(80.dp)) {
                    val b = bookById(book)!!
                    val from = tt.done.getValue(b.id) + 1
                    if (from <= b.pages) {
                        val n = (pages.toIntOrNull() ?: 1).coerceAtLeast(1)
                        store.addLog(b.id, from, minOf(b.pages, from + n - 1), (minutes.toIntOrNull() ?: 30).coerceAtLeast(5))
                    }
                }
            }
        }
        if (todayLogs.isNotEmpty()) Expand("Logged today · ${todayLogs.size}", "list") { todayLogs.reversed().forEach { LogRow(it, store) } }
    }
}

@Composable
fun FocusScreen(store: Store, f: Focus) {
    val p = LocalPal.current
    val b = bookById(f.book)!!
    val c = p.subj(b.subj)
    val ink = p.onBlock
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { now = System.currentTimeMillis(); delay(1000) } }
    val secs = ((now - f.start) / 1000).coerceAtLeast(0)
    val clock = if (secs >= 3600) String.format(Locale.US, "%d:%02d:%02d", secs / 3600, (secs % 3600) / 60, secs % 60)
    else String.format(Locale.US, "%02d:%02d", secs / 60, secs % 60)
    var toS by remember { mutableStateOf(f.to.toString()) }
    Column(Modifier.fillMaxSize().background(c).systemBarsPadding().padding(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.clip(CircleShape).background(Color.Black.copy(alpha = 0.12f)).clickable { store.endFocus() }.padding(horizontal = 16.dp, vertical = 10.dp)) {
                T("Cancel", 14, FontWeight.Bold, ink)
            }
            Spacer(Modifier.weight(1f))
            Glyph(b.subj, 48.dp, true)
        }
        Spacer(Modifier.weight(1f))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            T(b.subj.uppercase(), 13, FontWeight.Bold, ink.copy(alpha = 0.65f), spacing = 1.5f)
            N(clock, if (clock.length > 5) 72 else 96, ink)
            T("Pages ${f.from}–${f.to} · ${b.name}", 15, FontWeight.SemiBold, ink.copy(alpha = 0.75f), align = TextAlign.Center)
        }
        Spacer(Modifier.weight(1f))
        NumField(toS, { toS = it }, "Finished up to page", dark = true)
        Spacer(Modifier.height(14.dp))
        DarkBtn("Finish and log", "check", Modifier.fillMaxWidth()) {
            val to = (toS.toIntOrNull() ?: f.to).coerceIn(f.from, b.pages)
            val m = maxOf(5, ((System.currentTimeMillis() - f.start) / 60000).toInt())
            store.addLog(f.book, f.from, to, m)
            store.endFocus()
        }
    }
}

@Composable
fun ProgressScreen(store: Store) {
    val p = LocalPal.current
    val t0 = todayStr()
    val tt = remember(store.logs) { totals(store.logs) }
    val totalPages = BOOKS.sumOf { it.pages }
    val donePages = BOOKS.sumOf { tt.done.getValue(it.id) }
    val allHrs = SUBJECTS.sumOf { tt.hrs.getValue(it) }
    val eta = remember(store.logs) { etaWeeks(store.logs, t0) }
    Page("Progress") {
        Block(p.surface, pad = 22.dp) {
            Label("Overall")
            Row(verticalAlignment = Alignment.Bottom) {
                N("${(donePages * 100f / totalPages).toInt()}", 88); N("%", 36, p.muted, Modifier.padding(bottom = 12.dp))
            }
            Bar(donePages.toFloat() / totalPages, p.ink, p.surface2, height = 10.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip("$donePages / $totalPages pages", false) {}
                Chip("%.1f h".format(allHrs), false) {}
                if (eta != null) Chip("~${Math.ceil(eta.weeks).toInt()} wk left", false) {}
            }
        }
        SUBJECTS.forEach { s ->
            val share = if (allHrs > 0) (tt.hrs.getValue(s) / allHrs * 100).toInt() else 0
            val ink = p.onBlock
            Block(p.subj(s), gap = 10.dp) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Glyph(s, 44.dp, true)
                    Column(Modifier.weight(1f)) {
                        T(s, 18, FontWeight.Bold, ink)
                        T("%.1f h · $share%% of time · goal ${(SHARE.getValue(s) * 100).toInt()}%%".format(tt.hrs.getValue(s)), 12, color = ink.copy(alpha = 0.7f))
                    }
                    N("${(subjFrac(tt, s) * 100).toInt()}%", 34, ink)
                }
                Bar(subjFrac(tt, s), ink, ink.copy(alpha = 0.15f), height = 10.dp)
            }
        }
        Label("Last 14 days")
        Block(p.surface) {
            val strip = dayStrip(store.logs, t0, 14)
            Row(Modifier.fillMaxWidth().height(64.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                strip.forEach { m ->
                    Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(6.dp)).background(p.surface2), contentAlignment = Alignment.BottomCenter) {
                        Box(Modifier.fillMaxWidth().fillMaxHeight((m / 150f).coerceIn(0f, 1f)).background(p.ink))
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { T("14 days ago", 11, color = p.muted); T("today", 11, color = p.muted) }
        }
        Label("Books")
        Block(p.surface, gap = 14.dp) {
            BOOKS.forEach { b ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Glyph(b.subj, 42.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row { T(b.name, 14, FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1); T("${tt.done.getValue(b.id)}/${b.pages}", 13, color = p.muted) }
                        Bar(tt.done.getValue(b.id).toFloat() / b.pages, p.subj(b.subj), p.surface2, height = 10.dp)
                    }
                }
            }
        }
        Label("Math chapters")
        Block(p.surface) {
            CHAPTERS.chunked(4).forEachIndexed { row, chunk ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    chunk.forEachIndexed { j, c ->
                        val i = row * 4 + j
                        val end = if (i < CHAPTERS.size - 1) CHAPTERS[i + 1].first - 1 else 149
                        val len = end - c.first + 1
                        val d = (tt.done.getValue("math") - c.first + 1).coerceIn(0, len)
                        Box(Modifier.weight(1f).height(64.dp).clip(RoundedCornerShape(16.dp)).background(p.surface2), contentAlignment = Alignment.BottomCenter) {
                            Box(Modifier.fillMaxWidth().fillMaxHeight(d.toFloat() / len).background(p.math))
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { N("${i + 1}", 22, if (d.toFloat() / len > 0.5f) p.onBlock else p.ink) }
                        }
                    }
                }
            }
        }
        Expand("Recent sessions", "list") {
            val recent = store.logs.sortedWith(compareByDescending<LogE> { it.d }.thenByDescending { it.id }).take(15)
            if (recent.isEmpty()) T("Nothing logged yet.", 14, color = p.muted)
            recent.forEach { LogRow(it, store) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeDialog(initial: Int, onDismiss: () -> Unit, onOk: (Int) -> Unit) {
    val s = rememberTimePickerState(initial / 60, initial % 60, false)
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = { onOk(s.hour * 60 + s.minute) }) { Text("OK") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        text = { TimePicker(state = s) }
    )
}

@Composable
fun AlarmScreen(store: Store) {
    val p = LocalPal.current
    val ctx = LocalContext.current
    var dlg by remember { mutableStateOf(0) }
    Page("Alarm") {
        Block(p.surface, pad = 22.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Label("First alarm")
                    N(fmtTime(store.start), 52, modifier = Modifier.clickable { dlg = 1 })
                }
                Switch(
                    checked = store.alarmOn, onCheckedChange = { store.alarmOn = it; store.save() },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = p.ink, checkedThumbColor = p.bg, checkedBorderColor = Color.Transparent,
                        uncheckedTrackColor = p.surface2, uncheckedThumbColor = p.muted, uncheckedBorderColor = Color.Transparent
                    )
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEachIndexed { i, n ->
                    val on = i in store.days
                    Box(
                        Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(if (on) p.ink else p.surface2).clickable {
                            val nd = if (on) store.days - i else store.days + i
                            if (nd.isNotEmpty()) { store.days = nd; store.save() }
                        }, contentAlignment = Alignment.Center
                    ) { T(n, 14, FontWeight.Bold, if (on) p.bg else p.muted) }
                }
            }
        }
        Block(p.surface) {
            Label("Repeat until a session is logged")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(30, 45, 60, 90).forEach { v -> Chip("${v}m", store.rep == v) { store.rep = v; store.save() } }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                T("Stop ringing at", 15, modifier = Modifier.weight(1f))
                Box(Modifier.clip(RoundedCornerShape(14.dp)).background(p.surface2).clickable { dlg = 2 }.padding(14.dp, 10.dp)) { T(fmtTime(store.quiet), 15, FontWeight.Bold) }
            }
        }
        Block(p.surface) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                InkBtn("Test alarm", Modifier.weight(1f)) {
                    val t = Sched.sp(ctx).getString("next", "Test alarm") ?: "Test alarm"
                    Handler(Looper.getMainLooper()).postDelayed({ AlarmReceiver.ring(ctx, t) }, 5000)
                }
                InkBtn("Allow notifications", Modifier.weight(1f), outline = true) { (ctx as? MainActivity)?.askNotif() }
            }
            T("Notifications: ${if (store.notifOk) "Allowed" else "Blocked"}", 13, color = p.muted)
        }
        Expand("Backup", "list") {
            var paste by remember { mutableStateOf("") }
            var msg by remember { mutableStateOf("") }
            InkBtn("Share backup text", Modifier.fillMaxWidth(), outline = true) {
                val i = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, store.toJson().toString())
                ctx.startActivity(Intent.createChooser(i, "Backup"))
            }
            BasicTextField(
                paste, { paste = it }, textStyle = TextStyle(color = p.ink, fontSize = 14.sp), cursorBrush = SolidColor(p.ink),
                modifier = Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(14.dp)).background(p.surface2).padding(12.dp),
                decorationBox = { inner -> Box { if (paste.isEmpty()) T("Paste a backup here", 14, color = p.muted); inner() } }
            )
            InkBtn("Restore from pasted text", Modifier.fillMaxWidth()) { msg = if (store.importJson(paste)) "Backup restored" else "That text is not a valid backup" }
            if (msg.isNotEmpty()) T(msg, 13, color = p.muted)
        }
    }
    if (dlg == 1) TimeDialog(store.start, { dlg = 0 }) { store.start = it; store.save(); dlg = 0 }
    if (dlg == 2) TimeDialog(store.quiet, { dlg = 0 }) { store.quiet = it; store.save(); dlg = 0 }
}

@Composable
fun StyleScreen(store: Store) {
    val p = LocalPal.current
    Page("Style") {
        Label("Palette")
        PALS.entries.toList().chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { (k, d) ->
                    val sel = store.palette == k
                    val c = d.c.map { hex(it) }
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(24.dp)).background(c[0])
                            .border(if (sel) 3.dp else 1.dp, if (sel) p.ink else c[2], RoundedCornerShape(24.dp))
                            .clickable { store.palette = k; store.save() }.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(5, 6, 7).forEach { Box(Modifier.size(26.dp).clip(CircleShape).background(c[it])) }
                        }
                        Box(Modifier.fillMaxWidth().height(10.dp).clip(CircleShape).background(c[1]))
                        T(d.name, 15, FontWeight.Bold, c[3])
                    }
                }
            }
        }
        Label("Number style")
        Block(p.surface) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("serif" to "Serif", "sans" to "Sans", "mono" to "Mono").forEach { (k, n) -> Chip(n, store.numFont == k) { store.numFont = k; store.save() } }
            }
            N("12–15", 48, family = fontOf(store.numFont))
        }
    }
}

@Composable
fun TabBar(tab: Int, onTab: (Int) -> Unit) {
    val p = LocalPal.current
    val items = listOf("home" to "Today", "chart" to "Progress", "bell" to "Alarm", "palette" to "Style")
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).background(p.surface)
            .navigationBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        items.forEachIndexed { i, (ic, label) ->
            val sel = i == tab
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).clickable { onTab(i) }.padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Box(Modifier.clip(CircleShape).background(if (sel) p.surface2 else Color.Transparent).padding(horizontal = 18.dp, vertical = 5.dp)) {
                    Ic(ic, 22.dp, if (sel) p.ink else p.muted)
                }
                T(label, 11, if (sel) FontWeight.Bold else FontWeight.Medium, if (sel) p.ink else p.muted)
            }
        }
    }
}

@Composable
fun App(store: Store) {
    val pal = buildPal(store.palette)
    var tab by rememberSaveable { mutableStateOf(0) }
    CompositionLocalProvider(LocalPal provides pal, LocalNumFont provides fontOf(store.numFont)) {
        MaterialTheme(colorScheme = if (pal.dark) darkColorScheme() else lightColorScheme()) {
            Box(Modifier.fillMaxSize().background(pal.bg)) {
                val f = store.focus
                if (f != null) FocusScreen(store, f)
                else {
                    when (tab) {
                        0 -> TodayScreen(store)
                        1 -> ProgressScreen(store)
                        2 -> AlarmScreen(store)
                        else -> StyleScreen(store)
                    }
                    Box(Modifier.align(Alignment.BottomCenter)) { TabBar(tab) { tab = it } }
                }
            }
        }
    }
}
