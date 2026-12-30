package com.shad.bjsstudy

import android.app.NotificationManager
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class Focus(val start: Long, val book: String, val from: Int, val to: Int)

class Store(private val ctx: Context) {
    private val sp = ctx.getSharedPreferences("store", 0)

    var logs by mutableStateOf(listOf<LogE>())
    var len by mutableStateOf(60)
    var low by mutableStateOf(false)
    var start by mutableStateOf(18 * 60)
    var days by mutableStateOf(setOf(0, 1, 2, 3, 4, 5, 6))
    var alarmOn by mutableStateOf(true)
    var rep by mutableStateOf(45)
    var quiet by mutableStateOf(23 * 60)
    var palette by mutableStateOf("night")
    var numFont by mutableStateOf("serif")
    var focus by mutableStateOf<Focus?>(null)
    var notifOk by mutableStateOf(true)

    init {
        try { load(JSONObject(sp.getString("data", "{}") ?: "{}")) } catch (e: Exception) { }
        refreshNotif()
    }

    fun refreshNotif() {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notifOk = nm.areNotificationsEnabled()
    }

    private fun load(o: JSONObject) {
        val arr = o.optJSONArray("logs") ?: JSONArray()
        val out = mutableListOf<LogE>()
        for (i in 0 until arr.length()) {
            val l = arr.optJSONObject(i) ?: continue
            val b = l.optString("b")
            val f = l.optInt("f"); val t = l.optInt("t"); val m = l.optInt("m")
            val d = l.optString("d")
            if (bookById(b) == null || t < f || m <= 0 || !Regex("\\d{4}-\\d\\d-\\d\\d").matches(d)) continue
            out.add(LogE(l.optString("id", UUID.randomUUID().toString()), d, b, f, t, m))
        }
        logs = out
        len = o.optInt("len", 60).takeIf { it in listOf(60, 75, 90) } ?: 60
        low = o.optBoolean("low", false)
        start = o.optInt("start", 18 * 60)
        val da = o.optJSONArray("days")
        if (da != null && da.length() > 0) days = (0 until da.length()).map { da.getInt(it) }.filter { it in 0..6 }.toSet().ifEmpty { setOf(0, 1, 2, 3, 4, 5, 6) }
        alarmOn = o.optBoolean("alarmOn", true)
        rep = o.optInt("rep", 45).takeIf { it in listOf(30, 45, 60, 90) } ?: 45
        quiet = o.optInt("quiet", 23 * 60)
        palette = o.optString("palette", "night").takeIf { PALS.containsKey(it) } ?: "night"
        numFont = o.optString("numFont", "serif").takeIf { it in listOf("serif", "sans", "mono") } ?: "serif"
        val fo = o.optJSONObject("focus")
        focus = if (fo != null && fo.optLong("start") > 0 && bookById(fo.optString("book")) != null)
            Focus(fo.optLong("start"), fo.optString("book"), fo.optInt("from"), fo.optInt("to")) else null
    }

    fun toJson(): JSONObject {
        val o = JSONObject()
        val arr = JSONArray()
        logs.forEach { arr.put(JSONObject().put("id", it.id).put("d", it.d).put("b", it.b).put("f", it.f).put("t", it.t).put("m", it.m)) }
        o.put("logs", arr).put("len", len).put("low", low).put("start", start)
            .put("days", JSONArray(days.toList())).put("alarmOn", alarmOn).put("rep", rep).put("quiet", quiet)
            .put("palette", palette).put("numFont", numFont)
        focus?.let { o.put("focus", JSONObject().put("start", it.start).put("book", it.book).put("from", it.from).put("to", it.to)) }
        return o
    }

    fun save() {
        sp.edit().putString("data", toJson().toString()).apply()
        syncAlarm()
    }

    fun addLog(book: String, from: Int, to: Int, minutes: Int) {
        logs = logs + LogE(UUID.randomUUID().toString(), todayStr(), book, from, to, minutes)
        save()
    }

    fun startFocus(p: Plan, to: Int) {
        focus = Focus(System.currentTimeMillis(), p.book, p.from, to)
        save()
    }

    fun endFocus() {
        focus = null
        save()
    }

    fun removeLog(id: String) {
        logs = logs.filter { it.id != id }
        save()
    }

    fun importJson(text: String): Boolean {
        return try {
            val o = JSONObject(text.trim())
            val before = logs
            load(o)
            if (logs.isEmpty() && before.isNotEmpty() && (o.optJSONArray("logs")?.length() ?: 0) == 0) { logs = before; return false }
            save(); true
        } catch (e: Exception) { false }
    }

    fun syncAlarm() {
        val t = todayStr()
        val logged = logs.any { it.d == t }
        val nx = suggest(logs, t, len, low, 1).firstOrNull()
        val text = if (nx != null) "${nx.subject}, pages ${nx.from}-${nx.to}" else "Open the tracker"
        var mask = 0
        days.forEach { mask = mask or (1 shl it) }
        Sched.sp(ctx).edit()
            .putBoolean("enabled", alarmOn).putInt("start", start).putInt("quiet", quiet).putInt("rep", rep)
            .putInt("days", mask).putString("logged", if (logged) t else "").putString("next", text).apply()
        try { Sched.schedule(ctx) } catch (e: Exception) { }
        if (logged) (ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(AlarmReceiver.NOTIF_ID)
    }
}
