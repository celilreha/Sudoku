package com.celilreha.sudoku.Helper;

import android.content.Context;
import android.content.SharedPreferences;

public class CoinManager {
    private static final String PREF_NAME = "sudoku_prefs";
    private static final String KEY_COINS = "user_coins";
    private static final String KEY_THEME_UNLOCKED_PREFIX = "theme_unlocked_";

    public static final int INITIAL_COINS = 100;

    public static final int[] THEME_PRICES = {
            0,    // Klasik Mavi (Free)
            0,    // Karanlık Mod (Free)
            150,  // Sıcak Kağıt
            250,  // Zümrüt Yeşili
            400,  // Gece Moru
            500,  // Derin Okyanus
            600,  // Gün Batımı
            700,  // Gül Kurusu
            800   // Nordik Buz
    };

    public static int getCoins(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_COINS, INITIAL_COINS);
    }

    public static void addCoins(Context context, int amount) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        int current = prefs.getInt(KEY_COINS, INITIAL_COINS);
        prefs.edit().putInt(KEY_COINS, current + amount).apply();
    }

    public static boolean deductCoins(Context context, int amount) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        int current = prefs.getInt(KEY_COINS, INITIAL_COINS);
        if (current >= amount) {
            prefs.edit().putInt(KEY_COINS, current - amount).apply();
            return true;
        }
        return false;
    }

    public static boolean isThemeUnlocked(Context context, int themeIndex) {
        return true; // All themes unlocked for testing!
    }

    public static void unlockTheme(Context context, int themeIndex) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_THEME_UNLOCKED_PREFIX + themeIndex, true).apply();
    }

    public static int getThemePrice(int themeIndex) {
        if (themeIndex >= 0 && themeIndex < THEME_PRICES.length) {
            return THEME_PRICES[themeIndex];
        }
        return 0;
    }
}
