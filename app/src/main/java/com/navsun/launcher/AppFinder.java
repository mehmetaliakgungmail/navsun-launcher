package com.navsun.launcher;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AppFinder {

    public static class App {
        public final String pkg;
        public final String label;
        App(String pkg, String label) {
            this.pkg = pkg;
            this.label = label;
        }
    }

    // Telefondaki tüm açılabilir uygulamalar
    public static List<App> allApps(Context c) {
        PackageManager pm = c.getPackageManager();
        Intent main = new Intent(Intent.ACTION_MAIN);
        main.addCategory(Intent.CATEGORY_LAUNCHER);
        List<App> out = new ArrayList<>();
        for (ResolveInfo ri : pm.queryIntentActivities(main, 0)) {
            String p = ri.activityInfo.packageName;
            if (p.equals(c.getPackageName())) continue;
            boolean dup = false;
            for (App a : out) {
                if (a.pkg.equals(p)) { dup = true; break; }
            }
            if (!dup) out.add(new App(p, ri.loadLabel(pm).toString()));
        }
        return out;
    }

    public static boolean installed(Context c, String pkg) {
        return pkg != null && !pkg.isEmpty()
                && c.getPackageManager().getLaunchIntentForPackage(pkg) != null;
    }

    public static String labelOf(Context c, String pkg) {
        try {
            PackageManager pm = c.getPackageManager();
            return pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
        } catch (Exception e) {
            return pkg;
        }
    }

    // Önce kullanıcının seçtiği uygulama, yoksa otomatik bul
    public static String resolve(Context c, String key, String saved) {
        if (installed(c, saved)) return saved;
        for (String p : candidates(key)) {
            if (installed(c, p)) return p;
        }
        String[] words = keywords(key);
        for (App a : allApps(c)) {
            String l = a.label.toLowerCase(Locale.ROOT);
            for (String w : words) {
                if (l.contains(w)) return a.pkg;
            }
        }
        return "";
    }

    static String[] candidates(String key) {
        switch (key) {
            case "pkg_nav":
                return new String[]{"com.google.android.apps.maps", "com.waze", "com.autonavi.amapauto"};
            case "pkg_music":
                return new String[]{"com.android.music", "com.google.android.music", "com.spotify.music"};
            case "pkg_phone":
                return new String[]{"com.android.dialer", "com.google.android.dialer", "com.android.contacts"};
            case "pkg_cam":
                return new String[]{"com.android.camera2", "com.android.camera", "com.mediatek.camera"};
            default:
                return new String[]{};
        }
    }

    static String[] keywords(String key) {
        switch (key) {
            case "pkg_nav":
                return new String[]{"navi", "map", "harita", "gps", "waze"};
            case "pkg_music":
                return new String[]{"music", "müzik", "muzik", "mp3", "player"};
            case "pkg_radio":
                return new String[]{"radio", "radyo"};
            case "pkg_phone":
                return new String[]{"phone", "telefon", "dialer"};
            case "pkg_cam":
                return new String[]{"camera", "kamera", "reverse", "cam"};
            default:
                return new String[]{};
        }
    }
}
