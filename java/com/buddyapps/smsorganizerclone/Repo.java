package com.buddyapps.smsorganizerclone;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.ContactsContract;
import android.provider.Telephony;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Repo {

    public final List<Models.Message> messages = new ArrayList<>();
    public final List<Models.Conversation> conversations = new ArrayList<>();
    public final Map<String, String> contactNames = new HashMap<>();

    public static Repo load(Context ctx) {
        Repo r = new Repo();
        r.loadContacts(ctx);
        r.loadSms(ctx);
        r.buildConversations();
        return r;
    }

    private void loadContacts(Context ctx) {
        try {
            ContentResolver cr = ctx.getContentResolver();
            Cursor c = cr.query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    new String[]{ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                            ContactsContract.CommonDataKinds.Phone.NUMBER},
                    null, null, null);
            if (c != null) {
                while (c.moveToNext()) {
                    String name = c.getString(0);
                    String number = c.getString(1);
                    String key = Util.last10(number);
                    if (!key.isEmpty() && name != null && !contactNames.containsKey(key)) {
                        contactNames.put(key, name);
                    }
                }
                c.close();
            }
        } catch (Exception ignored) {
        }
    }

    private void loadSms(Context ctx) {
        Uri uri = Uri.parse("content://sms");
        String[] proj = {Telephony.Sms._ID, Telephony.Sms.THREAD_ID, Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY, Telephony.Sms.DATE, Telephony.Sms.READ, Telephony.Sms.TYPE};
        Cursor c = null;
        try {
            c = ctx.getContentResolver().query(uri, proj, null, null, "date DESC");
            if (c == null) return;
            int n = 0;
            while (c.moveToNext() && n < 8000) {
                Models.Message m = new Models.Message();
                m.id = c.getLong(0);
                m.threadId = c.getLong(1);
                m.address = c.getString(2) == null ? "" : c.getString(2);
                m.body = c.getString(3) == null ? "" : c.getString(3);
                m.date = c.getLong(4);
                m.read = c.getInt(5) == 1;
                int type = c.getInt(6);
                m.sent = type == Telephony.Sms.MESSAGE_TYPE_SENT;
                m.category = Classifier.category(m.address, m.body);
                messages.add(m);
                n++;
            }
        } catch (Exception ignored) {
        } finally {
            if (c != null) c.close();
        }
    }

    private void buildConversations() {
        Map<Long, Models.Conversation> map = new LinkedHashMap<>();
        for (Models.Message m : messages) {
            Models.Conversation c = map.get(m.threadId);
            if (c == null) {
                c = new Models.Conversation();
                c.threadId = m.threadId;
                c.address = m.address;
                c.date = m.date;
                c.snippet = m.body;
                c.category = m.category;
                c.display = displayName(m.address);
                map.put(m.threadId, c);
            }
            c.count++;
            if (!m.sent && !m.read) c.unread++;
        }
        conversations.addAll(map.values());
        Collections.sort(conversations, new Comparator<Models.Conversation>() {
            @Override
            public int compare(Models.Conversation a, Models.Conversation b) {
                return Long.compare(b.date, a.date);
            }
        });
    }

    public String displayName(String address) {
        String name = contactNames.get(Util.last10(address));
        if (name != null && !name.isEmpty()) return name;
        if (address == null || address.isEmpty()) return "Unknown";
        return Classifier.senderTag(address);
    }

    public int unreadFor(Models.Conversation c, Store store) {
        long readAt = store.readAt(c.threadId);
        int n = 0;
        for (Models.Message m : messages) {
            if (m.threadId != c.threadId) continue;
            if (m.sent || m.read) continue;
            if (m.date > readAt) n++;
        }
        return n;
    }

    public int unreadCountForCategory(int category, Store store) {
        int n = 0;
        for (Models.Conversation c : conversationsFor(category, store)) n += unreadFor(c, store);
        return n;
    }

    public List<Models.Conversation> conversationsFor(int category, Store store) {
        List<Models.Conversation> out = new ArrayList<>();
        for (Models.Conversation c : conversations) {
            if (store.isArchived(c.threadId)) continue;
            if (store.isBlocked(c.address)) continue;
            if (c.category != category) continue;
            out.add(c);
        }
        return out;
    }

    public List<Models.Message> messagesFor(long threadId) {
        List<Models.Message> out = new ArrayList<>();
        for (Models.Message m : messages) if (m.threadId == threadId) out.add(m);
        Collections.reverse(out);
        return out;
    }

    public List<Models.Transaction> transactions() {
        List<Models.Transaction> out = new ArrayList<>();
        for (Models.Message m : messages) {
            Models.Transaction t = Classifier.transaction(m);
            if (t != null) out.add(t);
        }
        Collections.sort(out, new Comparator<Models.Transaction>() {
            @Override
            public int compare(Models.Transaction a, Models.Transaction b) {
                return Long.compare(b.date, a.date);
            }
        });
        return out;
    }

    public List<Models.Transaction> moneyTransactions(Store store) {
        List<Models.Transaction> out = transactions();
        for (Models.Transaction t : out) {
            String override = store.categoryOverride(t.merchant);
            if (!override.isEmpty()) t.category = override;
        }
        out.addAll(store.manualTransactions());
        Collections.sort(out, new Comparator<Models.Transaction>() {
            @Override
            public int compare(Models.Transaction a, Models.Transaction b) {
                return Long.compare(b.date, a.date);
            }
        });
        return out;
    }

    public List<Models.Account> accounts() {
        Map<String, Models.Account> map = new LinkedHashMap<>();
        for (Models.Message m : messages) {
            Models.Account a = Classifier.accountFrom(m);
            if (a == null) continue;
            String key = a.bank + "|" + a.last4;
            Models.Account old = map.get(key);
            if (old == null || a.updatedAt > old.updatedAt) {
                if (old != null && old.kind != null && !old.kind.equals("Account")) a.kind = old.kind;
                map.put(key, a);
            }
        }
        List<Models.Account> out = new ArrayList<>(map.values());
        Collections.sort(out, new Comparator<Models.Account>() {
            @Override
            public int compare(Models.Account a, Models.Account b) {
                return Long.compare(b.updatedAt, a.updatedAt);
            }
        });
        return out;
    }

    public List<Models.Reminder> autoReminders(Store store) {
        Map<String, Models.Reminder> map = new LinkedHashMap<>();
        for (Models.Message m : messages) {
            Models.Reminder r = Classifier.reminderFrom(m);
            if (r == null) continue;
            if (store.isDismissed(r.id)) continue;
            map.put(r.id, r);
        }
        List<Models.Reminder> out = new ArrayList<>(map.values());
        Collections.sort(out, new Comparator<Models.Reminder>() {
            @Override
            public int compare(Models.Reminder a, Models.Reminder b) {
                return Long.compare(a.dueAt, b.dueAt);
            }
        });
        return out;
    }

    public List<Models.Conversation> archived(Store store) {
        List<Models.Conversation> out = new ArrayList<>();
        for (Models.Conversation c : conversations) if (store.isArchived(c.threadId)) out.add(c);
        return out;
    }

    public List<Models.Conversation> blocked(Store store) {
        List<Models.Conversation> out = new ArrayList<>();
        for (Models.Conversation c : conversations) if (store.isBlocked(c.address)) out.add(c);
        return out;
    }
}
