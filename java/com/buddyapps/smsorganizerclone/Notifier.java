package com.buddyapps.smsorganizerclone;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class Notifier {

    public static final String CH_MESSAGES = "messages";
    public static final String CH_REMINDERS = "reminders";
    public static final String CH_OTP = "otp";

    public static void ensureChannels(Context c) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        NotificationChannel m = new NotificationChannel(CH_MESSAGES, "Messages",
                NotificationManager.IMPORTANCE_HIGH);
        m.setDescription("New SMS messages");
        NotificationChannel r = new NotificationChannel(CH_REMINDERS, "Reminders",
                NotificationManager.IMPORTANCE_HIGH);
        r.setDescription("Bill and custom reminders");
        NotificationChannel o = new NotificationChannel(CH_OTP, "One-time codes",
                NotificationManager.IMPORTANCE_HIGH);
        o.setDescription("SMS codes, shown as a heads-up so they can be copied quickly");
        o.enableVibration(true);
        nm.createNotificationChannel(m);
        nm.createNotificationChannel(r);
        nm.createNotificationChannel(o);
    }

    private static PendingIntent open(Context c) {
        Intent i = new Intent(c, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(c, 0, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    public static void message(Context c, String sender, String body, long when) {
        ensureChannels(c);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        String otp = Classifier.otp(body);
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) b = new Notification.Builder(c, otp != null ? CH_OTP : CH_MESSAGES);
        else b = new Notification.Builder(c);
        String text = Util.ellipsize(body, 120);
        String big = body;
        if (otp != null) {
            // Show the code itself in the heads-up popup, not just the Copy OTP action.
            text = "OTP: " + otp + "  ·  " + text;
            big = "OTP: " + otp + "\n" + body;
        }
        b.setSmallIcon(R.drawable.ic_chat)
                .setContentTitle(sender)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(big))
                .setWhen(when)
                .setShowWhen(true)
                .setAutoCancel(true)
                .setCategory(Notification.CATEGORY_MESSAGE)
                .setPriority(Notification.PRIORITY_HIGH)
                .setContentIntent(open(c));
        if (otp != null) {
            Intent copy = new Intent(c, CopyOtpReceiver.class);
            copy.putExtra("otp", otp);
            PendingIntent pi = PendingIntent.getBroadcast(c, otp.hashCode(), copy,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            b.addAction(new Notification.Action.Builder(
                    android.graphics.drawable.Icon.createWithResource(c, R.drawable.ic_chat),
                    "Copy OTP", pi).build());
        }
        int id = (sender + "|" + when).hashCode();
        nm.notify(id, b.build());
    }

    public static void reminder(Context c, String id, String title, String subtitle, String amount) {
        ensureChannels(c);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) b = new Notification.Builder(c, CH_REMINDERS);
        else b = new Notification.Builder(c);
        String text = (amount == null || amount.isEmpty() ? "" : "₹ " + amount + " · ") + subtitle;
        b.setSmallIcon(R.drawable.ic_bell)
                .setContentTitle(title)
                .setContentText(Util.ellipsize(text, 120))
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setAutoCancel(true)
                .setContentIntent(open(c));
        nm.notify(id.hashCode(), b.build());
    }

    public static class CopyOtpReceiver extends android.content.BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            String otp = intent.getStringExtra("otp");
            if (otp == null) return;
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("OTP", otp));
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.cancelAll();
            android.widget.Toast.makeText(context, "OTP copied", android.widget.Toast.LENGTH_SHORT).show();
        }
    }
}
