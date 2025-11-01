package com.example.salahtracker.Helper;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

public final class LocaleManager {
    private static final String PREF="app_locale_prefs";
    private static final String KEY="selected_locale";

    private LocaleManager(){}

    public static void applySavedLocale(Context ctx){
        String tag = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .getString(KEY, "en");
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag));
    }

    public static void setLocale(Activity a, String langTag){
        SharedPreferences sp = a.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        String cur = sp.getString(KEY, "en");
        if (!langTag.equals(cur)){
            sp.edit().putString(KEY, langTag).apply();
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(langTag));
            a.recreate(); // forces re-inflate with new resources
        }
    }

    public static boolean isBn(){
        return AppCompatDelegate.getApplicationLocales().toLanguageTags().contains("bn");
    }
}
