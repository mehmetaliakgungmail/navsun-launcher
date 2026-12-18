package com.navsun.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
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
private ClockView clockView;
private final Handler handler = new Handler();
private final Runnable ticker = new Runnable() {
    @Override
    public void run() {
        updateClock();
        if (clockView != null) clockView.invalidate();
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
    top.setPadding(Cfg.dp(this, 6), 0, Cfg.dp(this, 6), 0);
    TextView homeIcon = text("\u2302", 24, Color.WHITE);
    top.addView(homeIcon, new LinearLayout.LayoutParams(-2, -2));
    titleTv = bold(Cfg.str(this, "title", "ACCORD"), 26, accent);
    titleTv.setGravity(Gravity.CENTER);
    titleTv.setLetterSpacing(0.15f);
    top.addView(titleTv, new LinearLayout.LayoutParams(0, -2, 1f));
    timeTv = text("", 22, Color.WHITE);
    top.addView(timeTv, new LinearLayout.LayoutParams(-2, -2));
    root.addView(top, new LinearLayout.LayoutParams(-1, -2));

    View divider = new View(this);
    divider.setBackgroundColor(accent);
    root.addView(divider, new LinearLayout.LayoutParams(-1, Cfg.dp(this, 2)));

    // ORTA SATIR: navigasyon | saat | arka kamera
    LinearLayout mid = new LinearLayout(this);
    mid.setOrientation(LinearLayout.HORIZONTAL);
    root.addView(mid, lp(-1, 0, 1.6f));

    // NAVİGASYON KUTUSU
    FrameLayout nav = card();
    nav.setOnClickListener(v -> launch("pkg_nav"));
    nav.addView(new NavView(this, accent), fill());

    LinearLayout turnBox = new LinearLayout(this);
    turnBox.setGravity(Gravity.CENTER_VERTICAL);
    turnBox.setBackground(overlayBg());
    int tp = Cfg.dp(this, 8);
    turnBox.setPadding(tp, tp, Cfg.dp(this, 12), tp);
    turnBox.addView(new TurnIcon(this), new LinearLayout.LayoutParams(Cfg.dp(this, 44), Cfg.dp(this, 44)));
    LinearLayout turnText = new LinearLayout(this);
    turnText.setOrientation(LinearLayout.VERTICAL);
    turnText.setPadding(Cfg.dp(this, 8), 0, 0, 0);
    turnText.addView(bold("450 m", 24, Color.WHITE));
    turnText.addView(text("Atatürk Bulvarı", 15, Color.WHITE));
    turnBox.addView(turnText, new LinearLayout.LayoutParams(-2, -2));
    nav.addView(turnBox, frameLp(-2, -2, Gravity.TOP | Gravity.START));

    LinearLayout navBar = new LinearLayout(this);
    navBar.setGravity(Gravity.CENTER_VERTICAL);
    navBar.setBackground(overlayBg());
    int bp = Cfg.dp(this, 10);
    navBar.setPadding(bp, bp, bp, bp);
    TextView navLbl = text("Navigasyon  \u203A", 18, Color.WHITE);
    navBar.addView(navLbl, new LinearLayout.LayoutParams(0, -2, 1f));
    TextView camBtn = bold("\uD83D\uDCF7 Kamera", 16, accent);
    camBtn.setOnClickListener(v -> launch("pkg_cam"));
    navBar.addView(camBtn, new LinearLayout.LayoutParams(-2, -2));
    nav.addView(navBar, frameLp(-1, -2, Gravity.BOTTOM));
    mid.addView(nav, lp(0, -1, 1.2f));

    // SAAT
    clockView = new ClockView(this, accent);
    clockView.setVisibility(Cfg.bool(this, "clock_show", true) ? View.VISIBLE : View.GONE);
    mid.addView(clockView, lp(0, -1, 1f));

    // ARKA KAMERA KUTUSU (kılavuz çizgileri)
    FrameLayout cam = card();
    cam.setOnClickListener(v -> launch("pkg_cam"));
    cam.addView(new GuideView(this), fill());

    TextView camTitle = bold("Arka Kamera", 20, Color.WHITE);
    camTitle.setBackground(overlayBg());
    camTitle.setPadding(bp, Cfg.dp(this, 6), bp, Cfg.dp(this, 6));
    cam.addView(camTitle, frameLp(-2, -2, Gravity.TOP | Gravity.START));

    TextView openChip = bold("\uD83D\uDCF7 Kamerayı aç", 14, accent);
    openChip.setBackground(overlayBg());
    openChip.setPadding(bp, Cfg.dp(this, 6), bp, Cfg.dp(this, 6));
    cam.addView(openChip, frameLp(-2, -2, Gravity.TOP | Gravity.END));

    TextView warn = text("\u26A0 " + Cfg.str(this, "cam_warning", "Güvenliğiniz için etrafı kontrol edin!"),
            14, Color.WHITE);
    warn.setBackground(overlayBg());
    warn.setPadding(bp, bp, bp, bp);
    cam.addView(warn, frameLp(-1, -2, Gravity.BOTTOM));

    cam.setVisibility(Cfg.bool(this, "cam_show", true) ? View.VISIBLE : View.GONE);
    mid.addView(cam, lp(0, -1, 1.2f));

    // TARİH ŞERİDİ
    dateTv = text("", 20, Color.WHITE);
    dateTv.setGravity(Gravity.CENTER);
    root.addView(dateTv, lp(-1, -2, 0));

    // ALT BUTONLAR
    LinearLayout bottom = new LinearLayout(this);
    root.addView(bottom, lp(-1, 0, 1f));
    addButton(bottom, "\u266B", "Müzik", () -> launch("pkg_music"));
    addButton(bottom, "\u25CE", "Radyo", () -> launch("pkg_radio"));
    addButton(bottom, "\u2706", "Telefon", () -> launch("pkg_phone"));
    addButton(bottom, "\u25A6", "Uygulamalar", this::appDrawer);
    addButton(bottom, "\u2699", "Ayarlar", () -> startActivity(new Intent(this, SettingsActivity.class)));

    setContentView(root);
    updateClock();
}

private void addButton(LinearLayout parent, String symbol, String label, Runnable action) {
    LinearLayout b = new LinearLayout(this);
    b.setOrientation(LinearLayout.VERTICAL);
    b.setGravity(Gravity.CENTER);
    b.setBackground(cardBg());
    int p = Cfg.dp(this, 4);
    b.setPadding(p, p, p, p);
    TextView s = text(symbol, 26, accent);
    s.setGravity(Gravity.CENTER);
    TextView l = text(label, 15, Color.WHITE);
    l.setGravity(Gravity.CENTER);
    l.setSingleLine(true);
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
    Locale tr = new Locale("tr", "TR");
    timeTv.setText(String.format(Locale.US, "%02d:%02d",
            c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE)));
    String day = cap(new SimpleDateFormat("EEEE", tr).format(c.getTime()), tr);
    String dayNum = new SimpleDateFormat("d", tr).format(c.getTime());
    String month = cap(new SimpleDateFormat("MMMM", tr).format(c.getTime()), tr);
    dateTv.setText(day + "  |  " + dayNum + "  |  " + month);
}

private String cap(String s, Locale l) {
    if (s == null || s.isEmpty()) return "";
    return s.substring(0, 1).toUpperCase(l) + s.substring(1);
}

// ---- yardımcılar ----
private FrameLayout card() {
    FrameLayout f = new FrameLayout(this);
    f.setBackground(cardBg());
    f.setClipToOutline(true);
    return f;
}

private GradientDrawable cardBg() {
    GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0xFF1C1C1C, 0xFF050505});
    g.setCornerRadius(Cfg.dp(this, 14));
    g.setStroke(Cfg.dp(this, 2), accent);
    return g;
}

private GradientDrawable overlayBg() {
    GradientDrawable g = new GradientDrawable();
    g.setColor(0xCC000000);
    g.setCornerRadius(Cfg.dp(this, 10));
    return g;
}

private TextView text(String s, int sp, int color) {
    TextView t = new TextView(this);
    t.setText(s);
    t.setTextSize(sp);
    t.setTextColor(color);
    return t;
}

private TextView bold(String s, int sp, int color) {
    TextView t = text(s, sp, color);
    t.setTypeface(Typeface.DEFAULT_BOLD);
    return t;
}

private LinearLayout.LayoutParams lp(int w, int h, float wt) {
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h, wt);
    int m = Cfg.dp(this, 5);
    p.setMargins(m, m, m, m);
    return p;
}

private FrameLayout.LayoutParams fill() {
    return new FrameLayout.LayoutParams(-1, -1);
}

private FrameLayout.LayoutParams frameLp(int w, int h, int gravity) {
    FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(w, h, gravity);
    int m = Cfg.dp(this, 6);
    p.setMargins(m, m, m, m);
    return p;
}

// ---- Analog saat (Roman rakamlı, kırmızı halkalı) ----
public static class ClockView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int accent;
    private static final String[] ROMAN = {"XII", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI"};

    public ClockView(Context c, int accent) {
        super(c);
        this.accent = accent;
    }

    @Override
    protected void onDraw(Canvas cv) {
        float w = getWidth(), h = getHeight();
        float cx = w / 2f, cy = h / 2f;
        float r = Math.min(w, h) / 2f - 12;
        if (r <= 10) return;

        p.setStyle(Paint.Style.FILL);
        p.setShader(new RadialGradient(cx, cy, r, 0xFF1E1E1E, 0xFF000000, Shader.TileMode.CLAMP));
        cv.drawCircle(cx, cy, r, p);
        p.setShader(null);

        p.setStyle(Paint.Style.STROKE);
        p.setColor(accent);
        p.setAlpha(80);
        p.setStrokeWidth(Math.max(10, r * 0.06f));
        cv.drawCircle(cx, cy, r, p);
        p.setAlpha(255);
        p.setStrokeWidth(Math.max(3, r * 0.02f));
        cv.drawCircle(cx, cy, r - 2, p);

        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.WHITE);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.create(Typeface.SERIF, Typeface.NORMAL));
        p.setTextSize(r * 0.14f);
        float rr = r * 0.72f;
        for (int i = 0; i < 12; i++) {
            double a = Math.toRadians(i * 30);
            float x = cx + (float) Math.sin(a) * rr;
            float y = cy - (float) Math.cos(a) * rr + p.getTextSize() / 3f;
            cv.drawText(ROMAN[i], x, y, p);
        }

        p.setColor(accent);
        p.setTextSize(r * 0.075f);
        p.setFakeBoldText(true);
        cv.drawText("NAVSUN", cx, cy + r * 0.42f, p);
        p.setFakeBoldText(false);

        Calendar c = Calendar.getInstance();
        int hh = c.get(Calendar.HOUR);
        int mm = c.get(Calendar.MINUTE);
        int ss = c.get(Calendar.SECOND);
        float hDeg = (hh + mm / 60f) * 30f;
        float mDeg = (mm + ss / 60f) * 6f;
        float sDeg = ss * 6f;
        hand(cv, cx, cy, hDeg, r * 0.45f, Math.max(4, r * 0.05f), Color.WHITE);
        hand(cv, cx, cy, mDeg, r * 0.66f, Math.max(3, r * 0.035f), Color.WHITE);
        hand(cv, cx, cy, sDeg, r * 0.75f, Math.max(2, r * 0.012f), accent);

        p.setStyle(Paint.Style.FILL);
        p.setColor(accent);
        cv.drawCircle(cx, cy, Math.max(5, r * 0.04f), p);
    }

    private void hand(Canvas cv, float cx, float cy, float deg, float len, float w, int col) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(w);
        p.setColor(col);
        double a = Math.toRadians(deg);
        cv.drawLine(cx, cy, cx + (float) Math.sin(a) * len, cy - (float) Math.cos(a) * len, p);
    }
}

// ---- Navigasyon önizlemesi: yol ve ızgara ----
public static class NavView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int accent;

    public NavView(Context c, int accent) {
        super(c);
        this.accent = accent;
    }

    @Override
    protected void onDraw(Canvas cv) {
        float w = getWidth(), h = getHeight();

        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF0B0B0B);
        cv.drawRect(0, 0, w, h, p);

        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2);
        p.setColor(0xFF262626);
        for (int i = 0; i <= 6; i++) {
            float x = w * i / 6f;
            cv.drawLine(x, 0, x, h, p);
        }
        for (int i = 0; i <= 5; i++) {
            float y = h * i / 5f;
            cv.drawLine(0, y, w, y, p);
        }

        Path path = new Path();
        path.moveTo(w * 0.42f, h * 1.05f);
        path.cubicTo(w * 0.40f, h * 0.75f, w * 0.70f, h * 0.70f, w * 0.62f, h * 0.50f);
        path.cubicTo(w * 0.56f, h * 0.32f, w * 0.30f, h * 0.30f, w * 0.36f, h * 0.05f);

        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(accent);
        p.setStrokeWidth(h * 0.09f);
        cv.drawPath(path, p);
        p.setColor(0xFFFF7A7A);
        p.setStrokeWidth(h * 0.02f);
        cv.drawPath(path, p);

        float ax = w * 0.42f, ay = h * 0.80f, s = h * 0.11f;
        Path arrow = new Path();
        arrow.moveTo(ax, ay - s);
        arrow.lineTo(ax + s * 0.7f, ay + s * 0.6f);
        arrow.lineTo(ax, ay + s * 0.25f);
        arrow.lineTo(ax - s * 0.7f, ay + s * 0.6f);
        arrow.close();
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.WHITE);
        cv.drawPath(arrow, p);
    }
}

// ---- Dönüş oku ikonu ----
public static class TurnIcon extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    public TurnIcon(Context c) {
        super(c);
    }

    @Override
    protected void onDraw(Canvas cv) {
        float w = getWidth(), h = getHeight();
        Path path = new Path();
        path.moveTo(w * 0.25f, h * 0.95f);
        path.lineTo(w * 0.25f, h * 0.45f);
        path.lineTo(w * 0.70f, h * 0.45f);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setStrokeWidth(h * 0.13f);
        p.setColor(Color.WHITE);
        cv.drawPath(path, p);

        Path head = new Path();
        head.moveTo(w * 0.55f, h * 0.15f);
        head.lineTo(w * 0.95f, h * 0.45f);
        head.lineTo(w * 0.55f, h * 0.75f);
        head.close();
        p.setStyle(Paint.Style.FILL);
        cv.drawPath(head, p);
    }
}

// ---- Arka kamera kılavuz çizgileri ----
public static class GuideView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    public GuideView(Context c) {
        super(c);
    }

    @Override
    protected void onDraw(Canvas cv) {
        float w = getWidth(), h = getHeight();

        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(0, 0, 0, h, 0xFF2A2F36, 0xFF0E1013, Shader.TileMode.CLAMP));
        cv.drawRect(0, 0, w, h, p);
        p.setShader(null);

        Path road = new Path();
        road.moveTo(w * 0.15f, h);
        road.lineTo(w * 0.85f, h);
        road.lineTo(w * 0.62f, h * 0.38f);
        road.lineTo(w * 0.38f, h * 0.38f);
        road.close();
        p.setColor(0xFF3A3F47);
        cv.drawPath(road, p);

        guide(cv, w * 0.08f, h * 0.97f, w * 0.30f, h * 0.45f, w);
        guide(cv, w * 0.92f, h * 0.97f, w * 0.70f, h * 0.45f, w);
    }

    private void guide(Canvas cv, float x0, float y0, float x1, float y1, float w) {
        int[] colors = {0xFFE10600, 0xFFFFD000, 0xFF22C55E};
        float[] ts = {0f, 0.35f, 0.65f, 1f};
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(Math.max(4, w * 0.012f));
        for (int i = 0; i < 3; i++) {
            p.setColor(colors[i]);
            float ta = ts[i], tb = ts[i + 1];
            cv.drawLine(x0 + (x1 - x0) * ta, y0 + (y1 - y0) * ta,
                    x0 + (x1 - x0) * tb, y0 + (y1 - y0) * tb, p);
        }
    }
}
}
