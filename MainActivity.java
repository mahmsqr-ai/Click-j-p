package com.mahmoud.autoaccept;

import android.app.Activity;
import android.content.*;
import android.os.Bundle;
import android.provider.Settings;
import android.text.*;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    private SharedPreferences p;
    private LinearLayout box;
    private TextView log;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        p = getSharedPreferences("s", MODE_PRIVATE);
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        box.setPadding(40, 60, 40, 60);

        toggle("تشغيل", "on", false);
        toggle("وضع التجربة (تنبيه بدون ضغط)", "test", true);
        field("المبلغ من (دينار)", "pFrom", "1", true);
        field("المبلغ إلى (دينار)", "pTo", "10", true);
        field("الوقت من (دقيقة)", "tFrom", "1", true);
        field("الوقت إلى (دقيقة)", "tTo", "5", true);
        field("نص زر القبول", "btn", "قبول", false);
        field("جزء من اسم حزمة التطبيق", "pkg", "jeny", false);

        button("تفعيل خدمة قراءة الشاشة", () ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        button("تحديث السجل", this::refresh);
        button("نسخ نص آخر شاشة", () -> {
            ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE))
                    .setPrimaryClip(ClipData.newPlainText("screen", p.getString("screen", "")));
            Toast.makeText(this, "تم النسخ", Toast.LENGTH_SHORT).show();
        });
        log = new TextView(this);
        box.addView(log);

        ScrollView s = new ScrollView(this);
        s.setFitsSystemWindows(true);
        s.addView(box);
        setContentView(s);
    }

    @Override protected void onResume() { super.onResume(); refresh(); }

    private void refresh() { log.setText(p.getString("log", "لا يوجد طلبات بعد")); }

    private void toggle(String title, String key, boolean def) {
        Switch s = new Switch(this);
        s.setText(title);
        s.setChecked(p.getBoolean(key, def));
        s.setOnCheckedChangeListener((v, on) -> p.edit().putBoolean(key, on).apply());
        box.addView(s);
    }

    private void field(String title, String key, String def, boolean number) {
        TextView t = new TextView(this);
        t.setText(title);
        box.addView(t);
        EditText e = new EditText(this);
        if (number) e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        e.setText(p.getString(key, def));
        p.edit().putString(key, e.getText().toString()).apply();
        e.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence c, int a, int x, int y) {}
            public void onTextChanged(CharSequence c, int a, int x, int y) {}
            public void afterTextChanged(Editable v) { p.edit().putString(key, v.toString()).apply(); }
        });
        box.addView(e);
    }

    private void button(String title, Runnable r) {
        Button b = new Button(this);
        b.setText(title);
        b.setOnClickListener(v -> r.run());
        box.addView(b);
    }
}
