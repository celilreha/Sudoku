package com.celilreha.sudoku.Helper;

import android.content.Context;
import android.content.SharedPreferences;

public class ProgressionHelper {
    private static final String PREF_NAME = "sudoku_prefs";
    private static final String KEY_LAST_PUZZLE_ID = "last_puzzle_id";
    private static final String KEY_LAST_LEVEL_ID = "last_level_id";
    private static final String KEY_LAST_DIFFICULTY_ID = "last_difficulty_id";

    public static class RankInfo {
        public final String title;
        public final String nextTitle;
        public final int currentMinStars;
        public final int nextMinStars;
        public final int starsToNext;

        public RankInfo(String title, String nextTitle, int currentMinStars, int nextMinStars, int starsToNext) {
            this.title = title;
            this.nextTitle = nextTitle;
            this.currentMinStars = currentMinStars;
            this.nextMinStars = nextMinStars;
            this.starsToNext = starsToNext;
        }
    }

    private static final int[] THRESHOLDS = {0, 6, 20, 50, 100, 200};
    private static final String[] TITLES = {
            "Çırak",
            "Gözlemci",
            "Stratejist",
            "Mantık Ustası",
            "Uzman",
            "Büyük Usta"
    };

    public static RankInfo getRankInfo(int totalStars) {
        int index = 0;
        for (int i = THRESHOLDS.length - 1; i >= 0; i--) {
            if (totalStars >= THRESHOLDS[i]) {
                index = i;
                break;
            }
        }

        String currentTitle = TITLES[index];
        int currentMin = THRESHOLDS[index];
        if (index == TITLES.length - 1) {
            return new RankInfo(currentTitle, null, currentMin, currentMin, 0);
        }

        String nextTitle = TITLES[index + 1];
        int nextMin = THRESHOLDS[index + 1];
        int remaining = Math.max(0, nextMin - totalStars);
        return new RankInfo(currentTitle, nextTitle, currentMin, nextMin, remaining);
    }

    public static int calculateStars(int mistakesCount) {
        if (mistakesCount <= 0) return 3;
        if (mistakesCount == 1) return 2;
        return 1;
    }

    public static String getStarsEmoji(int stars) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            sb.append(i < stars ? "★" : "☆");
        }
        return sb.toString();
    }

    public static void saveLastPlayed(Context context, int puzzleId, int levelId, int difficultyId) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putInt(KEY_LAST_PUZZLE_ID, puzzleId)
                .putInt(KEY_LAST_LEVEL_ID, levelId)
                .putInt(KEY_LAST_DIFFICULTY_ID, difficultyId)
                .apply();
    }

    public static void clearLastPlayed(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .remove(KEY_LAST_PUZZLE_ID)
                .remove(KEY_LAST_LEVEL_ID)
                .remove(KEY_LAST_DIFFICULTY_ID)
                .apply();
    }

    public static int getLastPuzzleId(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getInt(KEY_LAST_PUZZLE_ID, -1);
    }

    public static int getLastLevelId(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getInt(KEY_LAST_LEVEL_ID, 1);
    }

    public static int getLastDifficultyId(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getInt(KEY_LAST_DIFFICULTY_ID, 1);
    }
}
