package com.lkrkavin.shortsblock;

import android.accessibilityservice.AccessibilityService;
import android.content.ComponentName;
import android.content.Context;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

public class ShortsAccessibilityService extends AccessibilityService {
    private static final String YOUTUBE_PACKAGE = "com.google.android.youtube";
    private static final String PREFS = "shortsblock";
    private static final String KEY_ENABLED = "enabled";
    private long lastBlockAction = 0L;

    public static boolean isEnabled(Context context) {
        String enabled = Settings.Secure.getString(context.getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (TextUtils.isEmpty(enabled)) return false;
        String expected = new ComponentName(context, ShortsAccessibilityService.class).flattenToString();
        TextUtils.SimpleStringSplitter splitter = new TextUtils.SimpleStringSplitter(':');
        splitter.setString(enabled);
        while (splitter.hasNext()) if (expected.equalsIgnoreCase(splitter.next())) return true;
        return false;
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || !getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(KEY_ENABLED, false)) return;
        if (event.getPackageName() == null || !YOUTUBE_PACKAGE.contentEquals(event.getPackageName())) return;
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;
        boolean detected;
        try { detected = containsShortsSurface(root, 0); }
        finally { root.recycle(); }
        long now = android.os.SystemClock.uptimeMillis();
        if (detected && now - lastBlockAction > 900) {
            lastBlockAction = now;
            performGlobalAction(GLOBAL_ACTION_BACK);
        }
    }

    private boolean containsShortsSurface(AccessibilityNodeInfo node, int depth) {
        if (node == null || depth > 18) return false;
        CharSequence text = node.getText();
        CharSequence description = node.getContentDescription();
        if (isShortsUrl(text) || isShortsUrl(description)) return true;

        boolean shortsLabel = isShortsLabel(text) || isShortsLabel(description);
        String viewId = node.getViewIdResourceName();
        boolean shortsView = viewId != null &&
                (viewId.toLowerCase(java.util.Locale.ROOT).contains("shorts")
                || viewId.toLowerCase(java.util.Locale.ROOT).contains("reel_watch"));
        if (shortsLabel && (node.isSelected() || shortsView)) return true;

        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child == null) continue;
            try { if (containsShortsSurface(child, depth + 1)) return true; }
            finally { child.recycle(); }
        }
        return false;
    }

    private boolean isShortsLabel(CharSequence value) {
        if (value == null) return false;
        String text = value.toString().trim().toLowerCase(java.util.Locale.ROOT);
        return text.equals("shorts") || text.equals("shorts tab");
    }

    private boolean isShortsUrl(CharSequence value) {
        if (value == null) return false;
        String text = value.toString().toLowerCase(java.util.Locale.ROOT);
        return text.contains("youtube.com/shorts/") || text.contains("youtube.com/shorts?");
    }

    @Override public void onInterrupt() {
        // No background polling or persistent work.
    }
}
