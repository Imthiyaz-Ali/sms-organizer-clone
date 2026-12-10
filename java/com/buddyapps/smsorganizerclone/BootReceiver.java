package com.buddyapps.smsorganizerclone;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Store store = new Store(context);
        for (Models.Reminder r : store.manualReminders()) {
            if (!r.done) ReminderScheduler.schedule(context, r);
        }
    }
}
