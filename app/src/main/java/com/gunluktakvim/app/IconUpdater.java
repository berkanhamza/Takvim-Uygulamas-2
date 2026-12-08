package com.gunluktakvim.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

import java.util.Calendar;

public class IconUpdater {

    private static final String PKG = "com.gunluktakvim.app";

    /** Bugunun (hafta gunu + ay gunu) simgesini acar, digerlerini kapatir. */
    public static void update(Context ctx) {
        PackageManager pm = ctx.getPackageManager();
        Calendar now = Calendar.getInstance();
        int day = now.get(Calendar.DAY_OF_MONTH);
        // Pazartesi=1 ... Pazar=7
        int wd = (now.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1;

        // Once bugunku ikonu ac (hic ikon kalmama riskine karsi)
        setState(pm, wd, day, PackageManager.COMPONENT_ENABLED_STATE_ENABLED);

        for (int w = 1; w <= 7; w++) {
            for (int d = 1; d <= 31; d++) {
                if (w != wd || d != day) {
                    setState(pm, w, d, PackageManager.COMPONENT_ENABLED_STATE_DISABLED);
                }
            }
        }
    }

    private static void setState(PackageManager pm, int wd, int day, int state) {
        ComponentName cn = new ComponentName(PKG, PKG + ".W" + wd + "D" + day);
        if (pm.getComponentEnabledSetting(cn) != state) {
            pm.setComponentEnabledSetting(cn, state, PackageManager.DONT_KILL_APP);
        }
    }

    /** Bir sonraki gece yarisi (00:00:05) icin alarm kurar. */
    public static void scheduleNext(Context ctx) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        Calendar t = Calendar.getInstance();
        t.add(Calendar.DAY_OF_MONTH, 1);
        t.set(Calendar.HOUR_OF_DAY, 0);
        t.set(Calendar.MINUTE, 0);
        t.set(Calendar.SECOND, 5);
        t.set(Calendar.MILLISECOND, 0);

        Intent i = new Intent(ctx, DayReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(
                ctx, 0, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        try {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t.getTimeInMillis(), pi);
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t.getTimeInMillis(), pi);
        }
    }
}
