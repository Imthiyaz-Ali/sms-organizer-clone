package com.buddyapps.smsorganizerclone;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Store {

    private final SharedPreferences sp;

    public Store(Context c) {
        sp = c.getSharedPreferences("smsorg", Context.MODE_PRIVATE);
    }

    public Set<String> strings(String key) {
        return new HashSet<>(sp.getStringSet(key, new HashSet<String>()));
    }

    public void addString(String key, String v) {
        Set<String> s = strings(key);
        s.add(v);
        sp.edit().putStringSet(key, s).apply();
    }

    public void removeString(String key, String v) {
        Set<String> s = strings(key);
        s.remove(v);
        sp.edit().putStringSet(key, s).apply();
    }

    public boolean has(String key, String v) {
        return strings(key).contains(v);
    }

    public boolean isArchived(long threadId) {
        return has("archived", String.valueOf(threadId));
    }

    public void setArchived(long threadId, boolean on) {
        if (on) addString("archived", String.valueOf(threadId));
        else removeString("archived", String.valueOf(threadId));
    }

    public boolean isBlocked(String address) {
        return has("blocked", address == null ? "" : address);
    }

    public void setBlocked(String address, boolean on) {
        if (on) addString("blocked", address);
        else removeString("blocked", address);
    }

    public long readAt(long threadId) {
        return sp.getLong("readat_" + threadId, 0L);
    }

    public void markRead(long threadId, long time) {
        sp.edit().putLong("readat_" + threadId, time).apply();
    }

    public void markAllRead(List<Models.Conversation> list) {
        SharedPreferences.Editor e = sp.edit();
        long now = System.currentTimeMillis();
        for (Models.Conversation c : list) e.putLong("readat_" + c.threadId, now);
        e.apply();
    }

    public boolean showBalance() {
        return sp.getBoolean("show_balance", false);
    }

    public void setShowBalance(boolean on) {
        sp.edit().putBoolean("show_balance", on).apply();
    }

    public boolean unreadOnly() {
        return sp.getBoolean("unread_only", false);
    }

    public void setUnreadOnly(boolean on) {
        sp.edit().putBoolean("unread_only", on).apply();
    }

    public boolean seeded() {
        return sp.getBoolean("seeded", false);
    }

    public void setSeeded() {
        sp.edit().putBoolean("seeded", true).apply();
    }

    public boolean isDismissed(String id) {
        return has("dismissed", id);
    }

    public void dismiss(String id) {
        addString("dismissed", id);
    }

    public List<Models.Reminder> manualReminders() {
        List<Models.Reminder> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(sp.getString("manual", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Models.Reminder r = new Models.Reminder();
                r.id = o.optString("id");
                r.title = o.optString("title");
                r.subtitle = o.optString("subtitle");
                r.dueAt = o.optLong("due");
                r.auto = false;
                r.done = o.optBoolean("done");
                r.bank = "Reminder";
                out.add(r);
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    public void saveManual(List<Models.Reminder> list) {
        JSONArray arr = new JSONArray();
        try {
            for (Models.Reminder r : list) {
                if (r.auto) continue;
                JSONObject o = new JSONObject();
                o.put("id", r.id);
                o.put("title", r.title);
                o.put("subtitle", r.subtitle);
                o.put("due", r.dueAt);
                o.put("done", r.done);
                arr.put(o);
            }
        } catch (Exception ignored) {
        }
        sp.edit().putString("manual", arr.toString()).apply();
    }

    public int lastTab() {
        return sp.getInt("last_tab", 0);
    }

    public void setLastTab(int t) {
        sp.edit().putInt("last_tab", t).apply();
    }

    public int lastCategory() {
        return sp.getInt("last_category", Models.PERSONAL);
    }

    public void setLastCategory(int c) {
        sp.edit().putInt("last_category", c).apply();
    }

    // ---------- money manager ----------

    public double monthlyBudget() {
        return sp.getFloat("monthly_budget", 0f);
    }

    public void setMonthlyBudget(double v) {
        if (v <= 0) sp.edit().remove("monthly_budget").apply();
        else sp.edit().putFloat("monthly_budget", (float) v).apply();
    }

    public java.util.Map<String, Double> categoryBudgets() {
        java.util.Map<String, Double> out = new java.util.HashMap<>();
        try {
            JSONObject o = new JSONObject(sp.getString("category_budgets", "{}"));
            java.util.Iterator<String> keys = o.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                double v = o.optDouble(k, 0);
                if (v > 0) out.put(k, v);
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    public void setCategoryBudget(String category, double v) {
        java.util.Map<String, Double> m = categoryBudgets();
        if (v <= 0) m.remove(category);
        else m.put(category, v);
        JSONObject o = new JSONObject();
        try {
            for (java.util.Map.Entry<String, Double> e : m.entrySet()) o.put(e.getKey(), e.getValue());
        } catch (Exception ignored) {
        }
        sp.edit().putString("category_budgets", o.toString()).apply();
    }

    public String categoryOverride(String merchant) {
        if (merchant == null || merchant.isEmpty()) return "";
        try {
            JSONObject o = new JSONObject(sp.getString("merchant_categories", "{}"));
            return o.optString(merchant.trim().toLowerCase(java.util.Locale.US), "");
        } catch (Exception e) {
            return "";
        }
    }

    public void setCategoryOverride(String merchant, String category) {
        if (merchant == null || merchant.isEmpty()) return;
        try {
            JSONObject o = new JSONObject(sp.getString("merchant_categories", "{}"));
            if (category == null || category.isEmpty()) o.remove(merchant.trim().toLowerCase(java.util.Locale.US));
            else o.put(merchant.trim().toLowerCase(java.util.Locale.US), category);
            sp.edit().putString("merchant_categories", o.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    public List<Models.Transaction> manualTransactions() {
        List<Models.Transaction> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(sp.getString("manual_txns", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Models.Transaction t = new Models.Transaction();
                t.id = o.optLong("id", System.currentTimeMillis());
                t.date = o.optLong("date", System.currentTimeMillis());
                t.amount = o.optDouble("amount", 0);
                t.debit = o.optBoolean("debit", true);
                t.body = o.optString("note", "");
                t.merchant = o.optString("note", "");
                t.category = o.optString("category", t.debit ? "Unknown" : "Income");
                t.bank = "Manual";
                t.manual = true;
                out.add(t);
            }
        } catch (Exception ignored) {
        }
        return out;
    }

    public void saveManualTransactions(List<Models.Transaction> list) {
        JSONArray arr = new JSONArray();
        try {
            for (Models.Transaction t : list) {
                if (!t.manual) continue;
                JSONObject o = new JSONObject();
                o.put("id", t.id);
                o.put("date", t.date);
                o.put("amount", t.amount);
                o.put("debit", t.debit);
                o.put("note", t.body);
                o.put("category", t.category);
                arr.put(o);
            }
        } catch (Exception ignored) {
        }
        sp.edit().putString("manual_txns", arr.toString()).apply();
    }

    public void addManualTransaction(Models.Transaction t) {
        List<Models.Transaction> list = manualTransactions();
        list.add(t);
        saveManualTransactions(list);
    }

    public boolean pillHidden() {
        return sp.getBoolean("pill_hidden", false);
    }
}
