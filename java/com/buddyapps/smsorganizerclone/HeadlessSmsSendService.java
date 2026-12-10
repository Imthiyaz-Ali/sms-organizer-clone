package com.buddyapps.smsorganizerclone;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

/**
 * Required so the app can be selected as the default SMS app (respond-via-message action).
 * We do not send quick responses from here; actual sends happen in MainActivity.
 */
public class HeadlessSmsSendService extends Service {
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
