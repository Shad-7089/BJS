package com.shad.bjsstudy

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

data class Book(val id: String, val subj: String, val kind: String, val name: String, val pages: Int, val rate: Double)
data class LogE(val id: String, val d: String, val b: String, val f: Int, val t: Int, val m: Int)
data class Plan(val book: String, val subject: String, val from: Int, val to: Int, val pages: Int, val minutes: Int, val label: String)

val BOOKS = listOf(
    Book("math", "Math", "math", "Class 6 Mathematics", 149, 2.5),
    Book("bgram", "Bangla", "grammar", "Bangla grammar", 110, 3.3),
    Book("charu", "Bangla", "reader", "Charupath", 109, 5.0),
    Book("egram", "English", "grammar", "English Grammar and Composition", 122, 3.3),
    Book("eft", "English", "reader", "English for Today", 118, 5.0)
)
val CHAPTERS = listOf(
    1 to "Natural numbers and fractions", 38 to "Ratio and percentage", 59 to "Integers",
    76 to "Algebraic expressions", 95 to "Simple equations", 106 to "Basic geometry",
    124 to "Practical geometry", 137 to "Data"
)
val SUBJECTS = listOf("Math", "Bangla", "English")
val SHARE = mapOf("Math" to 0.34, "Bangla" to 0.31, "English" to 0.34)
val GLYPH = mapOf("Math" to "π", "Bangla" to "অ", "English" to "Aa")

fun bookById(id: String): Book? = BOOKS.firstOrNull { it.id == id }
fun todayStr(): String = LocalDate.now().toString()
fun parseDate(s: String): LocalDate = LocalDate.parse(s)
fun daysBetween(a: String, b: String): Int = ChronoUnit.DAYS.between(parseDate(a), parseDate(b)).toInt()
private fun round5(x: Double): Int = (x / 5).roundToInt() * 5

fun chapterIndex(page: Int): Int {
    var ci = 0
    for (i in CHAPTERS.indices) if (page >= CHAPTERS[i].first) ci = i
    return ci
}

class Totals(
    val done: Map<String, Int>,
    val hrs: Map<String, Double>,
    val last: Map<String, String>,
    val bookHrs: Map<String, Double>
)

fun totals(logs: List<LogE>): Totals {
    val done = BOOKS.associate { it.id to 0 }.toMutableMap()
    val hrs = SUBJECTS.associateWith { 0.0 }.toMutableMap()
    val bookHrs = BOOKS.associate { it.id to 0.0 }.toMutableMap()
    val last = mutableMapOf<String, String>()
    for (l in logs) {
        val b = bookById(l.b) ?: continue
        done[b.id] = done.getValue(b.id) + (l.t - l.f + 1)
        hrs[b.subj] = hrs.getValue(b.subj) + l.m / 60.0
        bookHrs[b.id] = bookHrs.getValue(b.id) + l.m / 60.0
        val cur = last[b.subj]
        if (cur == null || l.d > cur) last[b.subj] = l.d
    }
    for (b in BOOKS) done[b.id] = minOf(done.getValue(b.id), b.pages)
    return Totals(done, hrs, last, bookHrs)
}

fun planSession(b: Book, done: Int, len: Int): Plan? {
    val from = done + 1
    if (from > b.pages) return null
    val n = maxOf(1, (b.rate * len / 60).roundToInt())
    var end = minOf(b.pages, from + n - 1)
    var label = ""
    if (b.kind == "math") {
        val ci = chapterIndex(from)
        val cEnd = if (ci < CHAPTERS.size - 1) CHAPTERS[ci + 1].first - 1 else b.pages
        if (end > cEnd) end = cEnd
        if (end < cEnd && cEnd - end == 1) end = cEnd
        label = "Ch ${ci + 1} · ${CHAPTERS[ci].second}"
    } else if (b.pages - end == 1) end = b.pages
    val pages = end - from + 1
    val minutes = minOf(120, maxOf(30, round5(pages / b.rate * 60)))
    return Plan(b.id, b.subj, from, end, pages, minutes, label)
}

private fun pickBook(subj: String, done: Map<String, Int>, low: Boolean): Book? {
    val avail = BOOKS.filter { it.subj == subj && done.getValue(it.id) < it.pages }
    if (avail.isEmpty()) return null
    if (subj == "Math") return avail[0]
    if (low) {
        val r = avail.filter { it.kind == "reader" }
        if (r.isNotEmpty()) return r[0]
    }
    return avail.sortedBy { done.getValue(it.id).toDouble() / it.pages - (if (it.kind == "grammar") 0.1 else 0.0) }[0]
}

fun suggest(logs: List<LogE>, today: String, len: Int, low: Boolean, count: Int): List<Plan> {
    val t = totals(logs)
    val done = t.done.toMutableMap()
    val hrs = t.hrs.toMutableMap()
    val last = t.last.toMutableMap()
    val used = logs.filter { it.d == today }.mapNotNull { bookById(it.b)?.subj }.toMutableSet()
    fun hasWork(s: String) = BOOKS.any { it.subj == s && done.getValue(it.id) < it.pages }
    val out = mutableListOf<Plan>()
    for (i in 0 until count) {
        var c = SUBJECTS.filter { it !in used && hasWork(it) }
        if (c.isEmpty()) {
            used.clear()
            c = SUBJECTS.filter { hasWork(it) }
        }
        if (c.isEmpty()) break
        val total = SUBJECTS.sumOf { hrs.getValue(it) } + 1
        val s = c.sortedWith(
            compareByDescending<String> { SHARE.getValue(it) * total - hrs.getValue(it) }
                .thenBy { last[it] ?: "" }
        )[0]
        val b = pickBook(s, done, low) ?: break
        val p = planSession(b, done.getValue(b.id), len) ?: break
        out.add(p)
        done[b.id] = done.getValue(b.id) + p.pages
        hrs[s] = hrs.getValue(s) + p.minutes / 60.0
        last[s] = today
        used.add(s)
    }
    return out
}

fun dayStrip(logs: List<LogE>, today: String, n: Int): List<Int> {
    val t = parseDate(today)
    return (n - 1 downTo 0).map { i ->
        val k = t.minusDays(i.toLong()).toString()
        logs.filter { it.d == k }.sumOf { it.m }
    }
}

class Eta(val remaining: Double, val perWeek: Double, val weeks: Double)

fun etaWeeks(logs: List<LogE>, today: String): Eta? {
    val t = totals(logs)
    val rem = BOOKS.sumOf { (it.pages - t.done.getValue(it.id)) / it.rate }
    val recent = logs.filter { val k = daysBetween(it.d, today); k in 0..27 }
    if (recent.isEmpty()) return null
    val first = recent.minOf { it.d }
    val span = minOf(28, maxOf(7, daysBetween(first, today) + 1))
    val perWeek = recent.sumOf { it.m } / 60.0 * 7 / span
    if (perWeek <= 0) return null
    return Eta(rem, perWeek, rem / perWeek)
}

/** Subjects not studied for 3+ days (days == null means never started). */
fun neglected(logs: List<LogE>, today: String): List<Pair<String, Int?>> {
    if (logs.isEmpty()) return emptyList()
    val t = totals(logs)
    return SUBJECTS.map { s -> s to t.last[s]?.let { daysBetween(it, today) } }
        .filter { it.second == null || it.second!! >= 3 }
        .sortedByDescending { it.second ?: 999 }
}
