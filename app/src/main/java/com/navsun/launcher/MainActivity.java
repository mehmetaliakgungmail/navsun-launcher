package com.navsun.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private int accent;
    private TextView timeTv, dateTv, titleTv;
    private final Handler handler = new Handler();
    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            updateClock();
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        buildUi();
        handler.post(ticker);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(ticker);
    }

    private void buildUi() {
        accent = Cfg.color(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        int pad = Cfg.dp(this, 8);
        root.setPadding(pad, pad, pad, pad);

        // ÜST ÇUBUK
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        titleTv = text(Cfg.str(this, "title", "ACCORD"), 22, accent);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleTv.setGravity(Gravity.CENTER);
        top.addView(titleTv, lp(0, -2, 1f));
        timeTv = text("", 20, Color.WHITE);
        top.addView(timeTv, lp(-2, -2, 0));
        root.addView(top, lp(-1, -2, 0));

        // ORTA SATIR: navigasyon | saat | arka kamera
        LinearLayout mid = new LinearLayout(this);
        mid.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(mid, lp(-1, 0, 1.6f));

        LinearLayout nav = card();
        nav.setOnClickListener(v -> launch("pkg_nav"));
        TextView navTitle = text("Navigasyon", 22, Color.WHITE);
        navTitle.setTypeface(Typeface.DEFAULT_BOLD);
        nav.addView(navTitle);
        nav.addView(new View(this), new LinearLayout.LayoutParams(-1, 0, 1f));
        LinearLayout navBar = new LinearLayout(this);
        navBar.setGravity(Gravity.CENTER_VERTICAL);
        navBar.addView(text("Haritayı aç  ›", 17, Color.WHITE), new LinearLayout.LayoutParams(0, -2, 1f));
        TextView camBtn = text("📷 Kamera", 17, accent);
        int bp = Cfg.dp(this, 8);
        camBtn.setPadding(bp, bp, bp, bp);
        camBtn.setBackground(box(accent, 0x00000000));
        camBtn.setOnClickListener(v -> launch("pkg_cam"));
        navBar.addView(camBtn);
        nav.addView(navBar, new LinearLayout.LayoutParams(-1, -2));
        mid.addView(nav, lp(0, -1, 1.2f));

        ClockView clock = new ClockView(this, accent);
        clock.setVisibility(Cfg.bool(this, "clock_show", true) ? View.VISIBLE : View.GONE);
        mid.addView(clock, lp(0, -1, 1f));

        LinearLayout cam = card();
        cam.setOnClickListener(v -> launch("pkg_cam"));
        TextView camTitle = text("Arka Kamera", 22, Color.WHITE);
        camTitle.setTypeface(Typeface.DEFAULT_BOLD);
        cam.addView(camTitle);
        cam.addView(new View(this), new LinearLayout.LayoutParams(-1, 0, 1f));
        cam.addView(text("⚠ " + Cfg.str(this, "cam_warning", "Güvenliğiniz için etrafı kontrol edin!"),
                15, Color.WHITE), new LinearLayout.LayoutParams(-1, -2));
        cam.setVisibility(Cfg.bool(this, "cam_show", true) ? View.VISIBLE : View.GONE);
        mid.addView(cam, lp(0, -1, 1.2f));

        // TARİH ŞERİDİ
        LinearLayout dateBar = new LinearLayout(this);
        dateBar.setGravity(Gravity.CENTER);
        dateTv = text("", 18, Color.WHITE);
        dateBar.addView(dateTv);
        root.addView(dateBar, lp(-1, -2, 0));

        // ALT BUTONLAR
        LinearLayout bottom = new LinearLayout(this);
        root.addView(bottom, lp(-1, 0, 1f));
        addButton(bottom, "♫", "Müzik", () -> launch("pkg_music"));
        addButton(bottom, "📻", "Radyo", () -> launch("pkg_radio"));
        addButton(bottom, "✆", "Telefon", () -> launch("pkg_phone"));
        addButton(bottom, "▦", "Uygulamalar", this::appDrawer);
        addButton(bottom, "⚙", "Ayarlar", () -> startActivity(new Intent(this, SettingsActivity.class)));

        setContentView(root);
        updateClock();
    }

    private void addButton(LinearLayout parent, String symbol, String label, Runnable action) {
        LinearLayout b = card();
        b.setGravity(Gravity.CENTER);
        TextView s = text(symbol, 30, accent);
        s.setGravity(Gravity.CENTER);
        TextView l = text(label, 16, Color.WHITE);
        l.setGravity(Gravity.CENTER);
        b.addView(s);
        b.addView(l);
        b.setOnClickListener(v -> action.run());
        parent.addView(b, lp(0, -1, 1f));
    }

    private void appDrawer() {
        PackageManager pm = getPackageManager();
        Intent main = new Intent(Intent.ACTION_MAIN);
        main.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = new ArrayList<>(pm.queryIntentActivities(main, 0));
        Collections.sort(apps, (a, b) ->
                a.loadLabel(pm).toString().compareToIgnoreCase(b.loadLabel(pm).toString()));
        String[] names = new String[apps.size()];
        for (int i = 0; i < apps.size(); i++) names[i] = apps.get(i).loadLabel(pm).toString();
        new AlertDialog.Builder(this)
                .setTitle("Uygulamalar")
                .setItems(names, (d, which) -> {
                    Intent i = pm.getLaunchIntentForPackage(apps.get(which).activityInfo.packageName);
                    if (i != null) startActivity(i);
                })
                .show();
    }

    private void launch(String key) {
        String pkg = AppFinder.resolve(this, key, Cfg.str(this, key, ""));
        if (pkg.isEmpty()) {
            if (key.equals("pkg_phone")) {
                startActivity(new Intent(Intent.ACTION_DIAL));
                return;
            }
            toast("Uygulama bulunamadı. Ayarlar'dan seçin");
            return;
        }
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i == null) toast("Açılamadı: " + pkg);
        else startActivity(i);
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    private void updateClock() {
        Calendar c = Calendar.getInstance();
        timeTv.setText(String.format(Locale.US, "%02d:%02d",
                c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE)));
        dateTv.setText(new SimpleDateFormat("EEEE  |  d  |  MMMM", new Locale("tr", "TR"))
                .format(c.getTime()));
    }

    // ---- yardımcılar ----
    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(box(accent, 0xFF111111));
        int p = Cfg.dp(this, 10);
        c.setPadding(p, p, p, p);
        return c;
    }

    private GradientDrawable box(int stroke, int fill) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(Cfg.dp(this, 12));
        g.setStroke(Cfg.dp(this, 2), stroke);
        return g;
    }

    private TextView text(String s, int sp, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        return t;
    }

    private LinearLayout.LayoutParams lp(int w, int h, float wt) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h, wt);
        int m = Cfg.dp(this, 5);
        p.setMargins(m, m, m, m);
        return p;
    }

    // ---- Analog saat ----
    public static class ClockView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int accent;

        public ClockView(Context c, int accent) {
            super(c);
            this.accent = accent;
        }

        @Override
        protected void onDraw(Canvas cv) {
            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            float r = Math.min(cx, cy) - 8;
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFF0B0B0B);
            cv.drawCircle(cx, cy, r, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(8);
            p.setColor(accent);
            cv.drawCircle(cx, cy, r, p);

            Calendar c = Calendar.getInstance();
            hand(cv, cx, cy, (c.get(Calendar.HOUR) + c.get(Calendar.MINUTE) / 60f) * 30f, r * 0.5f, 10, Color.WHITE);
            hand(cv, cx, cy, (c.get(Calendar.MINUTE) + c.get(Calendar.SECOND) / 60f) * 6f, r * 0.8f, 6, Color.WHITE);
            hand(cv, cx, cy, c.get(Calendar.SECOND) * 6f, r * 0.9f, 2, accent);
            postInvalidateDelayed(1000);
        }

        private void hand(Canvas cv, float cx, float cy, float deg, float len, float w, int col) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(w);
            p.setColor(col);
            double a = Math.toRadians(deg - 90);
            cv.drawLine(cx, cy, cx + (float) Math.cos(a) * len, cy + (float) Math.sin(a) * len, p);
        }
    }
}
