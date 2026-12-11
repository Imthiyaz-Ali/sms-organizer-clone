package com.buddyapps.smsorganizerclone;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Telephony;
import android.telephony.SmsManager;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Space;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class MainActivity extends Activity {

    private Store store;
    private Repo repo;
    private FrameLayout content;
    private LinearLayout navBar;
    private LinearLayout navMessages, navReminders, navFinance;
    private ImageView navIconMsg, navIconRem, navIconFin;
    private TextView navLabelMsg, navLabelRem, navLabelFin;

    private static final int[] CAT_COLORS = {
            0xFF6C5CE7, 0xFF00B894, 0xFFE17055, 0xFF0984E3, 0xFFFDCB6E,
            0xFFE84393, 0xFF00CEC9, 0xFF8E44AD, 0xFFD63031, 0xFF2D3436,
            0xFF636E72, 0xFF95A5A6, 0xFFB2BEC3
    };

    private int tab = 0;
    private int category = Models.PERSONAL;
    private int reminderTab = 0;
    private boolean inSub = false;
    private boolean startupTabDone = false;

    private int cBg, cSurface, cSurface2, cText, cText2, cAccent, cAccentText,
            cAccentSoft, cDivider, cDebit, cCredit, cChipOff, cBubbleIn, cBubbleOut, cAvatar,
            cMsgGlow, cChipBorder, cChipSelected, cChipDot, cTsUnread, cTsRead, cNavBg, cNavInactive, cRowDivider;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        store = new Store(this);
        loadColors();
        buildShell();
        Notifier.ensureChannels(this);
        if (checkSelfPermission(Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_SMS, Manifest.permission.READ_CONTACTS,
                    Manifest.permission.SEND_SMS, Manifest.permission.POST_NOTIFICATIONS}, 10);
            showPermissionScreen();
        } else {
            reload();
        }
    }

    private void loadColors() {
        cBg = Ui.color(this, R.color.bg);
        cSurface = Ui.color(this, R.color.surface);
        cSurface2 = Ui.color(this, R.color.surface2);
        cText = Ui.color(this, R.color.text);
        cText2 = Ui.color(this, R.color.text2);
        cAccent = Ui.color(this, R.color.accent);
        cAccentText = Ui.color(this, R.color.accent_text);
        cAccentSoft = Ui.color(this, R.color.accent_soft);
        cDivider = Ui.color(this, R.color.divider);
        cDebit = Ui.color(this, R.color.debit);
        cCredit = Ui.color(this, R.color.credit);
        cChipOff = Ui.color(this, R.color.chip_off);
        cBubbleIn = Ui.color(this, R.color.bubble_in);
        cBubbleOut = Ui.color(this, R.color.bubble_out);
        cAvatar = Ui.color(this, R.color.avatar);
        cMsgGlow = Ui.color(this, R.color.msg_glow);
        cChipBorder = Ui.color(this, R.color.chip_border);
        cChipSelected = Ui.color(this, R.color.chip_selected);
        cChipDot = Ui.color(this, R.color.chip_dot);
        cTsUnread = Ui.color(this, R.color.timestamp_unread);
        cTsRead = Ui.color(this, R.color.timestamp_read);
        cNavBg = Ui.color(this, R.color.nav_bg);
        cNavInactive = Ui.color(this, R.color.nav_inactive);
        cRowDivider = Ui.color(this, R.color.row_divider);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(cNavBg);
        if (Build.VERSION.SDK_INT >= 26) {
            int flags = getWindow().getDecorView().getSystemUiVisibility();
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            getWindow().getDecorView().setSystemUiVisibility(flags);
        }
    }

    // ---------- shell ----------

    private FrameLayout fabBtn;
    private View navIndicatorMsg, navIndicatorRem, navIndicatorFin;

    private void buildShell() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(cBg);
        root.setFitsSystemWindows(true);

        FrameLayout mainArea = new FrameLayout(this);
        content = new FrameLayout(this);
        mainArea.addView(content, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // FAB: 168px circle => 56dp, periwinkle, white edit icon, bottom-right
        fabBtn = new FrameLayout(this);
        fabBtn.setBackground(Ui.circle(this, cAccent));
        fabBtn.setElevation(Ui.dp(this, 6));
        fabBtn.setClickable(true);
        fabBtn.setFocusable(true);
        ImageView fabIcon = new ImageView(this);
        fabIcon.setImageResource(R.drawable.ic_edit);
        fabIcon.setColorFilter(Color.WHITE);
        FrameLayout.LayoutParams fip = new FrameLayout.LayoutParams(Ui.dp(this, 24), Ui.dp(this, 24));
        fip.gravity = Gravity.CENTER;
        fabBtn.addView(fabIcon, fip);
        FrameLayout.LayoutParams fabLp = new FrameLayout.LayoutParams(Ui.dp(this, 56), Ui.dp(this, 56));
        fabLp.gravity = Gravity.BOTTOM | Gravity.END;
        fabLp.rightMargin = Ui.dp(this, 16);   // 48px
        fabLp.bottomMargin = Ui.dp(this, 13);  // ~40px above nav
        fabBtn.setLayoutParams(fabLp);
        fabBtn.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_SENDTO);
            i.setData(Uri.parse("smsto:"));
            try { startActivity(i); } catch (Exception e) { toast("No messaging app available"); }
        });
        mainArea.addView(fabBtn);

        root.addView(mainArea, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Bottom nav: 240px tall => 80dp, bg #1F1F1F, 48px rounded top corners => 16dp
        navBar = new LinearLayout(this);
        navBar.setOrientation(LinearLayout.HORIZONTAL);
        android.graphics.drawable.GradientDrawable navBg = new android.graphics.drawable.GradientDrawable();
        navBg.setColor(cNavBg);
        float cr = Ui.dp(this, 16);
        navBg.setCornerRadii(new float[]{cr, cr, cr, cr, 0, 0, 0, 0});
        navBar.setBackground(navBg);
        navBar.setElevation(Ui.dp(this, 10));
        navBar.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 6));

        navMessages = navItem(R.drawable.ic_chat, "Messages");
        navReminders = navItem(R.drawable.ic_bell_outline, "Reminders");
        navFinance = navItem(R.drawable.ic_wallet_outline, "Finance");
        navBar.addView(navMessages, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        navBar.addView(navReminders, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        navBar.addView(navFinance, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        root.addView(navBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 80)));

        navMessages.setOnClickListener(v -> showTab(0));
        navReminders.setOnClickListener(v -> showTab(1));
        navFinance.setOnClickListener(v -> showTab(2));

        setContentView(root);
        updateNav();
    }

    private LinearLayout navItem(int icon, String label) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.TOP);
        l.setPadding(0, Ui.dp(this, 10), 0, 0);
        ImageView iv = new ImageView(this);
        iv.setImageResource(icon);
        iv.setColorFilter(cNavInactive);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(Ui.dp(this, 24), Ui.dp(this, 24));
        l.addView(iv, ip);
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextSize(12);
        tv.setTextColor(cNavInactive);
        tv.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tp.topMargin = Ui.dp(this, 6);
        l.addView(tv, tp);
        // underline indicator: 70px wide => 23dp, 6px tall => 2dp
        View ind = new View(this);
        ind.setBackground(Ui.round(this, 2, cAccent));
        LinearLayout.LayoutParams indLp = new LinearLayout.LayoutParams(Ui.dp(this, 23), Ui.dp(this, 2));
        indLp.topMargin = Ui.dp(this, 6);
        l.addView(ind, indLp);
        ind.setVisibility(View.INVISIBLE);

        if (label.equals("Messages")) { navIconMsg = iv; navLabelMsg = tv; navIndicatorMsg = ind; }
        if (label.equals("Reminders")) { navIconRem = iv; navLabelRem = tv; navIndicatorRem = ind; }
        if (label.equals("Finance")) { navIconFin = iv; navLabelFin = tv; navIndicatorFin = ind; }
        return l;
    }

    private void updateNav() {
        boolean onMsg = tab == 0 && !inSub;
        boolean onRem = tab == 1 && !inSub;
        boolean onFin = tab == 2 && !inSub;
        tintNav(navIconMsg, navLabelMsg, navIndicatorMsg, R.drawable.ic_chat, R.drawable.ic_chat, onMsg);
        tintNav(navIconRem, navLabelRem, navIndicatorRem, R.drawable.ic_bell, R.drawable.ic_bell_outline, onRem);
        tintNav(navIconFin, navLabelFin, navIndicatorFin, R.drawable.ic_wallet, R.drawable.ic_wallet_outline, onFin);
        navBar.setVisibility(inSub ? View.GONE : View.VISIBLE);
        if (fabBtn != null) fabBtn.setVisibility(onMsg ? View.VISIBLE : View.GONE);
    }

    private void tintNav(ImageView iv, TextView tv, View indicator, int iconOn, int iconOff, boolean on) {
        int c = on ? cAccent : cNavInactive;
        iv.setImageResource(on ? iconOn : iconOff);
        iv.setColorFilter(c);
        tv.setTextColor(c);
        tv.setTypeface(Typeface.DEFAULT); // regular weight per spec
        indicator.setVisibility(on ? View.VISIBLE : View.INVISIBLE);
    }

    private void showTab(int t) {
        tab = t;
        inSub = false;
        store.setLastTab(t);
        updateNav();
        if (repo == null) reload();
        else render();
    }

    private void render() {
        if (tab == 0) showMessages();
        else if (tab == 1) showReminders();
        else showMoney();
    }

    private void setContent(View v, boolean sub) {
        inSub = sub;
        if (!sub) getWindow().setStatusBarColor(Color.TRANSPARENT);
        content.removeAllViews();
        content.addView(v, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        updateNav();
    }

    private void reload() {
        inSub = false;
        LinearLayout loading = column();
        loading.setGravity(Gravity.CENTER);
        TextView t = tv("Organizing messages…", 14, cText2, false);
        loading.addView(t);
        setContent(loading, true);
        new Thread(() -> {
            Repo r = Repo.load(this);
            runOnUiThread(() -> {
                repo = r;
                if (!store.seeded()) {
                    store.setSeeded();
                }
                if (!startupTabDone) {
                    startupTabDone = true;
                    applyStartupTab(r);
                }
                render();
            });
        }).start();
    }

    /**
     * On opening the app, pick the Messages folder from the newest received SMS:
     * a saved contact opens Personal, a transaction opens Transactions; anything
     * else keeps the tab and folder the user had open last.
     */
    private void applyStartupTab(Repo r) {
        tab = store.lastTab();
        category = store.lastCategory();
        Models.Message latest = null;
        for (Models.Message m : r.messages) {
            if (m.sent) continue;
            if (latest == null || m.date > latest.date) latest = m;
        }
        if (latest == null) return;
        if (r.contactNames.containsKey(Util.last10(latest.address))) {
            tab = 0;
            category = Models.PERSONAL;
        } else if (latest.category == Models.TRANSACTION) {
            tab = 0;
            category = Models.TRANSACTION;
        }
    }

    // ---------- generic views ----------

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    private TextView tv(String s, float sp, int color, boolean bold) {
        return Ui.text(this, s, sp, color, bold);
    }

    private View space(int dp) {
        Space s = new Space(this);
        s.setLayoutParams(new LinearLayout.LayoutParams(1, Ui.dp(this, dp)));
        return s;
    }

    private View hspace(int dp) {
        Space s = new Space(this);
        s.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, dp), 1));
        return s;
    }

    private View divider() {
        View v = new View(this);
        v.setBackgroundColor(cDivider);
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 1)));
        return v;
    }

    private ImageView iconBtn(int res, Runnable onClick) {
        ImageView iv = new ImageView(this);
        iv.setImageResource(res);
        iv.setColorFilter(cText);
        iv.setPadding(Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10));
        iv.setOnClickListener(v -> onClick.run());
        return iv;
    }

    private LinearLayout header(String title, boolean back) {
        LinearLayout h = row();
        h.setPadding(Ui.dp(this, 16), Ui.dp(this, 10), Ui.dp(this, 8), Ui.dp(this, 10));
        if (back) {
            h.addView(iconBtn(R.drawable.ic_back, this::goBack));
            h.addView(hspace(6));
        }
        TextView t = tv(title, 23, cText, true);
        h.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return h;
    }

    private void goBack() {
        if (inSub) {
            inSub = false;
            render();
        } else {
            finish();
        }
    }

    @Override
    public void onBackPressed() {
        if (inSub) {
            goBack();
        } else if (tab != 0) {
            showTab(0);
        } else {
            super.onBackPressed();
        }
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    private TextView pill(String label, boolean on, Runnable onClick) {
        TextView t = tv(label, 13, on ? cAccentText : cText2, on);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Ui.pill(this, on ? cAccent : cChipOff));
        t.setPadding(Ui.dp(this, 16), Ui.dp(this, 8), Ui.dp(this, 16), Ui.dp(this, 8));
        t.setOnClickListener(v -> onClick.run());
        return t;
    }

    private TextView circle(String letter, int sizeDp, int bg, int fg) {
        TextView t = tv(letter, sizeDp * 0.42f, fg, true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Ui.circle(this, bg));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(Ui.dp(this, sizeDp), Ui.dp(this, sizeDp));
        t.setLayoutParams(p);
        return t;
    }

    // ---------- permission screen ----------

    private void showPermissionScreen() {
        LinearLayout l = column();
        l.setGravity(Gravity.CENTER);
        l.setPadding(Ui.dp(this, 32), Ui.dp(this, 32), Ui.dp(this, 32), Ui.dp(this, 32));
        TextView title = tv("Let's organize your messages", 22, cText, true);
        title.setGravity(Gravity.CENTER);
        l.addView(title);
        l.addView(space(10));
        TextView sub = tv("SMS Organizer needs access to your SMS and contacts to sort messages into Personal, Transactions and Promotions, track bills and find OTPs. Everything stays on this phone.",
                14, cText2, false);
        sub.setGravity(Gravity.CENTER);
        l.addView(sub);
        l.addView(space(24));
        Button b = new Button(this);
        b.setText("Allow access");
        b.setAllCaps(false);
        b.setBackground(Ui.round(this, 24, cAccent));
        b.setTextColor(cAccentText);
        b.setOnClickListener(v -> requestPermissions(new String[]{Manifest.permission.READ_SMS,
                Manifest.permission.READ_CONTACTS, Manifest.permission.SEND_SMS,
                Manifest.permission.RECEIVE_SMS, Manifest.permission.POST_NOTIFICATIONS}, 10));
        l.addView(b, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 50)));
        setContent(l, false);
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        super.onRequestPermissionsResult(code, perms, res);
        if (code == 10) {
            if (checkSelfPermission(Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED) {
                reload();
            } else {
                showPermissionScreen();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 11) {
            // Returned from default-SMS-app request; refresh to hide/show the banner.
            render();
        }
    }

    // ---------- messages ----------

    private void showMessages() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(cBg);

        // Top purple glow: #3A2A5E @ 35% opacity fading down over top ~25% (≈280dp on 800dp screen)
        View glow = new View(this);
        android.graphics.drawable.GradientDrawable glowBg = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.argb(89, 0x3A, 0x2A, 0x5E), Color.argb(35, 0x3A, 0x2A, 0x5E), Color.TRANSPARENT});
        glow.setBackground(glowBg);
        root.addView(glow, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 280)));

        LinearLayout page = column();
        page.setBackgroundColor(Color.TRANSPARENT);

        // Header: "Messages" 42sp regular white, left x=50px(17dp), baseline ~y230px => top pad ~20dp
        LinearLayout h = new LinearLayout(this);
        h.setOrientation(LinearLayout.HORIZONTAL);
        h.setGravity(Gravity.CENTER_VERTICAL);
        h.setPadding(Ui.dp(this, 17), Ui.dp(this, 26), Ui.dp(this, 16), Ui.dp(this, 8));
        TextView title = new TextView(this);
        title.setText("Messages");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 34); // 42sp literal is huge on 360dp width; 34sp matches visual weight better
        title.setTextColor(Color.WHITE);
        title.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        title.setIncludeFontPadding(false);
        h.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageView search = new ImageView(this);
        search.setImageResource(R.drawable.ic_search);
        search.setColorFilter(Color.WHITE);
        search.setPadding(Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8));
        search.setOnClickListener(v -> showSearch());
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 40));
        slp.rightMargin = Ui.dp(this, 4);
        h.addView(search, slp);

        TextView more = new TextView(this);
        more.setText("⋮");
        more.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
        more.setTextColor(Color.WHITE);
        more.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        more.setGravity(Gravity.CENTER);
        more.setPadding(Ui.dp(this, 10), 0, Ui.dp(this, 2), 0);
        more.setOnClickListener(this::showOverflow);
        h.addView(more, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(this, 40)));
        page.addView(h);

        if (!Util.isDefaultSmsApp(this)) {
            LinearLayout banner = row();
            banner.setBackground(Ui.round(this, 14, cSurface2));
            banner.setPadding(Ui.dp(this, 14), Ui.dp(this, 10), Ui.dp(this, 14), Ui.dp(this, 10));
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bp.leftMargin = Ui.dp(this, 16);
            bp.rightMargin = Ui.dp(this, 16);
            bp.bottomMargin = Ui.dp(this, 8);
            banner.setLayoutParams(bp);
            LinearLayout col = column();
            col.addView(tv("Set as default SMS app", 13.5f, cText, true));
            col.addView(tv("To show new-message notifications and keep SMS on this device, make this your default SMS app.", 11.5f, cText2, false));
            banner.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView setBtn = tv("Set", 13, cAccentText, true);
            setBtn.setBackground(Ui.ripple(this, cAccent, 12));
            setBtn.setPadding(Ui.dp(this, 14), Ui.dp(this, 8), Ui.dp(this, 14), Ui.dp(this, 8));
            setBtn.setOnClickListener(v -> promptDefaultSms());
            banner.addView(setBtn);
            page.addView(banner);
        }

        // Tab chips: 108px tall => 36dp, fully rounded, scrollable, no counts, red dot
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        hs.setOverScrollMode(View.OVER_SCROLL_NEVER);
        hs.setClipToPadding(false);
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setGravity(Gravity.CENTER_VERTICAL);
        chips.setPadding(Ui.dp(this, 16), Ui.dp(this, 10), Ui.dp(this, 16), Ui.dp(this, 10));
        String[] names = {"Personal", "Transactions", "Promotions"};
        for (int i = 0; i < 3; i++) {
            final int cat = i;
            boolean selected = cat == category;
            FrameLayout chip = new FrameLayout(this);
            android.graphics.drawable.GradientDrawable cbg = new android.graphics.drawable.GradientDrawable();
            cbg.setCornerRadius(Ui.dp(this, 18));
            if (selected) {
                cbg.setColor(cChipSelected); // #5B78B8
            } else {
                cbg.setColor(Color.TRANSPARENT);
                cbg.setStroke(Ui.dp(this, 1), cChipBorder); // #3A3A3A
            }
            chip.setBackground(cbg);
            chip.setPadding(Ui.dp(this, 18), 0, Ui.dp(this, 18), 0);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(this, 36));
            clp.rightMargin = Ui.dp(this, 10);
            chip.setLayoutParams(clp);

            TextView t = new TextView(this);
            t.setText(names[i]);
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            t.setTextColor(Color.WHITE);
            t.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            t.setIncludeFontPadding(false);
            FrameLayout.LayoutParams tlp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.gravity = Gravity.CENTER;
            chip.addView(t, tlp);

            // red/coral dot 16px => 5dp at top-right of chip label
            View dot = new View(this);
            dot.setBackground(Ui.circle(this, cChipDot));
            FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(Ui.dp(this, 5), Ui.dp(this, 5));
            dlp.gravity = Gravity.TOP | Gravity.END;
            dlp.topMargin = Ui.dp(this, 7);
            dlp.rightMargin = -Ui.dp(this, 2);
            chip.addView(dot, dlp);

            chip.setOnClickListener(v -> {
                category = cat;
                store.setLastCategory(cat);
                showMessages();
            });
            chips.addView(chip);
        }
        hs.addView(chips);
        page.addView(hs);

        List<Models.Conversation> convs = repo.conversationsFor(category, store);
        if (store.unreadOnly()) {
            List<Models.Conversation> unread = new ArrayList<>();
            for (Models.Conversation c : convs) if (repo.unreadFor(c, store) > 0) unread.add(c);
            convs = unread;
        }
        final List<Models.Conversation> shownList = convs;

        if (convs.isEmpty()) {
            LinearLayout empty = column();
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, Ui.dp(this, 80), 0, 0);
            empty.addView(tv("No messages here", 15, cText2, false));
            empty.addView(space(6));
            empty.addView(tv("Your " + names[category] + " folder is empty.", 13, cText2, false));
            page.addView(empty, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        } else {
            ListView list = new ListView(this);
            list.setDivider(null);
            list.setDividerHeight(0);
            list.setClipToPadding(false);
            list.setPadding(0, 0, 0, Ui.dp(this, 90));
            list.setBackgroundColor(Color.TRANSPARENT);
            list.setAdapter(new ConversationAdapter(shownList));
            list.setOnItemClickListener((p1, v, pos, id) -> openConversation(shownList.get(pos).threadId));
            page.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        }

        root.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContent(root, false);
    }

    private class ConversationAdapter extends BaseAdapter {
        final List<Models.Conversation> items;

        ConversationAdapter(List<Models.Conversation> items) { this.items = items; }
        @Override public int getCount() { return items.size(); }
        @Override public Object getItem(int i) { return items.get(i); }
        @Override public long getItemId(int i) { return items.get(i).threadId; }

        @Override
        public View getView(int i, View reuse, ViewGroup parent) {
            Models.Conversation c = items.get(i);
            final int unread = repo.unreadFor(c, store);

            // Flat row: 227px tall => 76dp. No cards, no gaps.
            LinearLayout row = new LinearLayout(MainActivity.this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setLayoutParams(new android.widget.AbsListView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(MainActivity.this, 76)));
            row.setBackgroundColor(Color.TRANSPARENT);

            LinearLayout top = new LinearLayout(MainActivity.this);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setGravity(Gravity.CENTER_VERTICAL);
            // Row padding 48px L/R => 16dp
            top.setPadding(Ui.dp(MainActivity.this, 16), 0, Ui.dp(MainActivity.this, 16), 0);
            row.addView(top, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            // Avatar 120px => 40dp circle; letter ~30sp visual => 16sp scaled (use 16sp) / white 90%
            String letter = Util.initials(c.display);
            TextView av = new TextView(MainActivity.this);
            av.setText(letter);
            av.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            av.setTextColor(Color.argb(230, 255, 255, 255));
            av.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            av.setGravity(Gravity.CENTER);
            av.setIncludeFontPadding(false);
            av.setBackground(Ui.circle(MainActivity.this, avatarColorFor(c.address != null ? c.address : c.display)));
            LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(Ui.dp(MainActivity.this, 40), Ui.dp(MainActivity.this, 40));
            avLp.rightMargin = Ui.dp(MainActivity.this, 14);
            top.addView(av, avLp);

            // Middle: sender + preview
            LinearLayout mid = new LinearLayout(MainActivity.this);
            mid.setOrientation(LinearLayout.VERTICAL);
            mid.setGravity(Gravity.CENTER_VERTICAL);
            top.addView(mid, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView name = new TextView(MainActivity.this);
            name.setText(c.display);
            name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17); // spec: ~26sp
            name.setTextColor(Color.WHITE);
            name.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            name.setSingleLine(true);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            name.setIncludeFontPadding(false);
            mid.addView(name);

            TextView snip = new TextView(MainActivity.this);
            snip.setText(c.snippet == null ? "" : c.snippet.replace("\n", " "));
            snip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14); // spec: ~24sp
            snip.setTextColor(Color.parseColor("#B0B0B0"));
            snip.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            snip.setSingleLine(true);
            snip.setEllipsize(android.text.TextUtils.TruncateAt.END);
            snip.setIncludeFontPadding(false);
            LinearLayout.LayoutParams snipLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            snipLp.topMargin = Ui.dp(MainActivity.this, 3);
            mid.addView(snip, snipLp);

            // Right: timestamp top-right + unread badge
            LinearLayout right = new LinearLayout(MainActivity.this);
            right.setOrientation(LinearLayout.VERTICAL);
            right.setGravity(Gravity.END | Gravity.TOP);
            LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
            rightLp.leftMargin = Ui.dp(MainActivity.this, 10);
            rightLp.topMargin = Ui.dp(MainActivity.this, 14);
            top.addView(right, rightLp);

            TextView time = new TextView(MainActivity.this);
            time.setText(formatMsgTime(c.date));
            time.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12); // spec: ~20sp
            time.setTextColor(unread > 0 ? cTsUnread : cTsRead); // #7C94E0 unread / #9E9E9E read
            time.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            time.setIncludeFontPadding(false);
            time.setGravity(Gravity.END);
            right.addView(time);

            if (unread > 0) {
                TextView badge = new TextView(MainActivity.this);
                badge.setText(String.valueOf(unread));
                badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
                badge.setTextColor(Color.WHITE);
                badge.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                badge.setGravity(Gravity.CENTER);
                badge.setIncludeFontPadding(false);
                badge.setBackground(Ui.circle(MainActivity.this, cChipSelected)); // #5B78B8
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(Ui.dp(MainActivity.this, 20), Ui.dp(MainActivity.this, 20));
                blp.topMargin = Ui.dp(MainActivity.this, 8);
                blp.gravity = Gravity.END;
                right.addView(badge, blp);
            }

            // Divider: 1px #2A2A2A from x=192px(64dp) to x=1032px => left margin 64dp, right 16dp
            View div = new View(MainActivity.this);
            div.setBackgroundColor(cRowDivider);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(MainActivity.this, 1)));
            dlp.leftMargin = Ui.dp(MainActivity.this, 64);
            dlp.rightMargin = Ui.dp(MainActivity.this, 16);
            row.addView(div, dlp);

            final String addr = c.address;
            final long thread = c.threadId;
            row.setOnClickListener(v -> openConversation(thread));
            row.setOnLongClickListener(v -> {
                PopupMenu m = new PopupMenu(MainActivity.this, row);
                m.getMenu().add("Archive");
                m.getMenu().add("Block sender");
                m.getMenu().add("Mark as read");
                m.setOnMenuItemClickListener(item -> {
                    String t = item.getTitle().toString();
                    if (t.equals("Archive")) {
                        store.setArchived(thread, true);
                        toast("Chat archived");
                    } else if (t.equals("Block sender")) {
                        store.setBlocked(addr, true);
                        toast("Sender blocked");
                    } else {
                        store.markRead(thread, System.currentTimeMillis());
                    }
                    showMessages();
                    return true;
                });
                m.show();
                return true;
            });
            return row;
        }
    }

    // Avatar background hashed per sender (spec colors).
    private int avatarColorFor(String key) {
        int[] palette = new int[]{
                Color.parseColor("#0B1D2E"),
                Color.parseColor("#1E1B4B"),
                Color.parseColor("#2A0F4E"),
                Color.parseColor("#06332F")
        };
        if (key == null) key = "";
        int h = Math.abs(key.toLowerCase().hashCode());
        return palette[h % palette.length];
    }

    // 12-hour time with leading zero, uppercase AM/PM (e.g. 03:01 PM). For older messages show date.
    private String formatMsgTime(long ms) {
        if (ms <= 0) return "";
        java.util.Calendar now = java.util.Calendar.getInstance();
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.setTimeInMillis(ms);
        boolean sameDay = now.get(java.util.Calendar.YEAR) == c.get(java.util.Calendar.YEAR)
                && now.get(java.util.Calendar.DAY_OF_YEAR) == c.get(java.util.Calendar.DAY_OF_YEAR);
        if (sameDay) {
            java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault());
            return f.format(new java.util.Date(ms)).toUpperCase(java.util.Locale.getDefault());
        }
        // Yesterday or older: show short date to stay useful (spec screenshot shows times; keep compact)
        java.util.Calendar y = (java.util.Calendar) now.clone();
        y.add(java.util.Calendar.DAY_OF_YEAR, -1);
        boolean yesterday = y.get(java.util.Calendar.YEAR) == c.get(java.util.Calendar.YEAR)
                && y.get(java.util.Calendar.DAY_OF_YEAR) == c.get(java.util.Calendar.DAY_OF_YEAR);
        if (yesterday) return "Yesterday";
        java.text.SimpleDateFormat df = new java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault());
        return df.format(new java.util.Date(ms));
    }

    private void showOverflow(View anchor) {
        PopupMenu m = new PopupMenu(this, anchor);
        if (!Util.isDefaultSmsApp(this)) m.getMenu().add(0, 6, 0, "Set as default SMS app");
        m.getMenu().add(0, 1, 1, "Unread only").setCheckable(true).setChecked(store.unreadOnly());
        m.getMenu().add(0, 2, 2, "Mark all as read");
        m.getMenu().add(0, 3, 3, "Archive");
        m.getMenu().add(0, 4, 4, "Blocked");
        m.getMenu().add(0, 5, 5, "Settings");
        m.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 6:
                    promptDefaultSms();
                    return true;
                case 1:
                    store.setUnreadOnly(!store.unreadOnly());
                    showMessages();
                    return true;
                case 2:
                    store.markAllRead(repo.conversations);
                    toast("All conversations marked read");
                    showMessages();
                    return true;
                case 3:
                    showArchived();
                    return true;
                case 4:
                    showBlocked();
                    return true;
                case 5:
                    showSettings();
                    return true;
            }
            return false;
        });
        m.show();
    }

    private void promptDefaultSms() {
        if (Util.isDefaultSmsApp(this)) {
            toast("Already the default SMS app");
            return;
        }
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            android.app.role.RoleManager rm = (android.app.role.RoleManager) getSystemService(android.app.role.RoleManager.class);
            if (rm != null && rm.isRoleAvailable(android.app.role.RoleManager.ROLE_SMS) && !rm.isRoleHeld(android.app.role.RoleManager.ROLE_SMS)) {
                startActivityForResult(rm.createRequestRoleIntent(android.app.role.RoleManager.ROLE_SMS), 11);
                return;
            }
        }
        Intent i = new Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT);
        i.putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, getPackageName());
        try {
            startActivityForResult(i, 11);
        } catch (Exception e) {
            toast("Could not open default SMS settings");
        }
    }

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

    private void messageMenu(Models.Message m) {
        PopupMenu p = new PopupMenu(this, content);
        p.getMenu().add("Copy message");
        if (Classifier.otp(m.body) != null) p.getMenu().add("Copy OTP");
        p.getMenu().add("Share");
        p.setOnMenuItemClickListener(item -> {
            String t = item.getTitle().toString();
            if (t.equals("Copy message")) {
                copyToClipboard("Message", m.body);
            } else if (t.equals("Copy OTP")) {
                copyToClipboard("OTP", Classifier.otp(m.body));
            } else {
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("text/plain");
                i.putExtra(Intent.EXTRA_TEXT, m.body);
                startActivity(Intent.createChooser(i, "Share message"));
            }
            return true;
        });
        p.show();
    }

    private void conversationMenu(Models.Conversation c) {
        PopupMenu p = new PopupMenu(this, content);
        p.getMenu().add("Archive chat");
        p.getMenu().add("Block sender");
        p.getMenu().add("Call");
        p.getMenu().add("Copy number");
        p.setOnMenuItemClickListener(item -> {
            String t = item.getTitle().toString();
            if (t.equals("Archive chat")) {
                store.setArchived(c.threadId, true);
                toast("Chat archived");
                goBack();
            } else if (t.equals("Block sender")) {
                store.setBlocked(c.address, true);
                toast("Sender blocked");
                goBack();
            } else if (t.equals("Call")) {
                try {
                    startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + c.address)));
                } catch (Exception e) {
                    toast("Cannot open dialer");
                }
            } else {
                copyToClipboard("Number", c.address);
            }
            return true;
        });
        p.show();
    }

    private void copyToClipboard(String label, String text) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText(label, text));
            toast(label + " copied");
        }
    }

    private void sendSms(String address, String text) {
        if (checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            toast("SMS permission not granted");
            return;
        }
        try {
            SmsManager.getDefault().sendTextMessage(address, null, text, null, null);
            toast("Message sent");
        } catch (Exception e) {
            toast("Could not send message");
        }
    }

    // ---------- search ----------

    private void showSearch() {
        LinearLayout page = column();
        page.setBackgroundColor(cBg);
        LinearLayout h = row();
        h.setPadding(Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 8));
        h.addView(iconBtn(R.drawable.ic_back, this::goBack));
        h.addView(hspace(4));
        EditText et = new EditText(this);
        et.setHint("Search messages");
        et.setSingleLine(true);
        et.setTextSize(15);
        et.setTextColor(cText);
        et.setHintTextColor(cText2);
        et.setBackground(Ui.round(this, 22, cSurface2));
        et.setPadding(Ui.dp(this, 16), Ui.dp(this, 8), Ui.dp(this, 16), Ui.dp(this, 8));
        et.setInputType(InputType.TYPE_CLASS_TEXT);
        h.addView(et, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        page.addView(h);

        LinearLayout results = column();
        results.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), Ui.dp(this, 24));
        ScrollView sv = new ScrollView(this);
        sv.addView(results);
        page.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                renderSearchResults(results, s.toString());
            }
        });
        setContent(page, true);
        et.requestFocus();
        renderSearchResults(results, "");
    }

    private void renderSearchResults(LinearLayout parent, String q) {
        parent.removeAllViews();
        String query = q.trim().toLowerCase();
        int shown = 0;
        for (Models.Message m : repo.messages) {
            if (query.isEmpty()) {
                if (shown >= 20) break;
            } else if (!m.body.toLowerCase().contains(query) && !m.address.toLowerCase().contains(query)) {
                continue;
            }
            if (store.isBlocked(m.address)) continue;
            final long thread = m.threadId;
            LinearLayout card = column();
            card.setBackground(Ui.ripple(this, cSurface, 14));
            card.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cp.bottomMargin = Ui.dp(this, 8);
            card.setLayoutParams(cp);
            LinearLayout top = row();
            top.addView(tv(repo.displayName(m.address), 14, cText, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            top.addView(tv(Util.listStamp(m.date), 11, cText2, false));
            card.addView(top);
            card.addView(space(3));
            card.addView(tv(Util.ellipsize(m.body, 160), 13, cText2, false));
            card.setOnClickListener(v -> openConversation(thread));
            parent.addView(card);
            shown++;
            if (query.isEmpty() && shown >= 20) break;
        }
        if (shown == 0) {
            TextView t = tv(query.isEmpty() ? "Type to search all your messages" : "No messages found", 13, cText2, false);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, Ui.dp(this, 40), 0, 0);
            parent.addView(t);
        }
    }

    // ---------- reminders ----------

    private void showReminders() {
        LinearLayout page = column();
        page.setBackgroundColor(cBg);
        page.addView(header("Reminders", false));

        LinearLayout pills = row();
        pills.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 14), Ui.dp(this, 10));
        TextView all = pill("All Reminders", reminderTab == 0, () -> { reminderTab = 0; showReminders(); });
        TextView hist = pill("History", reminderTab == 1, () -> { reminderTab = 1; showReminders(); });
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pp.rightMargin = Ui.dp(this, 8);
        pills.addView(all, pp);
        pills.addView(hist);
        page.addView(pills);

        List<Models.Reminder> list = new ArrayList<>();
        list.addAll(store.manualReminders());
        list.addAll(repo.autoReminders(store));
        long now = System.currentTimeMillis();
        List<Models.Reminder> shown = new ArrayList<>();
        for (Models.Reminder r : list) {
            boolean past = r.dueAt < now || r.done;
            if (reminderTab == 0 && !past) shown.add(r);
            if (reminderTab == 1 && past) shown.add(r);
        }
        java.util.Collections.sort(shown, (a, b) -> Long.compare(a.dueAt, b.dueAt));
        if (reminderTab == 1) java.util.Collections.reverse(shown);

        ScrollView sv = new ScrollView(this);
        LinearLayout col = column();
        col.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), Ui.dp(this, 96));
        if (shown.isEmpty()) {
            LinearLayout empty = column();
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, Ui.dp(this, 90), 0, 0);
            empty.addView(tv(reminderTab == 0 ? "No reminders in sight" : "No past reminders", 15, cText2, false));
            empty.addView(space(6));
            empty.addView(tv("Bills and EMIs found in your messages appear here.", 13, cText2, false));
            col.addView(empty);
        }
        for (Models.Reminder r : shown) col.addView(reminderCard(r));
        sv.addView(col);
        page.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        FrameLayout holder = new FrameLayout(this);
        holder.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView fab = tv("+", 26, cAccentText, false);
        fab.setGravity(Gravity.CENTER);
        fab.setBackground(Ui.circle(this, cAccent));
        fab.setElevation(Ui.dp(this, 6));
        FrameLayout.LayoutParams fp = new FrameLayout.LayoutParams(Ui.dp(this, 56), Ui.dp(this, 56));
        fp.gravity = Gravity.BOTTOM | Gravity.END;
        fp.rightMargin = Ui.dp(this, 18);
        fp.bottomMargin = Ui.dp(this, 20);
        fab.setLayoutParams(fp);
        fab.setOnClickListener(v -> newReminderDialog());
        holder.addView(fab);
        setContent(holder, false);
    }

    private View reminderCard(Models.Reminder r) {
        LinearLayout card = row();
        card.setBackground(Ui.ripple(this, cSurface, 16));
        card.setPadding(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cp.bottomMargin = Ui.dp(this, 8);
        card.setLayoutParams(cp);

        String letter = Util.initials(r.bank == null || r.bank.isEmpty() ? r.title : r.bank);
        TextView av = circle(letter, 42, cAccentSoft, cAccent);
        card.addView(av);
        card.addView(hspace(12));

        LinearLayout col = column();
        LinearLayout top = row();
        top.addView(tv(r.bank == null || r.bank.isEmpty() ? "Reminder" : r.bank, 14, cText, true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(tv(Util.fullDate(r.dueAt), 11, cText2, false));
        col.addView(top);
        col.addView(space(3));
        if (!r.amount.isEmpty()) {
            col.addView(tv("Bill Amount", 10, cText2, false));
            col.addView(tv(Util.money(parseAmount(r.amount)), 19, cText, true));
        } else {
            col.addView(tv(Util.ellipsize(r.subtitle, 70), 12, cText2, false));
        }
        card.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView pay = tv("Pay now", 12, cAccent, true);
        pay.setBackground(Ui.roundStroke(this, 18, 0x00000000, cAccent, 1));
        pay.setPadding(Ui.dp(this, 12), Ui.dp(this, 7), Ui.dp(this, 12), Ui.dp(this, 7));
        pay.setOnClickListener(v -> {
            if (r.messageId > 0) openConversationByMessage(r);
            else toast("Open your bank app to pay " + (r.amount.isEmpty() ? "" : Util.money(parseAmount(r.amount))));
        });
        card.addView(pay);

        card.setOnClickListener(v -> {
            if (r.auto) openConversationByMessage(r);
            else editReminder(r);
        });
        card.setOnLongClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setItems(new String[]{"Mark done", "Delete", "View message"}, (d, which) -> {
                        if (which == 0) {
                            if (!r.auto) {
                                List<Models.Reminder> manual = store.manualReminders();
                                for (Models.Reminder x : manual) if (x.id.equals(r.id)) x.done = true;
                                store.saveManual(manual);
                                ReminderScheduler.cancel(this, r.id);
                            } else {
                                store.dismiss(r.id);
                            }
                            showReminders();
                        } else if (which == 1) {
                            if (!r.auto) {
                                List<Models.Reminder> manual = store.manualReminders();
                                List<Models.Reminder> keep = new ArrayList<>();
                                for (Models.Reminder x : manual) if (!x.id.equals(r.id)) keep.add(x);
                                store.saveManual(keep);
                                ReminderScheduler.cancel(this, r.id);
                            } else {
                                store.dismiss(r.id);
                            }
                            showReminders();
                        } else {
                            if (r.auto) openConversationByMessage(r);
                        }
                    }).show();
            return true;
        });
        return card;
    }

    private void openConversationByMessage(Models.Reminder r) {
        for (Models.Message m : repo.messages) {
            if (m.id == r.messageId) {
                openConversation(m.threadId);
                return;
            }
        }
        toast("Original message no longer available");
    }

    private double parseAmount(String s) {
        try {
            return Double.parseDouble(s.replace(",", "").trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private void newReminderDialog() {
        LinearLayout box = column();
        box.setPadding(Ui.dp(this, 20), Ui.dp(this, 12), Ui.dp(this, 20), 0);
        EditText title = new EditText(this);
        title.setHint("Drink water, go for walk, take medicine…");
        title.setTextSize(15);
        box.addView(title);
        EditText note = new EditText(this);
        note.setHint("Description (optional)");
        note.setTextSize(14);
        box.addView(note);
        final long[] when = {System.currentTimeMillis() + 3600_000L};
        TextView date = tv("Date: " + Util.fullDate(when[0]) + "  ·  " + Util.time(when[0]), 13, cAccent, true);
        date.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 8));
        date.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(when[0]);
            new DatePickerDialog(this, (dp, y, m, d) -> {
                Calendar n = Calendar.getInstance();
                n.setTimeInMillis(when[0]);
                n.set(y, m, d);
                when[0] = n.getTimeInMillis();
                new TimePickerDialog(this, (tp, hh, mm) -> {
                    Calendar n2 = Calendar.getInstance();
                    n2.setTimeInMillis(when[0]);
                    n2.set(Calendar.HOUR_OF_DAY, hh);
                    n2.set(Calendar.MINUTE, mm);
                    when[0] = n2.getTimeInMillis();
                    date.setText("Date: " + Util.fullDate(when[0]) + "  ·  " + Util.time(when[0]));
                }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), false).show();
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });
        box.addView(date);

        new AlertDialog.Builder(this)
                .setTitle("New Reminder")
                .setView(box)
                .setPositiveButton("Save", (d, w) -> {
                    Models.Reminder r = new Models.Reminder();
                    r.id = "m" + System.currentTimeMillis();
                    r.title = title.getText().toString().trim();
                    if (r.title.isEmpty()) r.title = "Reminder";
                    r.subtitle = note.getText().toString().trim();
                    r.dueAt = when[0];
                    r.bank = "Reminder";
                    List<Models.Reminder> list = store.manualReminders();
                    list.add(r);
                    store.saveManual(list);
                    ReminderScheduler.schedule(this, r);
                    toast("Reminder saved");
                    showReminders();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void editReminder(Models.Reminder r) {
        LinearLayout box = column();
        box.setPadding(Ui.dp(this, 20), Ui.dp(this, 12), Ui.dp(this, 20), 0);
        EditText title = new EditText(this);
        title.setText(r.title);
        box.addView(title);
        new AlertDialog.Builder(this)
                .setTitle("Edit Reminder")
                .setView(box)
                .setPositiveButton("Save", (d, w) -> {
                    List<Models.Reminder> list = store.manualReminders();
                    for (Models.Reminder x : list) {
                        if (x.id.equals(r.id)) x.title = title.getText().toString().trim();
                    }
                    store.saveManual(list);
                    showReminders();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private TextView sectionLabel(String s) {
        TextView t = tv(s, 11, cText2, true);
        t.setLetterSpacing(0.06f);
        t.setPadding(Ui.dp(this, 4), Ui.dp(this, 4), 0, Ui.dp(this, 6));
        return t;
    }

    // ---------- finance ----------

    private List<Models.Transaction> moneyTxns() {
        return repo.moneyTransactions(store);
    }

    private double[] totalsFor(List<Models.Transaction> txns, Calendar ref) {
        double spent = 0, earned = 0;
        Calendar c = Calendar.getInstance();
        for (Models.Transaction t : txns) {
            c.setTimeInMillis(t.date);
            if (c.get(Calendar.YEAR) != ref.get(Calendar.YEAR) || c.get(Calendar.MONTH) != ref.get(Calendar.MONTH))
                continue;
            if (t.debit) spent += t.amount;
            else earned += t.amount;
        }
        return new double[]{spent, earned};
    }

    private java.util.LinkedHashMap<String, double[]> categoriesFor(List<Models.Transaction> txns, Calendar ref) {
        java.util.HashMap<String, double[]> map = new java.util.HashMap<>();
        Calendar c = Calendar.getInstance();
        for (Models.Transaction t : txns) {
            if (!t.debit) continue;
            c.setTimeInMillis(t.date);
            if (c.get(Calendar.YEAR) != ref.get(Calendar.YEAR) || c.get(Calendar.MONTH) != ref.get(Calendar.MONTH))
                continue;
            String cat = t.category == null || t.category.isEmpty() ? "Unknown" : t.category;
            double[] v = map.get(cat);
            if (v == null) {
                v = new double[]{0, 0};
                map.put(cat, v);
            }
            v[0] += t.amount;
            v[1] += 1;
        }
        List<java.util.Map.Entry<String, double[]>> list = new ArrayList<>(map.entrySet());
        java.util.Collections.sort(list, (a, b) -> Double.compare(b.getValue()[0], a.getValue()[0]));
        java.util.LinkedHashMap<String, double[]> out = new java.util.LinkedHashMap<>();
        for (java.util.Map.Entry<String, double[]> e : list) out.put(e.getKey(), e.getValue());
        return out;
    }

    private String monthName(Calendar c) {
        return c.getDisplayName(Calendar.MONTH, Calendar.LONG, java.util.Locale.ENGLISH);
    }

    private String monthShort(Calendar c) {
        return c.getDisplayName(Calendar.MONTH, Calendar.SHORT, java.util.Locale.ENGLISH)
                + "'" + String.format(java.util.Locale.US, "%02d", c.get(Calendar.YEAR) % 100);
    }

    private String compact(double v) {
        if (v >= 100000) return String.format(java.util.Locale.US, "₹%.1fL", v / 100000);
        if (v >= 1000) return String.format(java.util.Locale.US, "₹%.1fK", v / 1000);
        return "₹" + Math.round(v);
    }

    private int categoryColor(String cat) {
        for (int i = 0; i < Classifier.SPEND_CATEGORIES.length; i++) {
            if (Classifier.SPEND_CATEGORIES[i].equals(cat)) return CAT_COLORS[i % CAT_COLORS.length];
        }
        return CAT_COLORS[CAT_COLORS.length - 1];
    }

    private View dot(int color, int sizeDp) {
        View v = new View(this);
        v.setBackground(Ui.circle(this, color));
        v.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, sizeDp), Ui.dp(this, sizeDp)));
        return v;
    }

    private ProgressBar progressBar(double ratio) {
        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pb.setMax(1000);
        pb.setProgress((int) Math.max(0, Math.min(1000, Math.round(ratio * 1000))));
        pb.getProgressDrawable().setColorFilter(ratio > 1 ? cDebit : cAccent, android.graphics.PorterDuff.Mode.SRC_IN);
        return pb;
    }

    private void showMoney() {
        LinearLayout page = column();
        page.setBackgroundColor(cBg);
        LinearLayout h = header("Finance", false);
        h.addView(iconBtn(R.drawable.ic_add, this::showAddTransaction));
        page.addView(h);

        ScrollView sv = new ScrollView(this);
        LinearLayout col = column();
        col.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), Ui.dp(this, 30));

        List<Models.Transaction> txns = moneyTxns();
        Calendar now = Calendar.getInstance();
        double[] sums = totalsFor(txns, now);
        double spent = sums[0], earned = sums[1];
        double budget = store.monthlyBudget();

        LinearLayout hero = column();
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        hero.setBackground(Ui.round(this, 20, cAccent));
        hero.setPadding(Ui.dp(this, 16), Ui.dp(this, 18), Ui.dp(this, 16), Ui.dp(this, 18));
        TextView cap = tv("SPENT IN " + monthName(now).toUpperCase(java.util.Locale.US), 11,
                Ui.withAlpha(cAccentText, 200), true);
        cap.setLetterSpacing(0.08f);
        hero.addView(cap);
        hero.addView(space(6));
        hero.addView(tv(Util.money(spent), 30, cAccentText, true));
        hero.addView(space(4));
        hero.addView(tv(earned > 0 ? Util.money(earned) + " earned this month" : "No income recorded this month",
                11, Ui.withAlpha(cAccentText, 205), false));
        col.addView(hero);
        col.addView(space(10));

        LinearLayout tiles = row();
        LinearLayout incomeTile = moneyTile("Income", Util.money(earned), "this month",
                () -> showMoneyTransactions(2));
        LinearLayout budgetTile = moneyTile("Monthly budget",
                budget > 0 ? Util.money(budget) : "Set monthly budget",
                budget > 0 ? (budget >= spent ? Util.money(budget - spent) + " left" : Util.money(spent - budget) + " over")
                        : "Tap to plan your month",
                this::showBudgetDialog);
        LinearLayout.LayoutParams t1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        t1.rightMargin = Ui.dp(this, 8);
        tiles.addView(incomeTile, t1);
        tiles.addView(budgetTile, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        col.addView(tiles);

        if (budget > 0) {
            col.addView(space(10));
            LinearLayout bp = column();
            bp.setBackground(Ui.round(this, 16, cSurface));
            bp.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
            LinearLayout top = row();
            top.addView(tv("Budget used", 13, cText, true),
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            top.addView(tv((int) Math.round(spent / budget * 100) + "%", 12,
                    spent > budget ? cDebit : cText2, true));
            bp.addView(top);
            bp.addView(space(8));
            bp.addView(progressBar(budget <= 0 ? 0 : spent / budget),
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 6)));
            bp.addView(space(6));
            bp.addView(tv(Util.money(spent) + " of " + Util.money(budget), 11, cText2, false));
            col.addView(bp);
        }

        col.addView(space(10));
        LinearLayout shortcuts = row();
        java.util.LinkedHashMap<String, double[]> cats = categoriesFor(txns, now);
        String topCat = cats.isEmpty() ? "No spends yet" : cats.keySet().iterator().next();
        LinearLayout tr = shortcutTile(R.drawable.ic_trends, "Trends", "Last 6 months", this::showMoneyTrends);
        LinearLayout ca = shortcutTile(R.drawable.ic_pie, "Categories", topCat, this::showMoneyCategories);
        LinearLayout.LayoutParams s1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        s1.rightMargin = Ui.dp(this, 8);
        shortcuts.addView(tr, s1);
        shortcuts.addView(ca, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        col.addView(shortcuts);
        col.addView(space(10));

        Calendar prev = (Calendar) now.clone();
        prev.add(Calendar.MONTH, -1);
        double[] ps = totalsFor(txns, prev);
        LinearLayout last = column();
        last.setBackground(Ui.ripple(this, cSurface, 16));
        last.setPadding(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14));
        TextView chip = tv("Last Month", 11, cAccent, true);
        chip.setBackground(Ui.pill(this, cAccentSoft));
        chip.setPadding(Ui.dp(this, 12), Ui.dp(this, 6), Ui.dp(this, 12), Ui.dp(this, 6));
        last.addView(chip);
        last.addView(space(10));
        last.addView(tv(Util.money(ps[0]) + " spent & " + Util.money(ps[1]) + " earned", 16, cText, true));
        last.addView(space(3));
        last.addView(tv("Review transactions in " + monthName(prev), 12, cText2, false));
        last.setOnClickListener(v -> showMonthReview(1));
        col.addView(last);

        List<Models.Reminder> bills = upcomingBills();
        if (!bills.isEmpty()) {
            col.addView(space(16));
            LinearLayout bh = row();
            bh.addView(sectionLabel("Bills & statements"),
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            double total = 0;
            for (Models.Reminder r : bills) total += parseAmount(r.amount);
            if (total > 0) bh.addView(tv("Total " + Util.money(total), 11, cText2, true));
            col.addView(bh);
            int shownBills = 0;
            for (Models.Reminder r : bills) {
                if (shownBills >= 3) break;
                col.addView(billCard(r));
                shownBills++;
            }
        }

        col.addView(space(12));
        col.addView(sectionLabel("Categories"));
        if (cats.isEmpty()) {
            col.addView(tv("No spends this month yet.", 13, cText2, false));
        } else {
            int shownCats = 0;
            for (java.util.Map.Entry<String, double[]> e : cats.entrySet()) {
                if (shownCats >= 3) break;
                col.addView(moneyCategoryRow(e.getKey(), e.getValue()[0], e.getValue()[1]));
                shownCats++;
            }
            if (cats.size() > 3) {
                TextView all = tv("See all categories ›", 12, cAccent, true);
                all.setPadding(Ui.dp(this, 4), Ui.dp(this, 4), 0, Ui.dp(this, 4));
                all.setOnClickListener(v -> showMoneyCategories());
                col.addView(all);
            }
        }

        col.addView(space(12));
        LinearLayout rh = row();
        rh.addView(sectionLabel("Recent transactions"),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView add = tv("+ Add", 12, cAccent, true);
        add.setPadding(Ui.dp(this, 8), Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 6));
        add.setOnClickListener(v -> showAddTransaction());
        rh.addView(add);
        col.addView(rh);
        int shownTx = 0;
        for (Models.Transaction t : txns) {
            if (shownTx >= 8) break;
            col.addView(moneyTxnRow(t));
            shownTx++;
        }
        if (shownTx == 0) {
            col.addView(tv("No transactions yet. Tap + Add or wait for a bank SMS.", 13, cText2, false));
        } else if (txns.size() > 8) {
            TextView all = tv("See all transactions ›", 12, cAccent, true);
            all.setPadding(Ui.dp(this, 4), Ui.dp(this, 4), 0, Ui.dp(this, 4));
            all.setOnClickListener(v -> showMoneyTransactions(0));
            col.addView(all);
        }

        List<Models.Account> accounts = repo.accounts();
        col.addView(space(12));
        col.addView(sectionLabel("Accounts"));
        boolean anyAccount = false;
        for (Models.Account a : accounts) {
            if (!"Account".equals(a.kind)) continue;
            col.addView(moneyAccountCard(a));
            anyAccount = true;
        }
        if (!anyAccount) col.addView(tv("No bank accounts in sight", 13, cText2, false));
        boolean anyCard = false;
        for (Models.Account a : accounts) if ("Credit Card".equals(a.kind)) anyCard = true;
        if (anyCard) {
            col.addView(space(10));
            col.addView(sectionLabel("Credit cards"));
            for (Models.Account a : accounts) if ("Credit Card".equals(a.kind)) col.addView(moneyAccountCard(a));
        }

        col.addView(space(16));
        TextView note = tv("Your money view is built only from SMS on this phone and stays on your device.", 10.5f, cText2, false);
        note.setGravity(Gravity.CENTER);
        note.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), 0);
        col.addView(note);

        sv.addView(col);
        page.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContent(page, false);
    }

    private LinearLayout moneyTile(String label, String value, String sub, Runnable click) {
        LinearLayout card = column();
        card.setBackground(Ui.ripple(this, cSurface, 16));
        card.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        card.addView(tv(label, 11, cText2, false));
        card.addView(space(3));
        card.addView(tv(value, 14.5f, cText, true));
        card.addView(space(2));
        card.addView(tv(sub, 10.5f, cText2, false));
        if (click != null) card.setOnClickListener(v -> click.run());
        return card;
    }

    private LinearLayout shortcutTile(int icon, String title, String sub, Runnable click) {
        LinearLayout card = row();
        card.setBackground(Ui.ripple(this, cSurface, 16));
        card.setPadding(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12));
        ImageView iv = new ImageView(this);
        iv.setImageResource(icon);
        iv.setColorFilter(cAccent);
        iv.setBackground(Ui.circle(this, cAccentSoft));
        iv.setPadding(Ui.dp(this, 7), Ui.dp(this, 7), Ui.dp(this, 7), Ui.dp(this, 7));
        card.addView(iv, new LinearLayout.LayoutParams(Ui.dp(this, 34), Ui.dp(this, 34)));
        card.addView(hspace(10));
        LinearLayout col = column();
        col.addView(tv(title, 13.5f, cText, true));
        col.addView(tv(Util.ellipsize(sub, 18), 10.5f, cText2, false));
        card.addView(col);
        card.setOnClickListener(v -> click.run());
        return card;
    }

    private View moneyTxnRow(Models.Transaction t) {
        String label = t.merchant == null || t.merchant.isEmpty()
                ? (t.bank == null || t.bank.isEmpty() ? "Transaction" : t.bank)
                : t.merchant;
        int color = categoryColor(t.category);
        LinearLayout card = row();
        card.setBackground(Ui.ripple(this, cSurface, 16));
        card.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cp.bottomMargin = Ui.dp(this, 6);
        card.setLayoutParams(cp);
        card.addView(circle(Util.initials(label), 40, Ui.withAlpha(color, 40), color));
        card.addView(hspace(12));
        LinearLayout mid = column();
        mid.addView(tv(Util.ellipsize(label, 30), 13.5f, cText, true));
        String cat = t.category == null || t.category.isEmpty() ? "Unknown" : t.category;
        mid.addView(tv(cat + "  ·  " + Util.listStamp(t.date), 11, cText2, false));
        card.addView(mid, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout right = column();
        right.setGravity(Gravity.END);
        right.addView(tv((t.debit ? "− " : "+ ") + Util.money(t.amount), 13, t.debit ? cDebit : cCredit, true));
        right.addView(tv(t.manual ? "Manual" : (t.bank.isEmpty() ? "SMS" : t.bank), 10, cText2, false));
        card.addView(right);
        card.setOnClickListener(v -> transactionDialog(t));
        return card;
    }

    private View moneyCategoryRow(String cat, double total, double count) {
        int color = categoryColor(cat);
        java.util.Map<String, Double> budgets = store.categoryBudgets();
        Double b = budgets.get(cat);
        double budget = b == null ? 0 : b;
        LinearLayout card = column();
        card.setBackground(Ui.ripple(this, cSurface, 16));
        card.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cp.bottomMargin = Ui.dp(this, 6);
        card.setLayoutParams(cp);

        LinearLayout top = row();
        top.addView(dot(color, 10));
        top.addView(hspace(10));
        top.addView(tv(cat, 14, cText, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(tv(Util.money(total), 14, cText, true));
        card.addView(top);

        LinearLayout sub = row();
        sub.setPadding(Ui.dp(this, 20), Ui.dp(this, 3), 0, 0);
        sub.addView(tv((int) count + (count == 1 ? " spend" : " spends"), 11, cText2, false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        sub.addView(tv(budget > 0 ? (int) Math.round(total / budget * 100) + "% of " + Util.money(budget) : "Set budget ›",
                11, budget > 0 && total > budget ? cDebit : (budget > 0 ? cText2 : cAccent), true));
        card.addView(sub);
        if (budget > 0) {
            card.addView(space(6));
            card.addView(progressBar(total / budget),
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 4)));
        }
        card.setOnClickListener(v -> showCategoryDetail(cat));
        return card;
    }

    private View moneyAccountCard(Models.Account a) {
        LinearLayout card = row();
        card.setBackground(Ui.ripple(this, cSurface, 16));
        card.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cp.bottomMargin = Ui.dp(this, 8);
        card.setLayoutParams(cp);
        card.addView(circle(Util.initials(a.bank), 40, cAccentSoft, cAccent));
        card.addView(hspace(12));
        LinearLayout col = column();
        col.addView(tv(a.bank + " XX" + a.last4, 14, cText, true));
        col.addView(tv(a.kind + " · " + a.balanceLabel + " on " + Util.shortDate(a.updatedAt), 11, cText2, false));
        card.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(tv(Util.money(a.balance), 14, cText, true));
        card.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle(a.bank + " XX" + a.last4)
                .setMessage(a.kind + "\n" + a.balanceLabel + ": " + Util.money(a.balance)
                        + "\nUpdated from SMS on " + Util.fullDate(a.updatedAt)
                        + "\n\nBalance comes from bank SMS; the actual bank balance may be different.")
                .setPositiveButton("Close", null)
                .show());
        return card;
    }

    private List<Models.Reminder> upcomingBills() {
        List<Models.Reminder> out = new ArrayList<>();
        long now = System.currentTimeMillis();
        for (Models.Reminder r : store.manualReminders()) {
            if (!r.done && r.dueAt >= now - 86400000L) out.add(r);
        }
        for (Models.Reminder r : repo.autoReminders(store)) {
            if (!r.done && r.dueAt >= now - 86400000L) out.add(r);
        }
        java.util.Collections.sort(out, (a, b) -> Long.compare(a.dueAt, b.dueAt));
        return out;
    }

    private View billCard(Models.Reminder r) {
        LinearLayout card = row();
        card.setBackground(Ui.ripple(this, cSurface, 16));
        card.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cp.bottomMargin = Ui.dp(this, 8);
        card.setLayoutParams(cp);

        LinearLayout left = column();
        left.addView(tv(r.bank == null || r.bank.isEmpty() ? "Statement" : r.bank, 13, cText, true));
        String due = dueText(r.dueAt);
        left.addView(tv(Util.shortDate(r.dueAt) + " · " + due, 11,
                due.equals("Overdue") ? cDebit : cText2, false));
        card.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout right = column();
        right.setGravity(Gravity.END);
        if (!r.amount.isEmpty()) right.addView(tv(Util.money(parseAmount(r.amount)), 15, cText, true));
        TextView pay = tv("Mark as paid", 11, cAccent, true);
        pay.setPadding(0, Ui.dp(this, 4), 0, 0);
        right.addView(pay);
        card.addView(right);

        card.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Mark as paid?")
                .setMessage((r.bank.isEmpty() ? "Statement" : r.bank) + (r.amount.isEmpty() ? "" : " · " + Util.money(parseAmount(r.amount)))
                        + "\nThis only clears it from your Finance tab.")
                .setPositiveButton("Mark as paid", (d, w) -> markBillPaid(r))
                .setNegativeButton("Cancel", null)
                .show());
        return card;
    }

    private String dueText(long dueAt) {
        long diff = dueAt - System.currentTimeMillis();
        if (diff < 0) return "Overdue";
        if (diff < 86400000L) return "Due today";
        long days = diff / 86400000L + 1;
        return "in " + days + " days";
    }

    private void markBillPaid(Models.Reminder r) {
        if (r.auto) {
            store.dismiss(r.id);
        } else {
            List<Models.Reminder> list = store.manualReminders();
            for (Models.Reminder x : list) if (x.id.equals(r.id)) x.done = true;
            store.saveManual(list);
        }
        toast("Marked as paid");
        showMoney();
    }

    // ---------- finance sub-screens ----------

    private void showMoneyTrends() {
        LinearLayout page = column();
        page.setBackgroundColor(cBg);
        page.addView(header("Trends", true));
        ScrollView sv = new ScrollView(this);
        LinearLayout col = column();
        col.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 30));

        Calendar now = Calendar.getInstance();
        List<Models.Transaction> txns = moneyTxns();
        double max = 1;
        for (int i = 5; i >= 0; i--) {
            Calendar m = (Calendar) now.clone();
            m.add(Calendar.MONTH, -i);
            max = Math.max(max, totalsFor(txns, m)[0]);
        }

        LinearLayout chart = row();
        chart.setGravity(Gravity.BOTTOM);
        chart.setPadding(0, Ui.dp(this, 10), 0, 0);
        for (int i = 5; i >= 0; i--) {
            Calendar m = (Calendar) now.clone();
            m.add(Calendar.MONTH, -i);
            double[] s = totalsFor(txns, m);
            LinearLayout c = column();
            c.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            c.addView(tv(compact(s[0]), 9, cText2, false));
            c.addView(space(3));
            View bar = new View(this);
            bar.setBackground(Ui.round(this, 5, i == 0 ? cAccent : Ui.withAlpha(cAccent, 110)));
            int height = (int) (Ui.dp(this, 120) * (s[0] / max));
            height = Math.max(Ui.dp(this, 3), height);
            c.addView(bar, new LinearLayout.LayoutParams(Ui.dp(this, 22), height));
            c.addView(space(4));
            c.addView(tv(monthShort(m), 10, i == 0 ? cText : cText2, i == 0));
            chart.addView(c, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        col.addView(chart);
        col.addView(space(18));

        for (int i = 5; i >= 0; i--) {
            Calendar m = (Calendar) now.clone();
            m.add(Calendar.MONTH, -i);
            double[] s = totalsFor(txns, m);
            final int back = i;
            LinearLayout card = row();
            card.setBackground(Ui.ripple(this, cSurface, 14));
            card.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cp.bottomMargin = Ui.dp(this, 6);
            card.setLayoutParams(cp);
            LinearLayout left = column();
            left.addView(tv(monthName(m) + " " + m.get(Calendar.YEAR), 13.5f, cText, true));
            left.addView(tv(Util.money(s[0]) + " spent  ·  " + Util.money(s[1]) + " earned", 11, cText2, false));
            card.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            card.addView(tv("›", 20, cText2, false));
            card.setOnClickListener(v -> showMonthReview(back));
            col.addView(card);
        }

        sv.addView(col);
        page.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContent(page, true);
    }

    private void showMoneyCategories() {
        LinearLayout page = column();
        page.setBackgroundColor(cBg);
        page.addView(header("Categories", true));
        ScrollView sv = new ScrollView(this);
        LinearLayout col = column();
        col.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 30));

        Calendar now = Calendar.getInstance();
        List<Models.Transaction> txns = moneyTxns();
        double spent = totalsFor(txns, now)[0];
        java.util.LinkedHashMap<String, double[]> cats = categoriesFor(txns, now);

        if (cats.isEmpty()) {
            col.addView(tv("No spends this month yet.", 14, cText2, false));
        } else {
            List<Float> vals = new ArrayList<>();
            List<Integer> cols = new ArrayList<>();
            for (java.util.Map.Entry<String, double[]> e : cats.entrySet()) {
                vals.add((float) e.getValue()[0]);
                cols.add(categoryColor(e.getKey()));
            }
            DonutView donut = new DonutView(this);
            donut.setData(vals, cols, Util.money(spent), "this month");
            donut.setTextColors(cText, cText2);
            LinearLayout dwrap = column();
            dwrap.setGravity(Gravity.CENTER_HORIZONTAL);
            dwrap.addView(donut, new LinearLayout.LayoutParams(Ui.dp(this, 190), Ui.dp(this, 190)));
            col.addView(dwrap);
            col.addView(space(12));

            for (java.util.Map.Entry<String, double[]> e : cats.entrySet()) {
                LinearLayout leg = row();
                leg.setPadding(0, Ui.dp(this, 5), 0, Ui.dp(this, 5));
                leg.addView(dot(categoryColor(e.getKey()), 10));
                leg.addView(hspace(10));
                leg.addView(tv(e.getKey(), 12.5f, cText, false),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                int pct = spent <= 0 ? 0 : (int) Math.round(e.getValue()[0] / spent * 100);
                leg.addView(tv(pct + "%  ·  " + Util.money(e.getValue()[0]), 12, cText2, false));
                col.addView(leg);
            }
            col.addView(space(14));
            col.addView(sectionLabel("All categories"));
            for (java.util.Map.Entry<String, double[]> e : cats.entrySet()) {
                col.addView(moneyCategoryRow(e.getKey(), e.getValue()[0], e.getValue()[1]));
            }
        }

        sv.addView(col);
        page.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContent(page, true);
    }

    private void showMoneyTransactions(int filter) {
        LinearLayout page = column();
        page.setBackgroundColor(cBg);
        page.addView(header("Transactions", true));

        LinearLayout pills = row();
        pills.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 14), Ui.dp(this, 10));
        TextView all = pill("All", filter == 0, () -> showMoneyTransactions(0));
        TextView outP = pill("Spent", filter == 1, () -> showMoneyTransactions(1));
        TextView inP = pill("Income", filter == 2, () -> showMoneyTransactions(2));
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pp.rightMargin = Ui.dp(this, 8);
        pills.addView(all, pp);
        LinearLayout.LayoutParams pp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pp2.rightMargin = Ui.dp(this, 8);
        pills.addView(outP, pp2);
        pills.addView(inP);
        page.addView(pills);

        ScrollView sv = new ScrollView(this);
        LinearLayout col = column();
        col.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), Ui.dp(this, 30));
        int n = 0;
        for (Models.Transaction t : moneyTxns()) {
            if (filter == 1 && !t.debit) continue;
            if (filter == 2 && t.debit) continue;
            col.addView(moneyTxnRow(t));
            n++;
        }
        if (n == 0) col.addView(tv("No transactions here yet.", 14, cText2, false));
        sv.addView(col);
        page.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContent(page, true);
    }

    private void showMonthReview(int monthsBack) {
        Calendar m = Calendar.getInstance();
        m.add(Calendar.MONTH, -monthsBack);
        LinearLayout page = column();
        page.setBackgroundColor(cBg);
        page.addView(header(monthName(m) + " " + m.get(Calendar.YEAR), true));
        ScrollView sv = new ScrollView(this);
        LinearLayout col = column();
        col.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), Ui.dp(this, 30));

        List<Models.Transaction> txns = moneyTxns();
        double[] s = totalsFor(txns, m);
        LinearLayout card = column();
        card.setBackground(Ui.round(this, 16, cAccent));
        card.setPadding(Ui.dp(this, 16), Ui.dp(this, 16), Ui.dp(this, 16), Ui.dp(this, 16));
        card.addView(tv("SPENT", 10, Ui.withAlpha(cAccentText, 200), true));
        card.addView(tv(Util.money(s[0]), 26, cAccentText, true));
        card.addView(tv(Util.money(s[1]) + " earned", 11, Ui.withAlpha(cAccentText, 210), false));
        col.addView(card);
        col.addView(space(14));

        int n = 0;
        Calendar c = Calendar.getInstance();
        for (Models.Transaction t : txns) {
            c.setTimeInMillis(t.date);
            if (c.get(Calendar.YEAR) != m.get(Calendar.YEAR) || c.get(Calendar.MONTH) != m.get(Calendar.MONTH)) continue;
            col.addView(moneyTxnRow(t));
            n++;
        }
        if (n == 0) col.addView(tv("No transactions in this month.", 14, cText2, false));
        sv.addView(col);
        page.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContent(page, true);
    }

    private void showCategoryDetail(String cat) {
        LinearLayout page = column();
        page.setBackgroundColor(cBg);
        page.addView(header(cat, true));
        ScrollView sv = new ScrollView(this);
        LinearLayout col = column();
        col.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), Ui.dp(this, 30));

        Calendar now = Calendar.getInstance();
        List<Models.Transaction> txns = moneyTxns();
        double total = 0;
        int count = 0;
        Calendar c = Calendar.getInstance();
        List<Models.Transaction> mine = new ArrayList<>();
        for (Models.Transaction t : txns) {
            c.setTimeInMillis(t.date);
            if (c.get(Calendar.YEAR) != now.get(Calendar.YEAR) || c.get(Calendar.MONTH) != now.get(Calendar.MONTH)) continue;
            if (!t.debit) continue;
            String tc = t.category == null || t.category.isEmpty() ? "Unknown" : t.category;
            if (!tc.equals(cat)) continue;
            total += t.amount;
            count++;
            mine.add(t);
        }

        LinearLayout card = column();
        card.setBackground(Ui.round(this, 16, cSurface));
        card.setPadding(Ui.dp(this, 16), Ui.dp(this, 16), Ui.dp(this, 16), Ui.dp(this, 16));
        card.addView(tv(Util.money(total), 26, cText, true));
        card.addView(tv(count + (count == 1 ? " spend" : " spends") + " this month", 11, cText2, false));
        Double b = store.categoryBudgets().get(cat);
        double budget = b == null ? 0 : b;
        card.addView(space(10));
        if (budget > 0) {
            card.addView(progressBar(total / budget),
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 5)));
            card.addView(space(6));
            card.addView(tv(Util.money(total) + " of " + Util.money(budget) + " budget", 11,
                    total > budget ? cDebit : cText2, false));
        }
        TextView setb = tv(budget > 0 ? "Change category budget" : "Set category budget", 12, cAccent, true);
        setb.setPadding(0, Ui.dp(this, 8), 0, 0);
        setb.setOnClickListener(v -> showCategoryBudgetDialog(cat));
        card.addView(setb);
        col.addView(card);
        col.addView(space(14));

        for (Models.Transaction t : mine) col.addView(moneyTxnRow(t));
        if (mine.isEmpty()) col.addView(tv("No spends in this category this month.", 14, cText2, false));

        sv.addView(col);
        page.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContent(page, true);
    }

    // ---------- finance dialogs ----------

    private void showBudgetDialog() {
        LinearLayout box = column();
        box.setPadding(Ui.dp(this, 20), Ui.dp(this, 8), Ui.dp(this, 20), 0);
        EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        e.setHint("e.g. 30000");
        double b = store.monthlyBudget();
        if (b > 0) e.setText(String.valueOf((long) b));
        box.addView(tv("Spend limit for each month. It stays on this phone.", 12, cText2, false));
        box.addView(e);
        new AlertDialog.Builder(this)
                .setTitle("Monthly budget")
                .setView(box)
                .setPositiveButton("Save", (d, w) -> {
                    store.setMonthlyBudget(parseAmount(e.getText().toString()));
                    showMoney();
                })
                .setNeutralButton("Clear", (d, w) -> {
                    store.setMonthlyBudget(0);
                    showMoney();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showCategoryBudgetDialog(String cat) {
        LinearLayout box = column();
        box.setPadding(Ui.dp(this, 20), Ui.dp(this, 8), Ui.dp(this, 20), 0);
        EditText e = new EditText(this);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        e.setHint("e.g. 5000");
        Double b = store.categoryBudgets().get(cat);
        if (b != null) e.setText(String.valueOf((long) (double) b));
        box.addView(tv("Monthly limit for " + cat + ".", 12, cText2, false));
        box.addView(e);
        new AlertDialog.Builder(this)
                .setTitle(cat + " budget")
                .setView(box)
                .setPositiveButton("Save", (d, w) -> {
                    store.setCategoryBudget(cat, parseAmount(e.getText().toString()));
                    showCategoryDetail(cat);
                })
                .setNeutralButton("Clear", (d, w) -> {
                    store.setCategoryBudget(cat, 0);
                    showCategoryDetail(cat);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAddTransaction() {
        LinearLayout box = column();
        box.setPadding(Ui.dp(this, 20), Ui.dp(this, 8), Ui.dp(this, 20), 0);
        final boolean[] debit = {true};
        final String[] category = {"Unknown"};

        LinearLayout typeRow = row();
        TextView spend = tv("Spend", 13, cAccentText, true);
        spend.setGravity(Gravity.CENTER);
        spend.setBackground(Ui.pill(this, cAccent));
        spend.setPadding(Ui.dp(this, 20), Ui.dp(this, 8), Ui.dp(this, 20), Ui.dp(this, 8));
        TextView income = tv("Income", 13, cText2, false);
        income.setGravity(Gravity.CENTER);
        income.setBackground(Ui.pill(this, cChipOff));
        income.setPadding(Ui.dp(this, 20), Ui.dp(this, 8), Ui.dp(this, 20), Ui.dp(this, 8));
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tp.rightMargin = Ui.dp(this, 8);
        typeRow.addView(spend, tp);
        typeRow.addView(income, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        box.addView(space(6));
        box.addView(typeRow);

        final Runnable sync = () -> {
            spend.setBackground(Ui.pill(this, debit[0] ? cAccent : cChipOff));
            spend.setTextColor(debit[0] ? cAccentText : cText2);
            income.setBackground(Ui.pill(this, !debit[0] ? cAccent : cChipOff));
            income.setTextColor(!debit[0] ? cAccentText : cText2);
        };
        spend.setOnClickListener(v -> {
            debit[0] = true;
            sync.run();
        });
        income.setOnClickListener(v -> {
            debit[0] = false;
            sync.run();
        });

        box.addView(space(10));
        EditText amount = new EditText(this);
        amount.setHint("Amount");
        amount.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        box.addView(amount);
        EditText note = new EditText(this);
        note.setHint("Paid to / name or place");
        note.setTextSize(14);
        box.addView(note);

        LinearLayout catRow = row();
        catRow.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 6));
        catRow.addView(tv("Category", 14, cText, false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView catValue = tv(category[0], 14, cAccent, true);
        catRow.addView(catValue);
        box.addView(catRow);
        catRow.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Category")
                .setItems(Classifier.SPEND_CATEGORIES, (d, w) -> {
                    category[0] = Classifier.SPEND_CATEGORIES[w];
                    catValue.setText(category[0]);
                })
                .show());

        AlertDialog d = new AlertDialog.Builder(this)
                .setTitle("Add a transaction")
                .setView(box)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();
        d.show();
        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            double amt = parseAmount(amount.getText().toString());
            if (amt <= 0) {
                toast("Enter an amount");
                return;
            }
            Models.Transaction t = new Models.Transaction();
            t.id = System.currentTimeMillis();
            t.date = System.currentTimeMillis();
            t.amount = amt;
            t.debit = debit[0];
            t.body = note.getText().toString().trim();
            t.merchant = t.body;
            t.category = debit[0] ? category[0] : "Income";
            t.manual = true;
            t.bank = "Manual";
            store.addManualTransaction(t);
            d.dismiss();
            toast("Transaction saved");
            showMoney();
        });
    }

    private void transactionDialog(Models.Transaction t) {
        LinearLayout box = column();
        box.setPadding(Ui.dp(this, 20), Ui.dp(this, 8), Ui.dp(this, 20), 0);
        box.addView(tv((t.debit ? "− " : "+ ") + Util.money(t.amount), 24, t.debit ? cDebit : cCredit, true));
        String label = t.merchant == null || t.merchant.isEmpty()
                ? (t.bank == null || t.bank.isEmpty() ? "Transaction" : t.bank) : t.merchant;
        box.addView(tv(label, 15, cText, true));
        box.addView(space(4));
        box.addView(tv(Util.fullDate(t.date) + "  ·  " + Util.time(t.date), 12, cText2, false));
        box.addView(tv("Category: " + (t.category == null || t.category.isEmpty() ? "Unknown" : t.category), 12, cText2, false));
        if (t.body != null && !t.body.isEmpty()) {
            box.addView(space(6));
            box.addView(tv(Util.ellipsize(t.body, 180), 12, cText2, false));
        }
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle(t.manual ? "Manual transaction" : "Transaction")
                .setView(box)
                .setPositiveButton("Change category", (d, w) -> chooseCategoryDialog(t))
                .setNegativeButton("Close", null);
        if (t.manual) {
            b.setNeutralButton("Delete", (d, w) -> {
                List<Models.Transaction> list = store.manualTransactions();
                List<Models.Transaction> keep = new ArrayList<>();
                for (Models.Transaction x : list) if (x.id != t.id) keep.add(x);
                store.saveManualTransactions(keep);
                toast("Transaction deleted");
                showMoney();
            });
        }
        b.show();
    }

    private void chooseCategoryDialog(Models.Transaction t) {
        new AlertDialog.Builder(this)
                .setTitle("Category")
                .setItems(Classifier.SPEND_CATEGORIES, (d, w) -> {
                    String cat = Classifier.SPEND_CATEGORIES[w];
                    if (t.manual) {
                        List<Models.Transaction> list = store.manualTransactions();
                        for (Models.Transaction x : list) if (x.id == t.id) x.category = cat;
                        store.saveManualTransactions(list);
                    } else if (t.merchant != null && !t.merchant.isEmpty()) {
                        store.setCategoryOverride(t.merchant, cat);
                        toast("Category saved for " + t.merchant);
                    } else {
                        toast("This message has no merchant to remember");
                    }
                    showMoney();
                })
                .show();
    }

    // ---------- archive / blocked / settings ----------

    private void showArchived() {
        List<Models.Conversation> list = repo.archived(store);
        LinearLayout page = column();
        page.setBackgroundColor(cBg);
        page.addView(header("Archive", true));
        page.addView(simpleConversationList(list, "You have not archived any SMS yet."));
        setContent(page, true);
    }

    private void showBlocked() {
        List<Models.Conversation> list = repo.blocked(store);
        LinearLayout page = column();
        page.setBackgroundColor(cBg);
        page.addView(header("Blocked", true));
        page.addView(simpleConversationList(list, "You do not have any SMS from blocked senders."));
        setContent(page, true);
    }

    private View simpleConversationList(List<Models.Conversation> list, String emptyText) {
        if (list.isEmpty()) {
            LinearLayout empty = column();
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(Ui.dp(this, 24), Ui.dp(this, 80), Ui.dp(this, 24), 0);
            TextView t = tv(emptyText, 14, cText2, false);
            t.setGravity(Gravity.CENTER);
            empty.addView(t);
            return empty;
        }
        ScrollView sv = new ScrollView(this);
        LinearLayout col = column();
        col.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), Ui.dp(this, 24));
        for (Models.Conversation c : list) {
            LinearLayout card = row();
            card.setBackground(Ui.ripple(this, cSurface, 16));
            card.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cp.bottomMargin = Ui.dp(this, 8);
            card.setLayoutParams(cp);
            card.addView(circle(Util.initials(c.display), 40, cAvatar, cText));
            card.addView(hspace(12));
            LinearLayout col2 = column();
            col2.addView(tv(c.display, 14, cText, true));
            col2.addView(tv(Util.ellipsize(c.snippet, 70), 12, cText2, false));
            card.addView(col2, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView action = tv(store.isBlocked(c.address) ? "UNBLOCK" : "UNARCHIVE", 11, cAccent, true);
            action.setPadding(Ui.dp(this, 8), Ui.dp(this, 6), Ui.dp(this, 4), Ui.dp(this, 6));
            action.setOnClickListener(v -> {
                if (store.isBlocked(c.address)) store.setBlocked(c.address, false);
                if (store.isArchived(c.threadId)) store.setArchived(c.threadId, false);
                showBlocked();
            });
            card.addView(action);
            card.setOnClickListener(v -> openConversation(c.threadId));
            col.addView(card);
        }
        sv.addView(col);
        return sv;
    }

    private void showSettings() {
        LinearLayout page = column();
        page.setBackgroundColor(cBg);
        page.addView(header("Settings", true));
        ScrollView sv = new ScrollView(this);
        LinearLayout col = column();
        col.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), Ui.dp(this, 30));

        col.addView(settingRow("Follow system theme", "Light and dark colors come from the phone", true, on -> {
        }));
        col.addView(clickRow("Message rules", "Categories, banks and reminders found in your messages", () -> rulesDialog()));
        String ver;
        try {
            ver = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            ver = "1.0";
        }
        final String version = ver;
        col.addView(clickRow("About", "Version " + version + " · cloned from SMS Organizer 1304.0.1", () -> new AlertDialog.Builder(this)
                .setTitle("My SMS Organizer")
                .setMessage("Version " + version + "\n\nA device-only organizer for your SMS: Personal, Transactions and Promotions folders, bill and EMI reminders, OTP detection, and a Finance tab with budget, trends, categories, bills, accounts and transactions.\n\nBuilt by reverse engineering Microsoft SMS Organizer 1304.0.1 with REA (rea.tools) on this phone, with the Finance tab inspired by Axio's Money Manager. Your messages never leave the device.")
                .setPositiveButton("Close", null)
                .show()));
        sv.addView(col);
        page.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContent(page, true);
    }

    private interface Toggle {
        void on(boolean b);
    }

    private View settingRow(String title, String sub, boolean checked, Toggle cb) {
        LinearLayout row = row();
        row.setBackground(Ui.round(this, 14, cSurface));
        row.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cp.bottomMargin = Ui.dp(this, 8);
        row.setLayoutParams(cp);
        LinearLayout col = column();
        col.addView(tv(title, 14, cText, true));
        col.addView(tv(sub, 11, cText2, false));
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Switch sw = new Switch(this);
        sw.setChecked(checked);
        sw.setOnCheckedChangeListener((b, on) -> cb.on(on));
        row.addView(sw);
        return row;
    }

    private View clickRow(String title, String sub, Runnable onClick) {
        LinearLayout row = row();
        row.setBackground(Ui.ripple(this, cSurface, 14));
        row.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cp.bottomMargin = Ui.dp(this, 8);
        row.setLayoutParams(cp);
        LinearLayout col = column();
        col.addView(tv(title, 14, cText, true));
        col.addView(tv(sub, 11, cText2, false));
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(tv("›", 20, cText2, false));
        row.setOnClickListener(v -> onClick.run());
        return row;
    }

    private void rulesDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Message rules")
                .setMessage("Every message is sorted on this phone:\n\n" +
                        "• Transactions: bank, UPI, card, bill, EMI and OTP messages (sender IDs like AD-ICICIT-S count too).\n" +
                        "• Promotions: offers, discounts, coupons, sales and unsubscribe lines.\n" +
                        "• Personal: everything else.\n\n" +
                        "Bills or EMIs with a due date become reminders. Amounts and account endings are read from the message text; balances shown in Finance come from 'Avl bal' style SMS.")
                .setPositiveButton("Got it", null)
                .show();
    }
}
