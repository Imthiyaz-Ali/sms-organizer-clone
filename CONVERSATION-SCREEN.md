# My SMS Organizer - conversation screen (v1.17 / versionCode 19)

Part 1: exact values used

```
CONVERSATION SCREEN - EXACT VALUES USED (reference frame 1080x2400 px)
Reference px are converted at runtime: scale = screenWidth/1080 (=1.0 on this device),
text sizes set with COMPLEX_UNIT_PX so font scale is ignored for pixel parity.
All type is Roboto regular (400); no bold anywhere on this screen.

COLOURS (res/values/colors.xml and values-night/colors.xml, identical in both)
  header / status bar   #1A1B2E   conv_header
  screen background     #000000   bg (windowBackground)
  received bubble       #222120   conv_bubble_in
  outgoing bubble       #2A3558   bubble_out (cBubbleOut, unchanged)
  bubble text           #FFFFFF   conv_bubble_text / white
  avatar circle         #1E4DA8   conv_avatar
  timestamp (in bubble) #9E9E9E
  date separator        #B0B0B0   conv_sep
  OTP link              #7C94E0   conv_otp_link (also send/attach/schedule icons)
  input bar             #222120   conv_input
  input hint            #BDBDBD   conv_hint
  chip border           #C5C7D8   conv_chip_border (2px = 1.5dp ref, min 1px)
  input text            #FFFFFF

HEADER (height 288px incl. status bar -> content height = 288 - statusBarHeight, min 150)
  background            navy, no divider, window statusBarColor = #1A1B2E
  left padding          48px
  back arrow            64x64px, x 48..112 (centre x=80), white, ic_back
  gap                   23px
  avatar                120x120px circle at x=135..255 (centre 195), fill #1E4DA8
  avatar glyph          "#" white, 64px, centred, regular
  title left            x=295 (avatar + 40px), weight-1 TextView, left aligned
  title text            the number only (c.address), 68px, white, single line, ellipsised
  phone icon            64x64px, centre x=888 (right margin 74px), white outline, ic_phone_outline
  overflow "⋮"          64px tall x 56px wide, centre x=1022, white
  vertical              centre of header row (y=210 on screen)

MESSAGES
  background            pure black
  bubble left edge      x=48px (holder padding 48)
  bubble max width      864px (48..912) via body maxWidth 814px + 25px padding each side
  bubble padding        25px horizontal, 30px top, 18px bottom
  corner radii          top-left/top-right/bottom-right 48px, bottom-left 8px
                        (outgoing mirrors: bottom-right 8px, bottom-left 48px)
  vertical gap          33px total between bubbles (holder padding 16 top / 17 bottom)
  body text             50px, white, Roboto regular, lineSpacingExtra 11px (line pitch ~69px)
  body wraps            3 lines, e.g. "Please use the following code to /
                        access your account: (will expire in 2 / hours): 1599703"
  OTP span              ClickableSpan + ForegroundColorSpan #7C94E0 + UnderlineSpan,
                        copies code to clipboard + toast; no "Copy OTP ..." line, no banner
  timestamp             inside bubble, bottom-left, 16px below text, 34px, #9E9E9E,
                        format "hh:mm a" uppercased -> "02:35 PM", "10:04 AM"

DATE SEPARATOR
  one per day (today = "Today", else "dd MMMM yyyy")
  36px, #B0B0B0, centred, 45px padding above and below, no divider

SCROLL
  ScrollView opens at the bottom (sv.post -> fullScroll FOCUS_DOWN),
  last bubble sits just above the quick-reply row.

QUICK REPLIES (row height 84px, top margin 10px, bottom margin 12px, black)
  left padding 36px, gap 16px, right padding 20px, scroll view right inset 150px
  chips: 84px tall, fully rounded (42px radius), transparent fill,
         2px #C5C7D8 border, text 42px white regular, 40px horizontal padding
  1. "Please call me later"
  2. "In a meeting, will call you later"  (fixed width 560px -> ellipsised)
  3. "On my way"  (clipped at the right edge under the more button)
  fixed more button: 84x84px circle, black fill, 2px #C5C7D8 border,
         periwinkle "•••" 42px, right margin 18px, centred vertically

INPUT BAR (flat, full width, 190px tall, #222120, no divider, no pill)
  left padding 60px, right padding 24px, vertical centring
  attach    64x64px at x=60..124 (centre 92),  #7C94E0 outline ic_attach,  margin-right 46px
  schedule  64x64px at x=170..234 (centre 202), #7C94E0 outline ic_schedule, margin-right 56px
  field     starts at x=290, weight 1, background null, no padding/border
  hint      "Message..." (literal three dots), #BDBDBD, 48px, regular, single line
  send      64x64px #7C94E0 ic_send, GONE until the field has text (TextWatcher), left margin 20px

STATUS BAR
  window statusBarColor = #1A1B2E while a conversation is open,
  reset to TRANSPARENT in setContent(...) when returning to a list screen.
```

Part 2: conversation screen UI code

```java
    // ---- conversation screen helpers (reference frame: 1080px wide) ----

    private float refScale() {
        return getResources().getDisplayMetrics().widthPixels / 1080f;
    }

    private int W(float refPx) {
        return Math.round(refPx * refScale());
    }

    private void setPxText(TextView v, float refPx) {
        v.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, W(refPx));
    }

    private int statusBarHeightPx() {
        int id = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (id > 0) return getResources().getDimensionPixelSize(id);
        return Ui.dp(this, 24);
    }

    private String convTime(long ms) {
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("hh:mm a", java.util.Locale.US);
        return f.format(new java.util.Date(ms)).toUpperCase(java.util.Locale.US);
    }

    private android.graphics.drawable.GradientDrawable bubbleBg(int fill, boolean sent) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        float big = W(48), small = W(8);
        if (sent) {
            // rounded everywhere, small bottom-right for outgoing
            d.setCornerRadii(new float[]{big, big, big, big, small, small, big, big});
        } else {
            // TL / TR / BR rounded, bottom-left nearly square (received)
            d.setCornerRadii(new float[]{big, big, big, big, big, big, small, small});
        }
        d.setColor(fill);
        return d;
    }

    private void openConversation(long threadId) {
        Models.Conversation conv = null;
        for (Models.Conversation c : repo.conversations) if (c.threadId == threadId) conv = c;
        if (conv == null) return;
        store.markRead(threadId, System.currentTimeMillis());

        final Models.Conversation c = conv;
        final int cHeader = Ui.color(this, R.color.conv_header);
        final int cConvAvatar = Ui.color(this, R.color.conv_avatar);
        final int cConvBubble = Ui.color(this, R.color.conv_bubble_in);
        final int cConvInput = Ui.color(this, R.color.conv_input);
        final int cChipBorder2 = Ui.color(this, R.color.conv_chip_border);
        final int cOtpLink = Ui.color(this, R.color.conv_otp_link);
        final int cHint = Ui.color(this, R.color.conv_hint);
        final int cSep = Ui.color(this, R.color.conv_sep);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(Color.BLACK);

        // ---------- header (navy, ~288px incl. status bar, no divider) ----------
        int headerH = Math.max(W(150), W(288) - statusBarHeightPx());
        FrameLayout header = new FrameLayout(this);
        header.setBackgroundColor(cHeader);
        page.addView(header, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, headerH));

        LinearLayout hrow = new LinearLayout(this);
        hrow.setOrientation(LinearLayout.HORIZONTAL);
        hrow.setGravity(Gravity.CENTER_VERTICAL);
        hrow.setPadding(W(48), 0, W(30), 0);
        header.addView(hrow, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        ImageView back = new ImageView(this);
        back.setImageResource(R.drawable.ic_back);
        back.setColorFilter(Color.WHITE);
        back.setPadding(W(8), W(8), W(8), W(8));
        back.setOnClickListener(v -> goBack());
        LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(W(64), W(64));
        backLp.rightMargin = W(23);
        hrow.addView(back, backLp);

        TextView av = new TextView(this);
        av.setText("#");
        av.setTextColor(Color.WHITE);
        av.setGravity(Gravity.CENTER);
        av.setIncludeFontPadding(false);
        av.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        setPxText(av, 64);
        av.setBackground(Ui.circle(this, cConvAvatar));
        hrow.addView(av, new LinearLayout.LayoutParams(W(120), W(120)));

        TextView title = new TextView(this);
        String titleText = (c.address == null || c.address.trim().isEmpty()) ? c.display : c.address;
        title.setText(titleText);
        title.setTextColor(Color.WHITE);
        title.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        title.setSingleLine(true);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        title.setIncludeFontPadding(false);
        setPxText(title, 68);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.leftMargin = W(40);
        hrow.addView(title, titleLp);

        ImageView call = new ImageView(this);
        call.setImageResource(R.drawable.ic_phone_outline);
        call.setColorFilter(Color.WHITE);
        call.setPadding(W(6), W(6), W(6), W(6));
        call.setOnClickListener(v -> callNumber(titleText));
        LinearLayout.LayoutParams callLp = new LinearLayout.LayoutParams(W(64), W(64));
        callLp.rightMargin = W(74); // centres the phone icon at x≈888 in the 1080px reference
        hrow.addView(call, callLp);

        TextView more = new TextView(this);
        more.setText("⋮");
        more.setTextColor(Color.WHITE);
        more.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        more.setGravity(Gravity.CENTER);
        more.setIncludeFontPadding(false);
        setPxText(more, 64);
        more.setOnClickListener(v -> conversationMenu(c));
        hrow.addView(more, new LinearLayout.LayoutParams(W(56), W(64)));

        // ---------- messages ----------
        List<Models.Message> msgs = repo.messagesFor(threadId);

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Color.BLACK);
        sv.setFillViewport(true);
        LinearLayout thread = new LinearLayout(this);
        thread.setOrientation(LinearLayout.VERTICAL);
        thread.setPadding(0, W(10), 0, W(8));
        String lastDay = "";
        for (Models.Message m : msgs) {
            String day = Util.dayLabel(m.date);
            if (!day.equals(lastDay)) {
                lastDay = day;
                TextView sep = new TextView(this);
                sep.setText(day);
                sep.setTextColor(cSep);
                sep.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
                sep.setGravity(Gravity.CENTER);
                sep.setIncludeFontPadding(false);
                setPxText(sep, 36);
                sep.setPadding(0, W(45), 0, W(45));
                thread.addView(sep, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            thread.addView(messageBubble(m));
        }
        sv.addView(thread, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        // open scrolled to the newest message
        sv.post(() -> sv.fullScroll(View.FOCUS_DOWN));
        page.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // ---------- quick replies ----------
        FrameLayout chipArea = new FrameLayout(this);
        chipArea.setBackgroundColor(Color.BLACK);
        LinearLayout.LayoutParams chipAreaLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, W(84));
        chipAreaLp.topMargin = W(10);
        chipAreaLp.bottomMargin = W(12);
        page.addView(chipArea, chipAreaLp);

        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        hs.setOverScrollMode(View.OVER_SCROLL_NEVER);
        hs.setClipToPadding(false);
        hs.setPadding(0, 0, W(150), 0);
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setGravity(Gravity.CENTER_VERTICAL);
        chips.setPadding(W(36), 0, W(20), 0);

        EditText[] etRef = new EditText[1];
        String[] quick = {"Please call me later", "In a meeting, will call you later", "On my way"};
        for (int i = 0; i < quick.length; i++) {
            TextView chip = new TextView(this);
            chip.setText(quick[i]);
            chip.setTextColor(Color.WHITE);
            chip.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            chip.setSingleLine(true);
            chip.setEllipsize(android.text.TextUtils.TruncateAt.END);
            setPxText(chip, 42);
            chip.setGravity(Gravity.CENTER);
            chip.setIncludeFontPadding(false);
            chip.setPadding(W(40), 0, W(40), 0);
            android.graphics.drawable.GradientDrawable cbg = new android.graphics.drawable.GradientDrawable();
            cbg.setCornerRadius(W(42));
            cbg.setColor(Color.TRANSPARENT);
            cbg.setStroke(Math.max(1, W(2)), cChipBorder2);
            chip.setBackground(cbg);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, W(84));
            clp.rightMargin = W(16);
            if (i == 1) {
                // keep the long one ellipsised instead of huge
                clp.width = W(560);
            }
            chip.setLayoutParams(clp);
            final String reply = quick[i];
            chip.setOnClickListener(v -> {
                if (etRef[0] != null) {
                    etRef[0].setText(reply);
                    etRef[0].setSelection(etRef[0].getText().length());
                }
            });
            chips.addView(chip);
        }
        hs.addView(chips, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        chipArea.addView(hs, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // fixed circular "more replies" button on the far right
        TextView moreChip = new TextView(this);
        moreChip.setText("•••");
        moreChip.setTextColor(cOtpLink);
        moreChip.setGravity(Gravity.CENTER);
        moreChip.setIncludeFontPadding(false);
        moreChip.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        setPxText(moreChip, 42);
        android.graphics.drawable.GradientDrawable mcbg = new android.graphics.drawable.GradientDrawable();
        mcbg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        mcbg.setColor(Color.BLACK);
        mcbg.setStroke(Math.max(1, W(2)), cChipBorder2);
        moreChip.setBackground(mcbg);
        moreChip.setOnClickListener(v -> toast("No more quick replies"));
        FrameLayout.LayoutParams mclp = new FrameLayout.LayoutParams(W(84), W(84));
        mclp.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        mclp.rightMargin = W(18);
        chipArea.addView(moreChip, mclp);

        // ---------- input bar ----------
        LinearLayout input = new LinearLayout(this);
        input.setOrientation(LinearLayout.HORIZONTAL);
        input.setGravity(Gravity.CENTER_VERTICAL);
        input.setBackgroundColor(cConvInput);
        input.setPadding(W(60), 0, W(24), 0);
        page.addView(input, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, W(190)));

        ImageView attach = new ImageView(this);
        attach.setImageResource(R.drawable.ic_attach);
        attach.setColorFilter(cOtpLink);
        attach.setPadding(W(4), W(4), W(4), W(4));
        attach.setOnClickListener(v -> toast("Attachments are not supported"));
        LinearLayout.LayoutParams al = new LinearLayout.LayoutParams(W(64), W(64));
        al.rightMargin = W(46);
        input.addView(attach, al);

        ImageView schedule = new ImageView(this);
        schedule.setImageResource(R.drawable.ic_schedule);
        schedule.setColorFilter(cOtpLink);
        schedule.setPadding(W(4), W(4), W(4), W(4));
        schedule.setOnClickListener(v -> toast("Scheduled sending is not supported"));
        LinearLayout.LayoutParams scl = new LinearLayout.LayoutParams(W(64), W(64));
        scl.rightMargin = W(56);
        input.addView(schedule, scl);

        EditText et = new EditText(this);
        et.setHint("Message...");
        et.setTextColor(Color.WHITE);
        et.setHintTextColor(cHint);
        et.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, W(48));
        et.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        et.setBackground(null);
        et.setPadding(0, 0, 0, 0);
        et.setSingleLine(true);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.addView(et, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        etRef[0] = et;

        ImageView send = new ImageView(this);
        send.setImageResource(R.drawable.ic_send);
        send.setColorFilter(cOtpLink);
        send.setPadding(W(4), W(4), W(4), W(4));
        send.setVisibility(View.GONE);
        LinearLayout.LayoutParams sendLp = new LinearLayout.LayoutParams(W(64), W(64));
        sendLp.leftMargin = W(20);
        input.addView(send, sendLp);
        send.setOnClickListener(v -> {
            String text = et.getText().toString().trim();
            if (text.isEmpty()) return;
            sendSms(c.address, text);
            et.setText("");
        });
        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int d) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int d) {
                send.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        setContent(page, true);
        getWindow().setStatusBarColor(cHeader);
    }

    private void callNumber(String number) {
        try {
            Intent i = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(number)));
            startActivity(i);
        } catch (Exception e) {
            toast("Could not open the dialer");
        }
    }

    private View messageBubble(Models.Message m) {
        LinearLayout holder = new LinearLayout(this);
        holder.setOrientation(LinearLayout.HORIZONTAL);
        holder.setGravity(m.sent ? Gravity.END : Gravity.START);
        holder.setPadding(W(48), W(16), W(48), W(17));

        final int cConvBubble = Ui.color(this, R.color.conv_bubble_in);
        final int cOtpLink = Ui.color(this, R.color.conv_otp_link);

        LinearLayout bubble = new LinearLayout(this);
        bubble.setOrientation(LinearLayout.VERTICAL);
        bubble.setBackground(bubbleBg(m.sent ? cBubbleOut : cConvBubble, m.sent));
        bubble.setPadding(W(25), W(30), W(25), W(18));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        holder.addView(bubble, bp);

        TextView body = new TextView(this);
        body.setTextColor(Color.WHITE);
        body.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        body.setIncludeFontPadding(false);
        body.setLineSpacing(W(11), 1f);
        setPxText(body, 50);
        body.setMaxWidth(W(814));

        String otp = m.sent ? null : Classifier.otp(m.body);
        if (otp != null) {
            int idx = m.body.indexOf(otp);
            if (idx >= 0) {
                android.text.SpannableString ss = new android.text.SpannableString(m.body);
                int end = idx + otp.length();
                final String code = otp;
                ss.setSpan(new android.text.style.ClickableSpan() {
                    @Override public void onClick(View widget) { copyToClipboard("OTP", code); }
                }, idx, end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                ss.setSpan(new android.text.style.ForegroundColorSpan(cOtpLink), idx, end,
                        android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                ss.setSpan(new android.text.style.UnderlineSpan(), idx, end,
                        android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                body.setText(ss);
                body.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());
                body.setHighlightColor(Color.TRANSPARENT);
            } else {
                body.setText(m.body);
            }
        } else {
            body.setText(m.body);
        }
        bubble.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView meta = new TextView(this);
        meta.setText(convTime(m.date));
        meta.setTextColor(Color.parseColor("#9E9E9E"));
        meta.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        meta.setIncludeFontPadding(false);
        meta.setGravity(Gravity.START);
        setPxText(meta, 34);
        LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ml.topMargin = W(16);
        bubble.addView(meta, ml);

        holder.setOnLongClickListener(v -> {
            messageMenu(m);
            return true;
        });
        bubble.setOnLongClickListener(v -> {
            messageMenu(m);
            return true;
        });
        return holder;
    }
```

Part 3: notification + OTP receiver code (Notifier.java)

```java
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
}```
