package com.shad.bjsstudy;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import java.util.Calendar;

public class AlarmReceiver extends BroadcastReceiver {
    static final String CHANNEL = "study_alarm";
    static final int NOTIF_ID = 77;

    @Override
    public void onReceive(Context ctx, Intent intent) {
        boolean test = intent != null && intent.getBooleanExtra("test", false);
        SharedPreferences s = Sched.sp(ctx);
        String today = Sched.ymd(Calendar.getInstance());
        boolean doneToday = today.equals(s.getString("logged", ""));
        if (test || !doneToday) ring(ctx, s.getString("next", "Open the tracker"));
        if (!test) Sched.schedule(ctx);
    }

    static void ring(Context ctx, String text) {
        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        Uri sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        if (sound == null) sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        NotificationChannel ch = new NotificationChannel(CHANNEL, "Study alarm", NotificationManager.IMPORTANCE_HIGH);
        ch.setSound(sound, new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
        ch.enableVibration(true);
        ch.setVibrationPattern(new long[]{0, 800, 500, 800, 500, 800});
        ch.setBypassDnd(true);
        ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        nm.createNotificationChannel(ch);

        Notification n = new Notification.Builder(ctx, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("Time to study")
                .setContentText(text)
                .setCategory(Notification.CATEGORY_ALARM)
                .setAutoCancel(true)
                .setTimeoutAfter(10 * 60 * 1000)
                .setContentIntent(Sched.openIntent(ctx))
                .setFullScreenIntent(Sched.openIntent(ctx), true)
                .build();
        n.flags |= Notification.FLAG_INSISTENT;
        nm.notify(NOTIF_ID, n);
    }
}
