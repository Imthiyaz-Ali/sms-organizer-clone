package com.buddyapps.smsorganizerclone;

public class Models {

    public static final int PERSONAL = 0;
    public static final int TRANSACTION = 1;
    public static final int PROMOTION = 2;

    public static class Message {
        public long id;
        public long threadId;
        public String address = "";
        public String body = "";
        public long date;
        public boolean read;
        public boolean sent;
        public int category = PERSONAL;
    }

    public static class Conversation {
        public long threadId;
        public String address = "";
        public String display = "";
        public String snippet = "";
        public long date;
        public int unread;
        public int category = PERSONAL;
        public int count;
    }

    public static class Transaction {
        public long id;
        public long date;
        public String body = "";
        public String bank = "";
        public String account = "";
        public double amount;
        public boolean debit;
        public String tag = "";
        public String merchant = "";
        public String category = "";
        public boolean manual;
    }

    public static class Account {
        public String bank = "";
        public String last4 = "";
        public String kind = "Account"; // Account, Debit Card, Credit Card
        public double balance;
        public boolean hasBalance;
        public long updatedAt;
        public String balanceLabel = "Avbl bal";
    }

    public static class Reminder {
        public String id = "";
        public String title = "";
        public String subtitle = "";
        public String bank = "";
        public String amount = "";
        public long dueAt;
        public long messageId;
        public boolean auto;
        public boolean done;
        public boolean notified;
    }
}
