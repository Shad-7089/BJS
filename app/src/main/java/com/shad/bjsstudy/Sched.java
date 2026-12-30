package com.shad.bjsstudy;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import java.util.Calendar;

final class Sched {
    private Sched() {}

    static SharedPreferences sp(Context c) { return c.getSharedPreferences("cfg", 0); }

    static String ymd(Calendar c) {
        return c.get(Calendar.YEAR) + "-" + String.format("%02d", c.get(Calendar.MONTH) + 1)
                + "-" + String.format("%02d", c.get(Calendar.DAY_OF_MONTH));
    }

    /** Next alarm time in ms after nowMs, or -1 when none. */
    static long next(SharedPreferences s, long nowMs) {
        if (!s.getBoolean("enabled", false)) return -1;
        int start = s.getInt("start", 18 * 60);
        int quiet = s.getInt("quiet", 23 * 60);
        int rep = Math.max(15, s.getInt("rep", 45));
        int mask = s.getInt("days", 127);
        if (quiet < start) quiet = Math.min(24 * 60 - 1, start + 120);
        String logged = s.getString("logged", "");
        Calendar now = Calendar.getInstance();
        now.setTimeInMillis(nowMs);
        for (int off = 0; off < 8; off++) {
            Calendar d = (Calendar) now.clone();
            d.add(Calendar.DAY_OF_YEAR, off);
            int dow = d.get(Calendar.DAY_OF_WEEK) - 1;
            if ((mask & (1 << dow)) == 0) continue;
            if (ymd(d).equals(logged)) continue;
            for (int t = start; t <= quiet; t += rep) {
                Calendar x = (Calendar) d.clone();
                x.set(Calendar.HOUR_OF_DAY, t / 60);
                x.set(Calendar.MINUTE, t % 60);
                x.set(Calendar.SECOND, 0);
                x.set(Calendar.MILLISECOND, 0);
                if (x.getTimeInMillis() > nowMs + 1000) return x.getTimeInMillis();
            }
        }
        return -1;
    }

    static PendingIntent alarmIntent(Context c) {
        Intent i = new Intent(c, AlarmReceiver.class);
        return PendingIntent.getBroadcast(c, 1, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static PendingIntent openIntent(Context c) {
        Intent i = new Intent(c, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(c, 2, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void schedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = alarmIntent(c);
        long t = next(sp(c), System.currentTimeMillis());
        if (t < 0) { am.cancel(pi); return; }
        // setAlarmClock needs no special permission and fires on time even in Doze.
        try {
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(t, openIntent(c)), pi);
        } catch (SecurityException e) {
            // Exact alarms not allowed: fall back to an inexact alarm instead of crashing.
            try { am.set(AlarmManager.RTC_WAKEUP, t, pi); } catch (Exception ignored) { }
        }
    }
}
