package com.navsun.launcher;

import android.content.Context;
import android.content.SharedPreferences;

public class Cfg {
    public static SharedPreferences p(Context c) {
        return c.getSharedPreferences("navsun", Context.MODE_PRIVATE);
    }

    public static String str(Context c, String k, String def) {
        return p(c).getString(k, def);
    }

    public static boolean bool(Context c, String k, boolean def) {
        return p(c).getBoolean(k, def);
    }

    public static int dp(Context c, int v) {
        return (int) (v * c.getResources().getDisplayMetrics().density);
    }

    public static int color(Context c) {
        switch (str(c, "accent", "red")) {
            case "blue": return 0xFF2D7DFF;
            case "green": return 0xFF22C55E;
            case "orange": return 0xFFFF8A00;
            case "white": return 0xFFEEEEEE;
            default: return 0xFFE10600;
        }
    }

    public static String pkg(Context c, String key) {
        String def = key.equals("pkg_nav") ? "com.google.android.apps.maps" : "";
        return str(c, key, def);
    }
}
