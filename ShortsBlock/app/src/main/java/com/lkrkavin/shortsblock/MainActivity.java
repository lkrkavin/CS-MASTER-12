package com.lkrkavin.shortsblock;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String PREFS = "shortsblock";
    private static final String KEY_ENABLED = "enabled";
    private Switch toggle;
    private TextView status;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildScreen();
        refreshState();
    }

    private void buildScreen() {
        int pad = dp(24);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(pad, dp(48), pad, pad);
        root.setBackgroundColor(0xFF10131C);

        TextView title = new TextView(this);
        title.setText("ShortsBlock");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        root.addView(title, matchWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText("Block the scroll. Take back your time.");
        subtitle.setTextColor(0xFFB8C0D4);
        subtitle.setTextSize(14);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sp = matchWrap();
        sp.topMargin = dp(10);
        root.addView(subtitle, sp);

        toggle = new Switch(this);
        toggle.setText("Strict blocking");
        toggle.setTextColor(0xFFFFFFFF);
        toggle.setTextSize(18);
        LinearLayout.LayoutParams tp = matchWrap();
        tp.topMargin = dp(48);
        root.addView(toggle, tp);
        toggle.setOnCheckedChangeListener((button, checked) -> {
            if (checked && !ShortsAccessibilityService.isEnabled(this)) {
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(KEY_ENABLED, false).apply();
                toggle.setOnCheckedChangeListener(null);
                toggle.setChecked(false);
                toggle.setOnCheckedChangeListener((b, value) -> onToggle(value));
                Toast.makeText(this, "Enable ShortsBlock in Accessibility settings, then switch it on.", Toast.LENGTH_LONG).show();
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
                refreshState();
            } else {
                onToggle(checked);
            }
        });

        status = new TextView(this);
        status.setTextColor(0xFFB8C0D4);
        status.setTextSize(14);
        status.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams stp = matchWrap();
        stp.topMargin = dp(24);
        root.addView(status, stp);

        TextView note = new TextView(this);
        note.setText("OFF means blocking stops. No root or VPN required.");
        note.setTextColor(0xFF8791A8);
        note.setTextSize(12);
        note.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams np = matchWrap();
        np.topMargin = dp(36);
        root.addView(note, np);
        setContentView(root);
    }

    private void onToggle(boolean enabled) {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(KEY_ENABLED, enabled).apply();
        refreshState();
    }

    private void refreshState() {
        boolean enabled = getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(KEY_ENABLED, false);
        boolean ready = ShortsAccessibilityService.isEnabled(this);
        if (toggle != null) {
            toggle.setOnCheckedChangeListener(null);
            toggle.setChecked(enabled && ready);
            toggle.setOnCheckedChangeListener((button, checked) -> onToggle(checked));
        }
        if (status != null) status.setText(enabled && ready
                ? "ACTIVE — Shorts blocking is ON"
                : "INACTIVE — Shorts blocking is OFF");
    }

    @Override protected void onResume() {
        super.onResume();
        if (toggle != null) refreshState();
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }
    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
