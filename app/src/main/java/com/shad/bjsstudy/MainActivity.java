package com.shad.bjsstudy;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private WebView web;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
        web = new WebView(this);
        setContentView(web);
        WebSettings ws = web.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new Bridge(), "Android");
        web.loadUrl("file:///android_asset/index.html");
        Sched.schedule(this);
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
    }

    @Override
    public void onBackPressed() {
        moveTaskToBack(true);
    }

    private class Bridge {
        @JavascriptInterface
        public void configure(String json) {
            try {
                JSONObject o = new JSONObject(json);
                SharedPreferences.Editor e = Sched.sp(MainActivity.this).edit();
                e.putBoolean("enabled", o.optBoolean("enabled", false));
                e.putInt("start", mins(o.optString("start", "18:00"), 18 * 60));
                e.putInt("quiet", mins(o.optString("quiet", "23:00"), 23 * 60));
                e.putInt("rep", o.optInt("rep", 45));
                int mask = 0;
                JSONArray d = o.optJSONArray("days");
                if (d != null) for (int i = 0; i < d.length(); i++) mask |= 1 << d.getInt(i);
                e.putInt("days", mask);
                e.putString("logged", o.optString("logged", ""));
                e.putString("next", o.optString("next", "Open the tracker"));
                e.apply();
                Sched.schedule(MainActivity.this);
                if (!o.optString("logged", "").isEmpty()) {
                    ((NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE)).cancel(AlarmReceiver.NOTIF_ID);
                }
            } catch (Exception ignored) { }
        }

        @JavascriptInterface
        public void test() {
            new Handler(Looper.getMainLooper()).postDelayed(
                    () -> AlarmReceiver.ring(MainActivity.this, Sched.sp(MainActivity.this).getString("next", "Test alarm")), 5000);
        }

        @JavascriptInterface
        public String notifStatus() {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            return nm.areNotificationsEnabled() ? "Allowed" : "Blocked";
        }

        @JavascriptInterface
        public void requestNotif() {
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT >= 33) {
                    requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
                }
            });
        }

        @JavascriptInterface
        public void share(String name, String data) {
            runOnUiThread(() -> {
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("text/plain");
                i.putExtra(Intent.EXTRA_SUBJECT, name);
                i.putExtra(Intent.EXTRA_TEXT, data);
                startActivity(Intent.createChooser(i, name));
            });
        }
    }

    private static int mins(String hm, int def) {
        try {
            String[] p = hm.split(":");
            return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
        } catch (Exception e) {
            return def;
        }
    }
}
