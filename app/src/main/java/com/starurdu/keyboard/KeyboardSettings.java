
package com.starurdu.keyboard;

import android.content.Context;
import android.content.SharedPreferences;

public final class KeyboardSettings {

    private static final String PREF_NAME = "star_keyboard_settings";

    private KeyboardSettings() {
    }

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        );
    }

    public static void setLanguage(Context context, String language) {
        getPrefs(context).edit()
            .putString("language", language)
            .apply();
    }

    public static String getLanguage(Context context) {
        return getPrefs(context).getString("language", "urdu");
    }

    public static void setDarkTheme(Context context, boolean enabled) {
        getPrefs(context).edit()
            .putBoolean("dark_theme", enabled)
            .apply();
    }

    public static boolean isDarkTheme(Context context) {
        return getPrefs(context).getBoolean("dark_theme", true);
    }

    public static void setVibration(Context context, boolean enabled) {
        getPrefs(context).edit()
            .putBoolean("vibration", enabled)
            .apply();
    }

    public static boolean isVibrationEnabled(Context context) {
        return getPrefs(context).getBoolean("vibration", false);
    }

    public static void setSound(Context context, boolean enabled) {
        getPrefs(context).edit()
            .putBoolean("sound", enabled)
            .apply();
    }

    public static boolean isSoundEnabled(Context context) {
        return getPrefs(context).getBoolean("sound", false);
    }
}
