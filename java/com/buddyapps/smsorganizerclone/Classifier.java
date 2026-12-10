package com.buddyapps.smsorganizerclone;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Classifier {

    private static final String[] TXN_WORDS = {
            "debited", "credited", "withdrawn", "deposited", "a/c", "acct", "account", "upi", "imps",
            "neft", "rtgs", "balance", "avl", "txn", "transaction", "spent", "emi", "bill", "paid",
            "payment", "refund", "statement", "due", "otp", "one time password", "verification code",
            "card ending", "limit", "minimum due", "premium", "renewal", "autopay", "mandate",
            "salary", "cashback credited", "charged", "bank"
    };

    private static final String[] PROMO_WORDS = {
            "offer", "offers", "discount", "sale", "coupon", "% off", "flat off", "cashback", "deal",
            "unsubscribe", "shop now", "buy now", "limited time", "t&c", "tnc", "promo", "free",
            "win ", "winner", "apply now", "download", "click here", "starting at", "lowest",
            "gift", "subscribe", "save ", "savings", "exclusive", "hurry", "last chance", "trial",
            "rewards", "points", "voucher", "festive", "mega", "combo", "assured"
    };

    private static final String[][] BANKS = {
            {"ICICI", "ICICI"}, {"HDFC", "HDFC"}, {"SBI", "SBI"}, {"STATE BANK", "SBI"},
            {"AXIS", "Axis"}, {"KOTAK", "Kotak"}, {"YES BANK", "YES"}, {"YESBNK", "YES"},
            {"IDFC", "IDFC"}, {"INDUSIND", "IndusInd"}, {"PNB", "PNB"}, {"BANK OF BARODA", "BOB"},
            {"CANARA", "Canara"}, {"UNION BANK", "Union"}, {"IDBI", "IDBI"}, {"RBL", "RBL"},
            {"FEDERAL", "Federal"}, {"CITI", "Citi"}, {"HSBC", "HSBC"}, {"DBS", "DBS"},
            {"AU SMALL", "AU"}, {"JUPITER", "Jupiter"}, {"FIBE", "Fi"}, {"SLICE", "Slice"},
            {"PAYTM", "Paytm"}, {"PHONEPE", "PhonePe"}, {"GOOGLE PAY", "GPay"}, {"GPAY", "GPay"},
            {"CRED", "CRED"}, {"AMEX", "Amex"}, {"AMERICAN EXPRESS", "Amex"}, {"ONE CARD", "OneCard"},
            {"BAJAJ", "Bajaj"}, {"TATA", "Tata"}, {"AIRTEL", "Airtel"}, {"JIO", "Jio"},
            {"VI ", "Vi"}, {"VODAFONE", "Vi"}, {"IDEA", "Vi"}, {"BSNL", "BSNL"},
            {"AMAZON", "Amazon"}, {"FLIPKART", "Flipkart"}, {"SWIGGY", "Swiggy"}, {"ZOMATO", "Zomato"},
            {"IRCTC", "IRCTC"}, {"MAKEMYTRIP", "MakeMyTrip"}, {"INDIGO", "IndiGo"},
            {"RAZORPAY", "Razorpay"}, {"ZEPTO", "Zepto"}, {"BLINKIT", "Blinkit"},
            {"MYNTRA", "Myntra"}, {"AJIO", "AJIO"}, {"NYKA", "Nykaa"}
    };

    private static final Pattern AMOUNT = Pattern.compile(
            "(?i)(?:rs\\.?|inr|₹)\\s*([0-9][0-9,]*(?:\\.[0-9]{1,2})?)");

    private static final Pattern ACCOUNT = Pattern.compile(
            "(?i)(?:a/c|acct|account|card|xx+|x{2,}|\\*{2,})\\s*(?:no\\.?|number)?\\s*(?:ending|ending with|xx+|x{2,}|\\*{2,}|\\s)*([0-9]{3,4})");

    private static final Pattern OTP = Pattern.compile(
            "(?i)(?:otp|one[ -]?time[ -]?password|verification code|code|pin)[\\s\\S]{0,60}?([0-9]{4,8})\\b");

    private static final Pattern BALANCE = Pattern.compile(
            "(?i)(?:avl\\.?\\s*(?:bal|limit)?|available\\s*balance|bal(?:ance)?|limit)\\s*(?:is|:)?\\s*(?:rs\\.?|inr|₹)\\s*([0-9][0-9,]*(?:\\.[0-9]{1,2})?)");

    private static final Pattern DUE_DATE = Pattern.compile(
            "(?i)(?:due|pay|payment|renewal|expires?|valid till|before)\\D{0,25}?(\\d{1,2})[-/ ]([a-z]{3,9}|\\d{1,2})[-/ ](\\d{2,4})");

    private static final Pattern DUE_DATE_2 = Pattern.compile(
            "(?i)(\\d{1,2})(?:st|nd|rd|th)?\\s+(jan|feb|mar|apr|may|jun|jul|aug|sep|oct|nov|dec)[a-z]*\\s*(\\d{4})?");

    public static final String[] SPEND_CATEGORIES = {
            "Food & Drinks", "Groceries", "Shopping", "Fuel", "Travel", "Bills & EMI",
            "Entertainment", "Health", "Cash", "Transfer", "Income", "Other", "Unknown"
    };

    private static final Pattern MERCHANT_AT = Pattern.compile(
            "(?i)\\bat\\s+([A-Za-z0-9][A-Za-z0-9@&._'\\- ]{2,32}?)(?=\\s+(?:on|via|using|ref|upi|for|with|from|towards)\\b|\\s+of\\s+(?:rs|inr|₹)|\\s*[.,;(]|$)");
    private static final Pattern MERCHANT_TO = Pattern.compile(
            "(?i)\\b(?:paid to|sent to|payment to|trf to|transfer to|to)\\s+([A-Za-z0-9][A-Za-z0-9@&._'\\- ]{2,32}?)(?=\\s+(?:on|via|using|ref|upi|for|with|from|towards)\\b|\\s*[.,;(]|$)");
    private static final Pattern MERCHANT_VPA = Pattern.compile(
            "(?i)\\b([a-z][a-z0-9._\\-]{2,}@[a-z]{2,})\\b");
    private static final Pattern MERCHANT_SEMI = Pattern.compile(
            "(?i);\\s*([A-Za-z0-9][A-Za-z0-9@&._'\\- ]{2,40}?)\\s+(?:credited|debited|refunded)\\b");
    private static final Pattern MERCHANT_VPA_DIR = Pattern.compile(
            "(?i)\\b(?:to|from)\\s+(?:vpa\\s+)?([a-z0-9][a-z0-9._\\-]{2,}@[a-z]{2,})");
    private static final Pattern MERCHANT_UPI_SPEND = Pattern.compile(
            "(?i)@(?:UPI|VPA)[_/\\-]([A-Za-z0-9][A-Za-z0-9 &._'\\-]{1,39}?)"
                    + "(?=\\s+\\d{1,2}[-/]\\d{1,2}[-/]\\d{2,4}|\\s*[.,;]|$)");

    private static final String[] KEEP_UPPER = {
            "ICICI", "HDFC", "SBI", "IDFC", "PNB", "IDBI", "RBL", "HSBC", "DBS", "UPI", "VPA",
            "EMI", "ATM", "IRCTC", "DTH", "KYC", "NEFT", "IMPS", "RTGS", "GST", "TDS", "LPG",
            "CNG", "HPCL", "BPCL", "IOCL", "UPI", "INR", "SMS"
    };

    public static int category(String address, String body) {
        String s = (body == null ? "" : body).toLowerCase(Locale.US);
        String a = (address == null ? "" : address).toUpperCase(Locale.US);
        int txn = 0, promo = 0;
        for (String w : TXN_WORDS) if (s.contains(w)) txn += 2;
        for (String w : PROMO_WORDS) if (s.contains(w)) promo += 2;
        if (s.matches(".*\\b(rs|inr)\\.?\\s*[0-9].*")) txn += 1;
        if (a.matches("^[A-Z]{2}-[A-Z0-9]{4,10}-[A-Z]$")) txn += 3;
        if (a.matches("^[A-Z]{2}-[A-Z]{4,10}$")) txn += 2;
        if (!Util.digits(a).isEmpty()) {
            if (a.length() <= 6) txn += 1; // short codes
        }
        if (otp(body) != null) txn += 3;
        if (s.contains("unsubscribe") || s.contains("% off") || s.contains("limited time")) promo += 2;
        if (promo > txn && promo >= 4) return Models.PROMOTION;
        if (txn >= 4) return Models.TRANSACTION;
        if (promo >= 4) return Models.PROMOTION;
        if (txn > promo) return Models.TRANSACTION;
        return Models.PERSONAL;
    }

    public static String otp(String body) {
        if (body == null) return null;
        String s = body.toLowerCase(Locale.US);
        if (!containsAny(s, "otp", "one time", "one-time", "verification", "code", "password", "pin"))
            return null;
        Matcher m = OTP.matcher(body);
        while (m.find()) {
            String code = m.group(1);
            if (code.length() >= 4 && code.length() <= 8) return code;
        }
        return null;
    }

    public static String bankOf(String address, String body) {
        String both = ((address == null ? "" : address) + " " + (body == null ? "" : body)).toUpperCase(Locale.US);
        for (String[] b : BANKS) if (both.contains(b[0])) return b[1];
        return "";
    }

    /**
     * A bill/EMI/library notice that only says money is <em>due</em> is not a payment.
     * Counting "EMI of Rs 48,663 … is due on 05-Dec" as already spent inflated the month,
     * so such messages stay out of transactions (they still become Reminders/bills).
     */
    private static boolean isDueNotice(String lowerBody) {
        boolean future = containsAny(lowerBody, "is due", "are due", "due on", "due date", "overdue",
                "amount due", "total amount payable", "minimum amount due", "minimum due",
                "please pay", "kindly pay", "payment is due", "is scheduled", "will be debited",
                "will get debited", "maintain sufficient funds", "avoid late fee", "avoid penalty");
        if (!future) return false;
        boolean done = containsAny(lowerBody, "has been debited", "have been debited", "was debited",
                "has been credited", "have been credited",
                "successfully paid", "payment of rs", "thank you for your payment");
        return !done;
    }

    public static Models.Transaction transaction(Models.Message m) {
        if (m.category != Models.TRANSACTION) return null;
        Matcher am = AMOUNT.matcher(m.body);
        if (!am.find()) return null;
        double amount;
        try {
            amount = Double.parseDouble(am.group(1).replace(",", ""));
        } catch (Exception e) {
            return null;
        }
        String s = m.body.toLowerCase(Locale.US);
        if (isDueNotice(s)) return null;
        boolean credit = containsAny(s, "credited", "credit of", "received", "deposited", "refund",
                "reversal", "cashback credited", "cr of", "you have received");
        boolean debit = containsAny(s, "debited", "debit of", "spent", "withdrawn", "paid", "purchase",
                "payment of", "sent rs", "transferred", "charged", "txn of", "dr of");
        if (!credit && !debit) return null;
        boolean isDebit = debit;
        Models.Transaction t = new Models.Transaction();
        t.id = m.id;
        t.date = m.date;
        t.body = m.body;
        t.amount = amount;
        t.debit = isDebit;
        t.bank = bankOf(m.address, m.body);
        String acct = "";
        Matcher ac = ACCOUNT.matcher(m.body);
        if (ac.find()) acct = ac.group(1);
        if (acct.isEmpty()) {
            Matcher ends = Pattern.compile("(?i)(?:ending|ends)\\s*(?:with\\s*)?([0-9]{3,4})").matcher(m.body);
            if (ends.find()) acct = ends.group(1);
        }
        t.account = acct;
        t.tag = senderTag(m.address);
        t.merchant = merchant(m.body);
        t.category = spendCategory(isDebit, m.body, t.merchant);
        return t;
    }

    public static String merchant(String body) {
        if (body == null) return "";
        String s = body;
        Matcher upi = MERCHANT_UPI_SPEND.matcher(s);
        if (upi.find()) {
            String m = rejectMerchant(upi.group(1));
            if (!m.isEmpty()) return m;
        }
        Matcher vd = MERCHANT_VPA_DIR.matcher(s);
        if (vd.find()) {
            String m = cleanMerchant(vd.group(1));
            if (!m.isEmpty()) return m;
        }
        Matcher semi = MERCHANT_SEMI.matcher(s);
        if (semi.find()) {
            String m = titleCase(cleanMerchant(semi.group(1)));
            if (!m.isEmpty()) return m;
        }
        Matcher v = MERCHANT_VPA.matcher(s);
        if (v.find()) {
            String m = cleanMerchant(v.group(1));
            if (!m.isEmpty()) return m;
        }
        Matcher at = MERCHANT_AT.matcher(s);
        if (at.find()) {
            String after = s.substring(at.end());
            boolean domain = after.matches("^\\.[A-Za-z]{2,}.*");
            if (!domain) {
                String m = rejectMerchant(at.group(1));
                if (!m.isEmpty()) return m;
            }
        }
        Matcher to = MERCHANT_TO.matcher(s);
        if (to.find()) {
            String m = rejectMerchant(to.group(1));
            if (!m.isEmpty()) return m;
        }
        return "";
    }

    private static String rejectMerchant(String s) {
        String t = cleanMerchant(s);
        String low = t.toLowerCase(Locale.US);
        if (low.matches(".*\\bif not you\\b.*")) return "";
        String digits = low.replaceAll("[^0-9]", "");
        if (digits.length() >= 6) return "";
        if (containsAny(low, "enjoy", "pay your", "make ", "avoid", "get ", "know", "view", "keep ",
                "continue", "recharge", "ensure", "prevent", "unblock", "activate", "update ", "visit",
                "call ", "block ", "stop ", "your ", "this ", "with ", "and ", "the ")) return "";
        return titleCase(t);
    }

    /**
     * Bank SMS merchants are often SHOUTED. Turn "RAM KUMAR CHILU" into
     * "Ram Kumar Chilu" while keeping bank/product acronyms (ICICI, UPI, EMI...).
     * Names that already contain lowercase letters get only missing capitals.
     */
    public static String titleCase(String s) {
        if (s == null || s.isEmpty()) return "";
        String t = s.trim();
        if (t.indexOf('@') >= 0) return t;
        StringBuilder b = new StringBuilder();
        for (String w : t.split("\\s+")) {
            if (b.length() > 0) b.append(' ');
            if (w.isEmpty()) continue;
            if (isKeepUpper(w)) {
                b.append(w.toUpperCase(Locale.US));
                continue;
            }
            boolean allCaps = w.equals(w.toUpperCase(Locale.US));
            boolean allLower = w.equals(w.toLowerCase(Locale.US));
            if (w.length() == 1 || allCaps || allLower) {
                b.append(w.substring(0, 1).toUpperCase(Locale.US));
                b.append(w.substring(1).toLowerCase(Locale.US));
            } else {
                b.append(w);
            }
        }
        return b.toString();
    }

    private static boolean isKeepUpper(String w) {
        for (String k : KEEP_UPPER) if (k.equalsIgnoreCase(w)) return true;
        return false;
    }

    private static String cleanMerchant(String s) {
        if (s == null) return "";
        String t = s.trim().replaceAll("\\s+", " ");
        t = t.replaceAll("^[*._\\-]+|[*._\\-]+$", "");
        if (t.length() > 28) t = t.substring(0, 27) + "…";
        return t;
    }

    public static String spendCategory(boolean debit, String body, String merchant) {
        if (!debit) return "Income";
        String s = ((body == null ? "" : body) + " " + (merchant == null ? "" : merchant)).toLowerCase(Locale.US);
        if (containsAny(s, "swiggy", "zomato", "restaurant", "cafe", "coffee", "domino", "pizza",
                "mcdonald", "kfc", "burger", "food", "bakery", "sweet", "dine", "eatfit", "chai")) return "Food & Drinks";
        if (containsAny(s, "bigbasket", "grofers", "blinkit", "zepto", "dmart", "reliance fresh",
                "more supermarket", "grocery", "kirana", "instamart", "supermarket", "supermart",
                "vegetables")) return "Groceries";
        if (containsAny(s, "petrol", "diesel", "fuel", "hpcl", "bpcl", "iocl", "indian oil",
                "indianoil", "shell", "nayara", "cng", "petroleum")) return "Fuel";
        if (containsAny(s, "uber", "ola cabs", "olacabs", "rapido", "irctc", "makemytrip", "goibibo",
                "indigo", "spicejet", "air india", "redbus", "metro rail", "train", "flight",
                "hotel", "oyo", "travel")) return "Travel";
        if (containsAny(s, "amazon", "flipkart", "myntra", "ajio", "nykaa", "meesho", "snapdeal",
                "tata cliq", "decathlon", "lifestyle", "shopping", "mall", "store")) return "Shopping";
        if (containsAny(s, "netflix", "spotify", "hotstar", "prime video", "bookmyshow", "pvr",
                "inox", "youtube", "gaming", "steam", "entertain")) return "Entertainment";
        if (containsAny(s, "pharmacy", "hospital", "apollo", "medplus", "clinic", "doctor",
                "medical", "1mg", "pharmeasy", "health", "diagnostic")) return "Health";
        if (containsAny(s, "electricity", "airtel", "jio", "vodafone", "vi ", "broadband", "recharge",
                "water bill", "gas bill", "insurance", "premium", "emi", "loan", "credit card",
                "bill pay", "billpay", "dth", "postpaid")) return "Bills & EMI";
        if (containsAny(s, "atm", "cash withdrawal", "withdrawn", "cash")) return "Cash";
        if (containsAny(s, "upi", "imps", "neft", "rtgs", "transfer", "sent to", "paid to")) return "Transfer";
        return "Unknown";
    }

    public static Models.Account accountFrom(Models.Message m) {
        Matcher bm = BALANCE.matcher(m.body);
        if (!bm.find()) return null;
        double bal;
        try {
            bal = Double.parseDouble(bm.group(1).replace(",", ""));
        } catch (Exception e) {
            return null;
        }
        String bank = bankOf(m.address, m.body);
        if (bank.isEmpty()) return null;
        String acct = "";
        Matcher ac = ACCOUNT.matcher(m.body);
        if (ac.find()) acct = ac.group(1);
        if (acct.isEmpty()) return null;
        Models.Account a = new Models.Account();
        a.bank = bank;
        a.last4 = acct;
        a.balance = bal;
        a.hasBalance = true;
        a.updatedAt = m.date;
        String lower = m.body.toLowerCase(Locale.US);
        if (lower.contains("credit card")) {
            a.kind = "Credit Card";
            a.balanceLabel = "Outstnd bal";
        } else if (lower.contains("debit card")) {
            a.kind = "Debit Card";
            a.balanceLabel = "Avbl bal";
        } else if (lower.contains("outstanding")) {
            a.kind = "Credit Card";
            a.balanceLabel = "Outstnd bal";
        } else {
            a.kind = "Account";
            a.balanceLabel = "Avbl bal";
        }
        return a;
    }

    public static Models.Reminder reminderFrom(Models.Message m) {
        String s = m.body.toLowerCase(Locale.US);
        boolean dueWords = containsAny(s, "due", "payment", "bill", "emi", "premium", "renewal",
                "minimum amount", "pay by", "last date");
        if (!dueWords) return null;
        if (containsAny(s, "otp", "do not share")) return null;
        long due = parseDueDate(m.body, m.date);
        if (due <= 0) return null;
        if (due < System.currentTimeMillis() - 86400000L * 2) return null;

        Models.Reminder r = new Models.Reminder();
        r.id = "auto-" + m.id;
        r.messageId = m.id;
        r.auto = true;
        r.dueAt = due;
        String bank = bankOf(m.address, m.body);
        r.bank = bank.isEmpty() ? senderTag(m.address) : bank;
        String amt = "";
        Matcher am = AMOUNT.matcher(m.body);
        if (am.find()) amt = am.group(1);
        r.amount = amt;
        if (s.contains("emi")) r.title = "EMI due";
        else if (s.contains("credit card")) r.title = "Credit card bill";
        else if (s.contains("premium")) r.title = "Premium due";
        else if (s.contains("recharge")) r.title = "Recharge due";
        else r.title = "Bill due";
        String tail = Util.ellipsize(m.body, 90);
        r.subtitle = tail;
        return r;
    }

    public static long parseDueDate(String body, long refMillis) {
        Calendar now = Calendar.getInstance();
        now.setTimeInMillis(refMillis);
        String s = body == null ? "" : body;

        Matcher m1 = DUE_DATE.matcher(s);
        while (m1.find()) {
            int d = parseInt(m1.group(1), -1);
            String mo = m1.group(2);
            int y = parseInt(m1.group(3), -1);
            long t = buildDate(d, mo, y, now);
            if (t > 0) return t;
        }
        Matcher m2 = DUE_DATE_2.matcher(s);
        if (m2.find()) {
            int d = parseInt(m2.group(1), -1);
            String mo = m2.group(2);
            int y = parseInt(m2.group(3), -1);
            long t = buildDate(d, mo, y, now);
            if (t > 0) return t;
        }
        return 0;
    }

    private static long buildDate(int d, String mo, int y, Calendar now) {
        if (d < 1 || d > 31) return 0;
        int month = month(mo);
        if (month < 0) {
            int v = parseInt(mo, -1);
            if (v >= 1 && v <= 12) month = v - 1;
        }
        if (month < 0) return 0;
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(now.getTimeInMillis());
        if (y > 0) {
            if (y < 100) y += 2000;
        } else {
            y = c.get(Calendar.YEAR);
        }
        c.set(y, month, d, 9, 0, 0);
        c.set(Calendar.MILLISECOND, 0);
        if (y == now.get(Calendar.YEAR) && c.getTimeInMillis() < now.getTimeInMillis() - 86400000L * 30) {
            c.add(Calendar.YEAR, 1);
        }
        return c.getTimeInMillis();
    }

    private static int month(String s) {
        String t = s.toLowerCase(Locale.US);
        t = t.length() > 3 ? t.substring(0, 3) : t;
        String[] names = {"jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec"};
        for (int i = 0; i < names.length; i++) if (names[i].equals(t)) return i;
        return -1;
    }

    private static int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return def;
        }
    }

    public static boolean containsAny(String s, String... words) {
        for (String w : words) if (s.contains(w)) return true;
        return false;
    }

    public static String senderTag(String address) {
        if (address == null) return "";
        String a = address.trim();
        if (a.matches("^[A-Za-z]{2}-[A-Za-z0-9]{4,10}-[A-Za-z]$")) {
            return a.toUpperCase(Locale.US);
        }
        if (!Util.digits(a).isEmpty()) return a;
        return a.length() > 12 ? a.substring(0, 12) : a;
    }

    public static List<String> quickReplies() {
        List<String> r = new ArrayList<>();
        r.add("OK");
        r.add("Thanks");
        r.add("On my way");
        r.add("Call me");
        return r;
    }
}
