package com.airplat.app.utilities;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import java.util.Locale;

/**
 * Applies the user's saved language (Persian or English) by wrapping the
 * Context's configuration. Every Activity calls LocaleHelper.wrap(base) from
 * attachBaseContext so the chosen language — and its matching RTL/LTR layout
 * direction — is honored app-wide. Persian automatically triggers RTL via
 * Configuration#setLayoutDirection(Locale).
 */
public final class LocaleHelper {

    public static final String PREFS_NAME = "airplat_settings";
    public static final String KEY_LANGUAGE = "language";

    public static final String LANGUAGE_FA = "fa";
    public static final String LANGUAGE_EN = "en";

    private LocaleHelper() {
    }

    public static Context wrap(Context context) {
        Locale locale = new Locale(getSavedLanguage(context));
        Locale.setDefault(locale);

        Configuration configuration = new Configuration(context.getResources().getConfiguration());
        configuration.setLocale(locale);
        configuration.setLayoutDirection(locale);

        return context.createConfigurationContext(configuration);
    }

    public static String getSavedLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_LANGUAGE, LANGUAGE_FA);
    }

    public static void saveLanguage(Context context, String language) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_LANGUAGE, language).apply();
    }
}
