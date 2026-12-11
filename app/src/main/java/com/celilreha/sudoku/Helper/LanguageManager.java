package com.celilreha.sudoku.Helper;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;

import androidx.appcompat.app.AlertDialog;

import com.celilreha.sudoku.R;

import java.util.Locale;

public class LanguageManager {
    private static final String PREF_NAME = "sudoku_prefs";
    private static final String KEY_LANGUAGE = "selected_language";

    public static final String LANG_TURKISH = "tr";
    public static final String LANG_ENGLISH = "en";

    public static final String[] LANG_NAMES = {
            "Türkçe 🇹🇷",
            "English 🇬🇧"
    };

    public static String getSelectedLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_LANGUAGE, LANG_TURKISH);
    }

    public static void setSelectedLanguage(Context context, String langCode) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_LANGUAGE, langCode).apply();
        applyLanguage(context, langCode);
    }

    public static Context applyLanguage(Context context) {
        String langCode = getSelectedLanguage(context);
        return applyLanguage(context, langCode);
    }

    public static Context applyLanguage(Context context, String langCode) {
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);

        Resources resources = context.getResources();
        Configuration config = new Configuration(resources.getConfiguration());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocales(new LocaleList(locale));
            return context.createConfigurationContext(config);
        } else {
            config.locale = locale;
            resources.updateConfiguration(config, resources.getDisplayMetrics());
            return context;
        }
    }

    public static void showLanguageDialog(Activity activity, Runnable onLanguageChanged) {
        String currentLang = getSelectedLanguage(activity);
        int currentSelection = currentLang.equals(LANG_ENGLISH) ? 1 : 0;

        new AlertDialog.Builder(activity)
                .setTitle(R.string.language_dialog_title)
                .setSingleChoiceItems(LANG_NAMES, currentSelection, (dialog, which) -> {
                    String chosenLang = (which == 1) ? LANG_ENGLISH : LANG_TURKISH;
                    setSelectedLanguage(activity, chosenLang);
                    dialog.dismiss();
                    if (onLanguageChanged != null) {
                        onLanguageChanged.run();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
