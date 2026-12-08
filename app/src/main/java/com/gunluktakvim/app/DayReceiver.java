package com.gunluktakvim.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class DayReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        IconUpdater.update(context);
        IconUpdater.scheduleNext(context);
    }
}
