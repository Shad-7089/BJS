package com.shad.bjsstudy

import android.content.Context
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.util.Locale

private fun fmtTime(m: Int): String = String.format(Locale.US, "%d:%02d %s", ((m / 60 + 11) % 12) + 1, m % 60, if (m / 60 < 12) "AM" else "PM")
private fun shortName(b: Book) = b.name
private fun hm(m: Int): String = if (m >= 60) "${m / 60}h ${"%02d".format(m % 60)}m" else "${m}m"

@Composable
fun Page(title: String, content: @Composable ColumnScope.() -> Unit) {
    val p = LocalPal.current
    Column(
        Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(Modifier.padding(horizontal = 4.dp)) {
            T(LocalDate.now().let { "${it.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault())}, ${it.dayOfMonth} ${it.month.getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault())}" }, 14, color = p.muted)
            T(title, 30, FontWeight.Bold)
        }
        content()
    }
}

@Composable
fun SessionCard(plan: Plan, hero: Boolean, store: Store, modifier: Modifier = Modifier) {
    val p = LocalPal.current
    val g = p.subj(plan.subject)
    val b = bookById(plan.book)!!
    var open by remember(plan) { mutableStateOf(false) }
    var toS by remember(plan) { mutableStateOf(plan.to.toString()) }
    var minS by remember(plan) { mutableStateOf(plan.minutes.toString()) }
    fun done() {
        val to = (toS.toIntOrNull() ?: plan.to).coerceIn(plan.from, b.pages)
        val m = (minS.toIntOrNull() ?: plan.minutes).coerceAtLeast(5)
        store.addLog(plan.book, plan.from, to, m)
    }
    Glass(modifier, tint = g, pad = if (hero) 22.dp else 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Glyph(plan.subject, if (hero) 60.dp else 44.dp)
            Column(Modifier.weight(1f)) {
                T(plan.subject, 16, FontWeight.SemiBold)
                T(if (plan.label.isNotEmpty()) plan.label else b.name, 13, color = p.muted, maxLines = 1)
            }
            if (hero) Pill("~${plan.minutes} min")
        }
        Row(verticalAlignment = Alignment.Bottom) {
            T(if (plan.pages == 1) "${plan.from}" else "${plan.from}–${plan.to}", if (hero) 46 else 24, FontWeight.Bold)
            Spacer(Modifier.width(6.dp))
            T((if (plan.pages == 1) "page" else "pages") + (if (hero) "" else " · ${plan.minutes}m"), 15, FontWeight.SemiBold, p.muted, Modifier.padding(bottom = if (hero) 6.dp else 2.dp))
        }
        Bar((plan.from - 1f) / b.pages, g)
        if (open) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NumField(toS, { toS = it }, "Up to page", Modifier.weight(1f))
            NumField(minS, { minS = it }, "Minutes", Modifier.weight(1f))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (hero) {
                GradBtn("Done", "check", Modifier.weight(1f)) { done() }
                RoundBtn("sliders", desc = "Adjust") { open = !open }
            } else {
                RoundBtn("sliders", desc = "Adjust") { open = !open }
                Spacer(Modifier.weight(1f))
                RoundBtn("check", primary = true, desc = "Done") { done() }
            }
        }
    }
}

@Composable
fun SubjectOrb(subject: String, frac: Float, studied: Boolean, size: androidx.compose.ui.unit.Dp, label: String?) {
    val p = LocalPal.current
    val g = p.subj(subject)
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box {
            Ring(frac, size, if (size > 64.dp) 8.dp else 6.dp, g) { T(GLYPH.getValue(subject), (size.value * 0.34f).toInt(), FontWeight.Bold, g) }
            if (studied) Box(Modifier.align(Alignment.TopEnd).size(11.dp).clip(CircleShape).background(g).border(2.dp, p.bg1, CircleShape))
        }
        if (label != null) T(label, 12, color = p.muted)
    }
}

private fun subjFrac(t: Totals, s: String): Float {
    val bs = BOOKS.filter { it.subj == s }
    return bs.sumOf { t.done.getValue(it.id) }.toFloat() / bs.sumOf { it.pages }
}

@Composable
fun LogRow(l: LogE, store: Store) {
    val p = LocalPal.current
    val b = bookById(l.b) ?: return
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Glyph(b.subj, 42.dp)
        Column(Modifier.weight(1f)) {
            T("pp. ${l.f}–${l.t} · ${shortName(b)}", 14, FontWeight.SemiBold, maxLines = 1)
            T("${LocalDate.parse(l.d).dayOfMonth} ${LocalDate.parse(l.d).month.getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault())} · ${hm(l.m)}", 12, color = p.muted)
        }
        Box(Modifier.clip(CircleShape).clickable { store.removeLog(l.id) }.padding(horizontal = 10.dp, vertical = 6.dp)) { T("Remove", 13, color = p.muted) }
    }
}

@Composable
fun TodayScreen(store: Store) {
    val p = LocalPal.current
    val t0 = todayStr()
    val tt = totals(store.logs)
    val sug = suggest(store.logs, t0, store.len, store.low, 3)
    val todayLogs = store.logs.filter { it.d == t0 }
    val mins = todayLogs.sumOf { it.m }
    val studied = todayLogs.mapNotNull { bookById(it.b)?.subj }.toSet()
    val hr = java.time.LocalTime.now().hour
    val greet = if (hr < 12) "Good morning" else if (hr < 18) "Good afternoon" else "Good evening"
    Page(greet) {
        val now = java.time.LocalTime.now()
        val nowMin = now.hour * 60 + now.minute
        val dow = LocalDate.now().dayOfWeek.value % 7
        if (mins == 0 && dow in store.days && nowMin >= store.start && store.logs.isNotEmpty())
            Banner("Nothing logged yet today. One session is enough.")
        val ng = neglected(store.logs, t0)
        if (ng.isNotEmpty()) Banner(ng.joinToString("   ") { (s, d) -> if (d == null) "$s not started" else "$s · ${d}d ago" })
        Glass {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Ring(mins / store.len.toFloat(), 92.dp, 10.dp, p.accent) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        T("$mins", 24, FontWeight.Bold); T("min today", 11, color = p.muted)
                    }
                }
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceBetween) {
                    SUBJECTS.forEach { SubjectOrb(it, subjFrac(tt, it), it in studied, 58.dp, it) }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Seg(listOf("60m", "75m", "90m"), listOf(60, 75, 90).indexOf(store.len), { store.len = listOf(60, 75, 90)[it]; store.save() }, Modifier.weight(1f))
                RoundBtn("moon", active = store.low, desc = "Low energy mode") { store.low = !store.low; store.save() }
            }
        }
        if (sug.isEmpty()) Glass { T("All five books done", 18, FontWeight.Bold); T("Next up: Class 7–8 and SSC math, plus composition practice.", 14, color = p.muted) }
        if (sug.isNotEmpty()) { Label("Next up"); SessionCard(sug[0], true, store) }
        if (sug.size > 1) {
            Label("Then")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                sug.drop(1).forEach { SessionCard(it, false, store, Modifier.weight(1f)) }
                if (sug.size == 2) Spacer(Modifier.weight(1f))
            }
        }
        Expand("Log something else", "plus") {
            var book by remember { mutableStateOf(BOOKS[0].id) }
            var pages by remember { mutableStateOf("3") }
            var minutes by remember { mutableStateOf("60") }
            Seg(BOOKS.map { it.name.substringBefore(" ").take(7).let { n -> if (it.id == "egram") "E.Gram" else if (it.id == "eft") "E.Today" else if (it.id == "bgram") "B.Gram" else n } },
                BOOKS.indexOfFirst { it.id == book }, { book = BOOKS[it].id })
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                NumField(pages, { pages = it }, "Pages", Modifier.weight(1f))
                NumField(minutes, { minutes = it }, "Minutes", Modifier.weight(1f))
                GradBtn("Log", null, Modifier.width(90.dp)) {
                    val b = bookById(book)!!
                    val from = tt.done.getValue(b.id) + 1
                    if (from <= b.pages) {
                        val n = (pages.toIntOrNull() ?: 1).coerceAtLeast(1)
                        store.addLog(b.id, from, minOf(b.pages, from + n - 1), (minutes.toIntOrNull() ?: 30).coerceAtLeast(5))
                    }
                }
            }
        }
        if (todayLogs.isNotEmpty()) Expand("Logged today · ${todayLogs.size}", "list") {
            todayLogs.reversed().forEach { LogRow(it, store) }
        }
    }
}

@Composable
fun Banner(text: String) {
    val p = LocalPal.current
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(p.warnBg).border(1.dp, p.line, RoundedCornerShape(20.dp)).padding(14.dp, 10.dp)) {
        T(text, 14, color = p.warn)
    }
}

@Composable
fun ProgressScreen(store: Store) {
    val p = LocalPal.current
    val t0 = todayStr()
    val tt = totals(store.logs)
    val totalPages = BOOKS.sumOf { it.pages }
    val donePages = BOOKS.sumOf { tt.done.getValue(it.id) }
    val allHrs = SUBJECTS.sumOf { tt.hrs.getValue(it) }
    val eta = etaWeeks(store.logs, t0)
    Page("Your progress") {
        Glass {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                Ring(donePages.toFloat() / totalPages, 92.dp, 10.dp, p.accent) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        T("${(donePages * 100f / totalPages).toInt()}%", 20, FontWeight.Bold); T("read", 11, color = p.muted)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) { T("%.1f".format(allHrs), 30, FontWeight.Bold); Spacer(Modifier.width(6.dp)); T("hours", 14, color = p.muted, modifier = Modifier.padding(bottom = 4.dp)) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill("$donePages/$totalPages pages")
                        if (eta != null) Pill("~${Math.ceil(eta.weeks).toInt()} wk left")
                    }
                }
            }
        }
        Glass {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SUBJECTS.forEach { s ->
                    val share = if (allHrs > 0) (tt.hrs.getValue(s) / allHrs * 100).toInt() else 0
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SubjectOrb(s, subjFrac(tt, s), false, 76.dp, null)
                        T("%.1f h".format(tt.hrs.getValue(s)), 15, FontWeight.Bold)
                        T("$share% · goal ${(SHARE.getValue(s) * 100).toInt()}%", 12, color = p.muted)
                    }
                }
            }
        }
        Label("Last 14 days")
        Glass {
            val strip = dayStrip(store.logs, t0, 14)
            Row(Modifier.fillMaxWidth().height(60.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                strip.forEach { m ->
                    Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(7.dp)).background(p.track), contentAlignment = Alignment.BottomCenter) {
                        Box(Modifier.fillMaxWidth().fillMaxHeight((m / 150f).coerceIn(0f, 1f)).background(Brush.verticalGradient(listOf(p.accent2, p.accent))))
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { T("14 days ago", 11, color = p.muted); T("today", 11, color = p.muted) }
        }
        Label("Books")
        Glass {
            BOOKS.forEach { b ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Glyph(b.subj, 42.dp)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row { T(shortName(b), 14, FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1); T("${tt.done.getValue(b.id)}/${b.pages}", 13, color = p.muted) }
                        Bar(tt.done.getValue(b.id).toFloat() / b.pages, p.subj(b.subj), height = 10.dp)
                    }
                }
            }
        }
        Label("Math chapters")
        Glass {
            CHAPTERS.chunked(4).forEachIndexed { row, chunk ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    chunk.forEachIndexed { j, c ->
                        val i = row * 4 + j
                        val end = if (i < CHAPTERS.size - 1) CHAPTERS[i + 1].first - 1 else 149
                        val len = end - c.first + 1
                        val d = (tt.done.getValue("math") - c.first + 1).coerceIn(0, len)
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.width(64.dp)) {
                            Ring(d.toFloat() / len, 46.dp, 5.dp, p.math) { T("${i + 1}", 14, FontWeight.Bold) }
                            T("$d/$len", 11, color = p.muted)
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
    Page("Study alarm") {
        Glass {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    T("First alarm", 13, color = p.muted)
                    T(fmtTime(store.start), 46, FontWeight.Bold, modifier = Modifier.clickable { dlg = 1 })
                }
                Switch(
                    checked = store.alarmOn, onCheckedChange = { store.alarmOn = it; store.save() },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = p.accent, checkedThumbColor = Color.White, checkedBorderColor = Color.Transparent,
                        uncheckedTrackColor = p.track, uncheckedThumbColor = Color.White, uncheckedBorderColor = Color.Transparent
                    )
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEachIndexed { i, n ->
                    val on = i in store.days
                    var m = Modifier.size(40.dp).clip(CircleShape)
                    m = if (on) m.background(accentBrush(p)) else m.background(p.track)
                    Box(m.clickable {
                        val nd = if (on) store.days - i else store.days + i
                        if (nd.isNotEmpty()) { store.days = nd; store.save() }
                    }, contentAlignment = Alignment.Center) { T(n, 14, FontWeight.SemiBold, if (on) p.accentInk else p.muted) }
                }
            }
        }
        Glass {
            T("Repeat until a session is logged", 13, color = p.muted)
            Seg(listOf("30m", "45m", "60m", "90m"), listOf(30, 45, 60, 90).indexOf(store.rep), { store.rep = listOf(30, 45, 60, 90)[it]; store.save() })
            Row(verticalAlignment = Alignment.CenterVertically) {
                T("Stop ringing at", 15, modifier = Modifier.weight(1f))
                Box(Modifier.clip(RoundedCornerShape(14.dp)).background(p.track).clickable { dlg = 2 }.padding(14.dp, 10.dp)) { T(fmtTime(store.quiet), 15, FontWeight.SemiBold) }
            }
        }
        Glass {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GradBtn("Test alarm", null, Modifier.weight(1f)) {
                    val t = Sched.sp(ctx).getString("next", "Test alarm") ?: "Test alarm"
                    Handler(Looper.getMainLooper()).postDelayed({ AlarmReceiver.ring(ctx, t) }, 5000)
                }
                SoftBtn("Allow notifications", Modifier.weight(1f)) {
                    (ctx as? MainActivity)?.askNotif()
                }
            }
            T("Notifications: ${if (store.notifOk) "Allowed" else "Blocked"}", 13, color = p.muted)
        }
        Expand("Backup", "list") {
            var paste by remember { mutableStateOf("") }
            var msg by remember { mutableStateOf("") }
            SoftBtn("Share backup text", Modifier.fillMaxWidth()) {
                val i = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, store.toJson().toString())
                ctx.startActivity(Intent.createChooser(i, "Backup"))
            }
            BasicTextField(
                paste, { paste = it }, textStyle = TextStyle(color = p.ink, fontSize = 14.sp), cursorBrush = SolidColor(p.accent),
                modifier = Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(14.dp)).background(p.track).padding(12.dp),
                decorationBox = { inner -> Box { if (paste.isEmpty()) T("Paste a backup here", 14, color = p.muted); inner() } }
            )
            SoftBtn("Restore from pasted text", Modifier.fillMaxWidth()) { msg = if (store.importJson(paste)) "Backup restored" else "That text is not a valid backup" }
            if (msg.isNotEmpty()) T(msg, 13, color = p.muted)
        }
    }
    if (dlg == 1) TimeDialog(store.start, { dlg = 0 }) { store.start = it; store.save(); dlg = 0 }
    if (dlg == 2) TimeDialog(store.quiet, { dlg = 0 }) { store.quiet = it; store.save(); dlg = 0 }
}

@Composable
fun StyleScreen(store: Store) {
    val p = LocalPal.current
    Page("Make it yours") {
        Label("Palette")
        Glass {
            PALS.entries.toList().chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { (k, d) ->
                        val sel = store.palette == k
                        val c = d.l.map { hex(it) }
                        Column(
                            Modifier.weight(1f).clip(RoundedCornerShape(22.dp)).background(p.glassHi)
                                .border(if (sel) 2.dp else 1.dp, if (sel) p.accent else p.line, RoundedCornerShape(22.dp))
                                .clickable { store.palette = k; store.save() }.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(Modifier.fillMaxWidth().height(46.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(c[0], c[3], c[5], c[6]))))
                            T(d.name, 13, FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
        Label("Appearance")
        Glass { Seg(listOf("Auto", "Light", "Dark"), listOf("auto", "light", "dark").indexOf(store.mode), { store.mode = listOf("auto", "light", "dark")[it]; store.save() }) }
        Label("Accent")
        Glass {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                val opts = listOf("") + ACCS
                opts.forEach { a ->
                    val sel = store.accent == a
                    var m = Modifier.size(38.dp).clip(CircleShape)
                    m = if (a.isEmpty()) m.background(Brush.linearGradient(listOf(p.bg1, p.accent))) else m.background(hex(a))
                    Box(Modifier.size(44.dp).border(if (sel) 3.dp else 0.dp, if (sel) p.ink else Color.Transparent, CircleShape).padding(3.dp)) {
                        Box(m.clickable { store.accent = a; store.save() })
                    }
                }
            }
        }
        Label("Frost")
        Glass { Seg(listOf("Soft", "Medium", "Strong"), listOf("soft", "medium", "strong").indexOf(store.frost), { store.frost = listOf("soft", "medium", "strong")[it]; store.save() }) }
    }
}

@Composable
fun TabBar(tab: Int, onTab: (Int) -> Unit) {
    val p = LocalPal.current
    val items = listOf("home" to "Today", "chart" to "Progress", "bell" to "Alarm", "palette" to "Style")
    Row(
        Modifier.clip(CircleShape).background(Brush.verticalGradient(listOf(p.glassHi, p.glass))).border(1.dp, p.line, CircleShape).padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items.forEachIndexed { i, (ic, label) ->
            val sel = i == tab
            var m = Modifier.height(46.dp).clip(CircleShape)
            if (sel) m = m.background(accentBrush(p))
            Row(m.clickable { onTab(i) }.padding(horizontal = if (sel) 16.dp else 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Ic(ic, 22.dp, if (sel) p.accentInk else p.muted)
                if (sel) T(label, 14, FontWeight.SemiBold, p.accentInk)
            }
        }
    }
}

@Composable
fun App(store: Store) {
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    val pal = buildPal(store.palette, store.mode, store.accent, store.frost, dark)
    var tab by rememberSaveable { mutableStateOf(0) }
    CompositionLocalProvider(LocalPal provides pal) {
        MaterialTheme(colorScheme = if (pal.dark) darkColorScheme() else lightColorScheme()) {
            Sky {
                when (tab) {
                    0 -> TodayScreen(store)
                    1 -> ProgressScreen(store)
                    2 -> AlarmScreen(store)
                    else -> StyleScreen(store)
                }
                Box(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 14.dp)) { TabBar(tab) { tab = it } }
            }
        }
    }
}
