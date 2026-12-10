package com.buddyapps.smsorganizerclone;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String id = intent.getStringExtra("id");
        String title = intent.getStringExtra("title");
        String subtitle = intent.getStringExtra("subtitle");
        String amount = intent.getStringExtra("amount");
        if (title == null) title = "Reminder";
        Notifier.reminder(context, id == null ? "reminder" : id, title,
                subtitle == null ? "" : subtitle, amount == null ? "" : amount);
    }
}
