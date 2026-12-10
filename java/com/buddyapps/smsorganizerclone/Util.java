package com.buddyapps.smsorganizerclone;

import android.content.Context;
import android.os.Build;
import android.provider.Telephony;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class Util {

    public static final Locale LOC = new Locale("en", "IN");

    public static String time(long millis) {
        return new SimpleDateFormat("h:mm a", LOC).format(new Date(millis));
    }

    public static String dayLabel(long millis) {
        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int doy = c.get(Calendar.DAY_OF_YEAR);
        c.setTimeInMillis(millis);
        if (c.get(Calendar.YEAR) == year && c.get(Calendar.DAY_OF_YEAR) == doy) return "Today";
        c.add(Calendar.DAY_OF_YEAR, 1);
        if (c.get(Calendar.YEAR) == year && c.get(Calendar.DAY_OF_YEAR) == doy) return "Tomorrow";
        c.add(Calendar.DAY_OF_YEAR, -2);
        if (c.get(Calendar.YEAR) == year && c.get(Calendar.DAY_OF_YEAR) == doy) return "Yesterday";
        return new SimpleDateFormat("dd MMMM yyyy", LOC).format(new Date(millis));
    }

    public static String listStamp(long millis) {
        Calendar now = Calendar.getInstance();
        Calendar t = Calendar.getInstance();
        t.setTimeInMillis(millis);
        if (now.get(Calendar.YEAR) == t.get(Calendar.YEAR) && now.get(Calendar.DAY_OF_YEAR) == t.get(Calendar.DAY_OF_YEAR)) {
            return time(millis);
        }
        if (now.get(Calendar.YEAR) == t.get(Calendar.YEAR)) {
            return new SimpleDateFormat("dd MMM", LOC).format(new Date(millis));
        }
        return new SimpleDateFormat("dd/MM/yy", LOC).format(new Date(millis));
    }

    public static String fullDate(long millis) {
        return new SimpleDateFormat("dd MMM yyyy", LOC).format(new Date(millis));
    }

    public static String shortDate(long millis) {
        return new SimpleDateFormat("dd MMM", LOC).format(new Date(millis));
    }

    public static boolean isDefaultSmsApp(Context ctx) {
        if (Build.VERSION.SDK_INT < 19) return true;
        try {
            String pkg = Telephony.Sms.getDefaultSmsPackage(ctx);
            return ctx.getPackageName().equals(pkg);
        } catch (Exception e) {
            return false;
        }
    }

    public static String money(double v) {
        boolean neg = v < 0;
        v = Math.abs(v);
        String raw = String.format(Locale.US, "%.2f", v);
        String[] parts = raw.split("\\.");
        String whole = parts[0];
        String frac = parts.length > 1 ? parts[1] : "00";
        String grouped = indianGroup(whole);
        String f = (frac.equals("00") ? "" : "." + frac);
        return (neg ? "-" : "") + "₹ " + grouped + f;
    }

    private static String indianGroup(String whole) {
        if (whole.length() <= 3) return whole;
        String last3 = whole.substring(whole.length() - 3);
        String rest = whole.substring(0, whole.length() - 3);
        StringBuilder sb = new StringBuilder();
        int i = rest.length();
        while (i > 2) {
            sb.insert(0, "," + rest.substring(i - 2, i));
            i -= 2;
        }
        if (i > 0) sb.insert(0, rest.substring(0, i));
        return sb.toString() + "," + last3;
    }

    public static String initials(String s) {
        if (s == null) return "?";
        String t = s.trim();
        if (t.isEmpty()) return "?";
        char c = t.charAt(0);
        if (Character.isDigit(c)) return "#";
        return String.valueOf(Character.toUpperCase(c));
    }

    public static String digits(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isDigit(c)) b.append(c);
        }
        return b.toString();
    }

    public static String last10(String s) {
        String d = digits(s);
        return d.length() > 10 ? d.substring(d.length() - 10) : d;
    }

    public static String ellipsize(String s, int max) {
        if (s == null) return "";
        String t = s.replace('\n', ' ').trim();
        return t.length() > max ? t.substring(0, max - 1) + "…" : t;
    }
}
