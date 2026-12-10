package com.buddyapps.smsorganizerclone;

import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Telephony;
import android.telephony.SmsMessage;

public class SmsReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (action == null) return;
        boolean deliver = Telephony.Sms.Intents.SMS_DELIVER_ACTION.equals(action);
        boolean received = Telephony.Sms.Intents.SMS_RECEIVED_ACTION.equals(action);
        if (!deliver && !received) return;
        try {
            Bundle bundle = intent.getExtras();
            if (bundle == null) return;
            Object[] pdus = (Object[]) bundle.get("pdus");
            if (pdus == null) return;
            String format = bundle.getString("format");
            StringBuilder body = new StringBuilder();
            String from = null;
            long ts = System.currentTimeMillis();
            for (Object pdu : pdus) {
                SmsMessage msg = SmsMessage.createFromPdu((byte[]) pdu, format);
                if (msg == null) continue;
                if (from == null) from = msg.getOriginatingAddress();
                if (msg.getMessageBody() != null) body.append(msg.getMessageBody());
                if (msg.getTimestampMillis() > 0) ts = msg.getTimestampMillis();
            }
            String text = body.toString();
            if (text.isEmpty()) return;
            String sender = from == null ? "SMS" : from;

            // When this app is the default SMS app, SMS_DELIVER is the only broadcast and
            // we must write the message to the system SMS provider so it appears in the inbox.
            // When not default, the system writes the inbox and sends SMS_RECEIVED instead.
            if (deliver) {
                writeInbox(context, sender, text, ts);
            }

            // Avoid double-notifying if we ever receive both.
            boolean isDefault = Util.isDefaultSmsApp(context);
            if (deliver || !isDefault) {
                Notifier.message(context, sender, text, ts);
            }
        } catch (Exception ignored) {
        }
    }

    private void writeInbox(Context context, String address, String body, long ts) {
        try {
            ContentValues v = new ContentValues();
            v.put(Telephony.Sms.ADDRESS, address);
            v.put(Telephony.Sms.BODY, body);
            v.put(Telephony.Sms.DATE, ts);
            v.put(Telephony.Sms.READ, 0);
            v.put(Telephony.Sms.SEEN, 0);
            context.getContentResolver().insert(Telephony.Sms.Inbox.CONTENT_URI, v);
        } catch (Exception ignored) {
            // No write access unless we are the default SMS app; ignore.
        }
    }
}
