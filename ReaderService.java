package com.mahmoud.autoaccept;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.SharedPreferences;
import android.graphics.Path;
import android.graphics.Rect;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;

public class ReaderService extends AccessibilityService {
    private String lastKey = "";
    private long lastTime = 0;

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {
        SharedPreferences p = getSharedPreferences("s", MODE_PRIVATE);
        if (!p.getBoolean("on", false)) return;
        String target = p.getString("pkg", "jeny").trim().toLowerCase();
        if (target.isEmpty()) return;

        for (AccessibilityWindowInfo w : getWindows()) {
            AccessibilityNodeInfo root = w.getRoot();
            if (root == null || root.getPackageName() == null) continue;
            if (!root.getPackageName().toString().toLowerCase().contains(target)) continue;
            check(root, p);
        }
    }

    private void check(AccessibilityNodeInfo root, SharedPreferences p) {
        StringBuilder sb = new StringBuilder();
        collect(root, sb);
        String text = sb.toString();
        if (text.isEmpty()) return;
        p.edit().putString("screen", text).apply();

        AccessibilityNodeInfo button = find(root, p.getString("btn", "قبول").trim());
        if (button == null) return;

        Double price = Offer.price(text), min = Offer.minutes(text);
        if (price == null || min == null) return;
        if (price < num(p, "pFrom", 0) || price > num(p, "pTo", 1000)) return;
        if (min < num(p, "tFrom", 0) || min > num(p, "tTo", 1000)) return;

        String key = price + "|" + min;
        long now = System.currentTimeMillis();
        if (key.equals(lastKey) && now - lastTime < 10000) return;
        lastKey = key;
        lastTime = now;

        boolean test = p.getBoolean("test", true);
        if (!test) click(button);
        beep();
        String line = new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(new java.util.Date())
                + "  " + price + " د.أ  " + min + " دقيقة  " + (test ? "(تجربة)" : "(تم الضغط)");
        String log = line + "\n" + p.getString("log", "");
        if (log.length() > 3000) log = log.substring(0, 3000);
        p.edit().putString("log", log).apply();
    }

    private static float num(SharedPreferences p, String k, float d) {
        try { return Float.parseFloat(Offer.normalize(p.getString(k, ""))); }
        catch (NumberFormatException ex) { return d; }
    }

    private static String label(AccessibilityNodeInfo n) {
        if (n.getText() != null) return n.getText().toString();
        if (n.getContentDescription() != null) return n.getContentDescription().toString();
        return "";
    }

    private void collect(AccessibilityNodeInfo n, StringBuilder sb) {
        if (n == null || !n.isVisibleToUser()) return;
        String t = label(n);
        if (!t.isEmpty()) sb.append(t).append('\n');
        for (int i = 0; i < n.getChildCount(); i++) collect(n.getChild(i), sb);
    }

    private AccessibilityNodeInfo find(AccessibilityNodeInfo n, String word) {
        if (n == null || word.isEmpty() || !n.isVisibleToUser()) return null;
        if (label(n).contains(word)) return n;
        for (int i = 0; i < n.getChildCount(); i++) {
            AccessibilityNodeInfo r = find(n.getChild(i), word);
            if (r != null) return r;
        }
        return null;
    }

    private void click(AccessibilityNodeInfo n) {
        for (AccessibilityNodeInfo c = n; c != null; c = c.getParent())
            if (c.isClickable() && c.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return;
        Rect r = new Rect();
        n.getBoundsInScreen(r);
        Path path = new Path();
        path.moveTo(r.centerX(), r.centerY());
        dispatchGesture(new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path, 0, 60)).build(), null, null);
    }

    private void beep() {
        ToneGenerator t = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100);
        t.startTone(ToneGenerator.TONE_PROP_BEEP2, 300);
        new android.os.Handler(getMainLooper()).postDelayed(t::release, 500);
    }

    @Override public void onInterrupt() {}
}
