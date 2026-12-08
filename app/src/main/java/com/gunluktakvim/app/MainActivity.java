package com.gunluktakvim.app;

import android.app.Activity;
import android.content.ContentUris;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CalendarContract;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Ikonu guncelle ve gece yarisi alarmini kur
        IconUpdater.update(this);
        IconUpdater.scheduleNext(this);

        openDefaultCalendar();
        finish();
    }

    private void openDefaultCalendar() {
        // 1) Varsayilan takvim uygulamasi
        try {
            Intent i = Intent.makeMainSelectorActivity(
                    Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            return;
        } catch (Exception ignored) { }

        // 2) Yedek: bugunun takvim goruntusu
        try {
            Uri.Builder b = CalendarContract.CONTENT_URI.buildUpon().appendPath("time");
            ContentUris.appendId(b, System.currentTimeMillis());
            Intent i = new Intent(Intent.ACTION_VIEW).setData(b.build());
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            return;
        } catch (Exception ignored) { }

        Toast.makeText(this, "Takvim uygulaması bulunamadı", Toast.LENGTH_LONG).show();
    }
}
