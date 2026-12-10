package com.buddyapps.smsorganizerclone;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Required stub so the app is eligible as the default SMS app.
 * MMS is not parsed/displayed; this only satisfies the platform requirement.
 */
public class MmsReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        // No-op: MMS handling not implemented.
    }
}
