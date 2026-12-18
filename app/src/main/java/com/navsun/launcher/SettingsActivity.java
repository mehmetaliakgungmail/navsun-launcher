package com.navsun.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SettingsActivity extends Activity {

    private static final String[] KEYS = {"red", "blue", "green", "orange", "white"};
    private static final String[] NAMES = {"Kırmızı", "Mavi", "Yeşil", "Turuncu", "Beyaz"};

    private final Map<String, EditText> fields = new LinkedHashMap<>();
    private final Map<String, String> picks = new LinkedHashMap<>();
    private Spinner accentSpin;
    private CheckBox clockCb, camCb;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView sv = new ScrollView(this);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        int p = Cfg.dp(this, 16);
        l.setPadding(p, p, p, p);
        sv.addView(l);
        setContentView(sv);

        l.addView(head("GÖRÜNÜM"));
        addField(l, "Başlık", "title", "ACCORD");

        l.addView(label("Vurgu rengi"));
        accentSpin = new Spinner(this);
        accentSpin.setAdapter(new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_dropdown_item, NAMES));
        accentSpin.setSelection(Arrays.asList(KEYS).indexOf(Cfg.str(this, "accent", "red")));
        l.addView(accentSpin);

        clockCb = new CheckBox(this);
        clockCb.setText("Analog saati göster");
        clockCb.setChecked(Cfg.bool(this, "clock_show", true));
        l.addView(clockCb);

        camCb = new CheckBox(this);
        camCb.setText("Arka kamera kutusunu göster");
        camCb.setChecked(Cfg.bool(this, "cam_show", true));
        l.addView(camCb);

        addField(l, "Kamera uyarı metni", "cam_warning", "Güvenliğiniz için etrafı kontrol edin!");

        l.addView(head("UYGULAMALAR"));
        l.addView(label("Uygulamalar otomatik bulunur. Yanlış olursa butona basıp listeden seçin. 'Otomatik bul' seçeneği ayarı sıfırlar."));
        addPicker(l, "Navigasyon", "pkg_nav");
        addPicker(l, "Müzik", "pkg_music");
        addPicker(l, "Radyo", "pkg_radio");
        addPicker(l, "Telefon", "pkg_phone");
        addPicker(l, "Arka kamera", "pkg_cam");

        Button save = new Button(this);
        save.setText("KAYDET");
        save.setAllCaps(false);
        save.setOnClickListener(v -> save());
        l.addView(save);
    }

    private void addPicker(LinearLayout l, String hint, String key) {
        l.addView(label(hint));
        picks.put(key, Cfg.str(this, key, ""));
        Button btn = new Button(this);
        btn.setAllCaps(false);
        btn.setText(pickText(key));
        btn.setOnClickListener(v -> showPicker(key, btn));
        l.addView(btn);
    }

    private String pickText(String key) {
        String p = picks.get(key);
        if (p != null && !p.isEmpty()) return AppFinder.labelOf(this, p);
        String auto = AppFinder.resolve(this, key, "");
        return auto.isEmpty() ? "Otomatik: bulunamadı (seçin)" : "Otomatik: " + AppFinder.labelOf(this, auto);
    }

    private void showPicker(String key, Button btn) {
        List<AppFinder.App> apps = AppFinder.allApps(this);
        Collections.sort(apps, (x, y) -> x.label.compareToIgnoreCase(y.label));
        String[] names = new String[apps.size() + 1];
        names[0] = "Otomatik bul";
        for (int i = 0; i < apps.size(); i++) names[i + 1] = apps.get(i).label;
        new AlertDialog.Builder(this)
                .setTitle("Uygulama seç")
                .setItems(names, (d, which) -> {
                    picks.put(key, which == 0 ? "" : apps.get(which - 1).pkg);
                    btn.setText(pickText(key));
                })
                .show();
    }

    private void save() {
        SharedPreferences.Editor e = Cfg.p(this).edit();
        for (Map.Entry<String, EditText> en : fields.entrySet()) {
            e.putString(en.getKey(), en.getValue().getText().toString().trim());
        }
        for (Map.Entry<String, String> en : picks.entrySet()) {
            e.putString(en.getKey(), en.getValue());
        }
        e.putString("accent", KEYS[accentSpin.getSelectedItemPosition()]);
        e.putBoolean("clock_show", clockCb.isChecked());
        e.putBoolean("cam_show", camCb.isChecked());
        e.apply();
        Toast.makeText(this, "Kaydedildi", Toast.LENGTH_SHORT).show();
        finish();
    }

    private TextView head(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(18);
        t.setTextColor(Cfg.color(this));
        t.setPadding(0, Cfg.dp(this, 16), 0, Cfg.dp(this, 4));
        return t;
    }

    private TextView label(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setPadding(0, Cfg.dp(this, 10), 0, 0);
        return t;
    }

    private void addField(LinearLayout l, String hint, String key, String def) {
        l.addView(label(hint));
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setText(Cfg.str(this, key, def));
        l.addView(e);
        fields.put(key, e);
    }
}
