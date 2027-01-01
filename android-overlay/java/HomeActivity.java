package com.lukagejak.horizon;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Native Android home screen for TURBO Launcher. No WebView or HTML assets. */
public final class HomeActivity extends Activity {
    private static final int NAVY = Color.rgb(13, 16, 32);
    private static final int PANEL = Color.rgb(25, 31, 57);
    private static final int ORANGE = Color.rgb(255, 122, 26);
    private TextView accountLabel;
    private String accountMode = "Not selected";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(NAVY);
        getWindow().setNavigationBarColor(NAVY);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(26), dp(22), dp(24));
        page.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{NAVY, Color.rgb(19, 27, 54), Color.rgb(11, 14, 28)}));
        scroll.addView(page);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        ImageView logo = new ImageView(this);
        logo.setImageResource(com.lukagejak.horizon.R.drawable.turbo_launcher);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        header.addView(logo, new LinearLayout.LayoutParams(dp(74), dp(74)));
        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setPadding(dp(14), 0, 0, 0);
        TextView title = text("TURBO", 32, Color.WHITE, true);
        title.setLetterSpacing(0.06f);
        brand.addView(title);
        TextView subtitle = text("JAVA EDITION LAUNCHER", 11, ORANGE, true);
        subtitle.setLetterSpacing(0.22f);
        brand.addView(subtitle);
        header.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        page.addView(header);

        TextView intro = text("Your Minecraft. Your way.", 21, Color.WHITE, true);
        LinearLayout.LayoutParams introLp = new LinearLayout.LayoutParams(-1, -2);
        introLp.topMargin = dp(32);
        page.addView(intro, introLp);
        TextView description = text("A native Android launcher powered by Horizon.", 13, Color.rgb(177, 188, 211), false);
        LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(-1, -2);
        descLp.topMargin = dp(7);
        page.addView(description, descLp);

        LinearLayout profile = card();
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
        cardLp.topMargin = dp(26);
        page.addView(profile, cardLp);
        profile.addView(text("PLAYER PROFILE", 12, ORANGE, true));
        accountLabel = text("Account: " + accountMode, 16, Color.WHITE, true);
        LinearLayout.LayoutParams al = new LinearLayout.LayoutParams(-1, -2);
        al.topMargin = dp(12);
        profile.addView(accountLabel, al);
        Button account = button("CHOOSE ACCOUNT", false);
        LinearLayout.LayoutParams ab = new LinearLayout.LayoutParams(-1, dp(48));
        ab.topMargin = dp(12);
        profile.addView(account, ab);
        account.setOnClickListener(v -> showAccounts());

        LinearLayout skins = card();
        LinearLayout.LayoutParams skinLp = new LinearLayout.LayoutParams(-1, -2);
        skinLp.topMargin = dp(14);
        page.addView(skins, skinLp);
        skins.addView(text("SKIN & CLOTHING", 12, ORANGE, true));
        TextView skinInfo = text("Import and edit a Minecraft PNG skin", 14, Color.WHITE, false);
        LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-1, -2);
        sl.topMargin = dp(10);
        skins.addView(skinInfo, sl);
        Button clothing = button("OPEN CLOTHING STORE", false);
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-1, dp(48));
        cl.topMargin = dp(12);
        skins.addView(clothing, cl);
        clothing.setOnClickListener(v -> startActivity(new Intent(this, ClothingStoreActivity.class)));

        Button play = button("▶   PLAY MINECRAFT", true);
        LinearLayout.LayoutParams playLp = new LinearLayout.LayoutParams(-1, dp(62));
        playLp.topMargin = dp(26);
        page.addView(play, playLp);
        play.setOnClickListener(v -> {
            if ("Not selected".equals(accountMode)) {
                new AlertDialog.Builder(this).setTitle("Choose a player profile")
                    .setMessage("Choose Guest to continue. Ely.by sign-in is not integrated yet.")
                    .setPositiveButton("Choose account", (d, w) -> showAccounts())
                    .setNegativeButton("Cancel", null).show();
                return;
            }
            startActivity(new Intent(this, HorizonActivity.class));
        });

        Button settings = button("SETTINGS", false);
        LinearLayout.LayoutParams setLp = new LinearLayout.LayoutParams(-1, dp(48));
        setLp.topMargin = dp(12);
        page.addView(settings, setLp);
        settings.setOnClickListener(v -> showSettings());

        TextView footer = text("TURBO LAUNCHER  •  ANDROID NATIVE UI", 10, Color.rgb(117, 132, 161), true);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footLp = new LinearLayout.LayoutParams(-1, -2);
        footLp.topMargin = dp(28);
        page.addView(footer, footLp);
        setContentView(scroll);
    }

    private void showAccounts() {
        String[] choices = {"Guest (offline)", "Ely.by"};
        new AlertDialog.Builder(this).setTitle("Player account").setItems(choices, (dialog, which) -> {
            if (which == 0) {
                accountMode = "Guest (offline)";
                accountLabel.setText("Account: " + accountMode);
                Toast.makeText(this, "Guest selected. Horizon's offline profile will be used.", Toast.LENGTH_LONG).show();
            } else {
                new AlertDialog.Builder(this).setTitle("Ely.by")
                    .setMessage("Ely.by authentication is not integrated yet. This build will not request or store your password.")
                    .setPositiveButton("OK", null).show();
            }
        }).show();
    }

    private void showSettings() {
        String[] items = {"Memory settings", "Game version", "About TURBO"};
        new AlertDialog.Builder(this).setTitle("Settings").setItems(items, (d, which) -> {
            String message = which == 0 ? "Memory allocation is currently managed by the Horizon runtime."
                : which == 1 ? "Version installation and selection are not exposed by this Horizon build yet."
                : "TURBO Launcher is an Android-native front end for the Horizon Minecraft Java runtime.";
            new AlertDialog.Builder(this).setMessage(message).setPositiveButton("Close", null).show();
        }).show();
    }

    private LinearLayout card() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(18), dp(18), dp(18));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(PANEL);
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1), Color.rgb(57, 69, 101));
        box.setBackground(bg);
        return box;
    }

    private Button button(String label, boolean primary) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(primary ? 16 : 13);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setAllCaps(false);
        b.setTextColor(primary ? NAVY : Color.WHITE);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
            primary ? new int[]{Color.rgb(255, 166, 65), ORANGE} : new int[]{Color.rgb(42, 52, 82), Color.rgb(32, 40, 66)});
        bg.setCornerRadius(dp(primary ? 17 : 13));
        if (!primary) bg.setStroke(dp(1), Color.rgb(76, 91, 126));
        b.setBackground(bg);
        b.setElevation(dp(primary ? 7 : 1));
        return b;
    }

    private TextView text(String value, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL);
        return t;
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
}
