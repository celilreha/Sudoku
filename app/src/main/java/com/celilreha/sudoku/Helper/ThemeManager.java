package com.celilreha.sudoku.Helper;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.view.WindowInsetsControllerCompat;

import com.celilreha.sudoku.R;

public class ThemeManager {
    private static final String PREF_NAME = "sudoku_prefs";
    private static final String KEY_THEME = "selected_theme";

    public static final int THEME_CLASSIC_BLUE = 0;
    public static final int THEME_DARK = 1;
    public static final int THEME_WARM_PAPER = 2;
    public static final int THEME_EMERALD = 3;
    public static final int THEME_MIDNIGHT = 4;
    public static final int THEME_DEEP_OCEAN = 5;
    public static final int THEME_SUNSET = 6;
    public static final int THEME_ROSE = 7;
    public static final int THEME_NORDIC = 8;

    private static final int[] THEME_NAME_RES_IDS = {
            R.string.theme_classic_blue,
            R.string.theme_dark,
            R.string.theme_warm_paper,
            R.string.theme_emerald,
            R.string.theme_midnight,
            R.string.theme_deep_ocean,
            R.string.theme_sunset,
            R.string.theme_rose,
            R.string.theme_nordic
    };

    public static String getThemeName(Context context, int themeIndex) {
        if (themeIndex >= 0 && themeIndex < THEME_NAME_RES_IDS.length) {
            return context.getString(THEME_NAME_RES_IDS[themeIndex]);
        }
        return context.getString(R.string.theme_classic_blue);
    }

    public static int getSelectedTheme(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        int theme = prefs.getInt(KEY_THEME, THEME_CLASSIC_BLUE);
        if (theme < 0 || theme >= THEME_NAME_RES_IDS.length) {
            return THEME_CLASSIC_BLUE;
        }
        return theme;
    }

    public static void setSelectedTheme(Context context, int themeIndex) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_THEME, themeIndex).apply();
    }

    public static boolean isDarkTheme(int theme) {
        return theme == THEME_DARK || theme == THEME_DEEP_OCEAN;
    }

    public static void showThemeDialog(Activity activity, Runnable onThemeChanged) {
        int current = getSelectedTheme(activity);
        int userCoins = CoinManager.getCoins(activity);

        int padH = dpToPx(activity, 16);
        int padV = dpToPx(activity, 12);
        int swatchSize = dpToPx(activity, 22);

        String[] displayNames = new String[THEME_NAME_RES_IDS.length];
        for (int i = 0; i < displayNames.length; i++) {
            displayNames[i] = getThemeName(activity, i);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(activity, android.R.layout.simple_list_item_1, displayNames) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(padH, padV, padH, padV);

                View swatch = new View(activity);
                LinearLayout.LayoutParams swatchParams = new LinearLayout.LayoutParams(swatchSize, swatchSize);
                swatchParams.setMarginEnd(dpToPx(activity, 12));
                swatch.setLayoutParams(swatchParams);

                GradientDrawable circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(getPrimaryColor(position));
                circle.setStroke(dpToPx(activity, 2), getBoardBorderColor(position));
                swatch.setBackground(circle);

                boolean unlocked = CoinManager.isThemeUnlocked(activity, position);
                int price = CoinManager.getThemePrice(position);

                TextView tvName = new TextView(activity);
                LinearLayout.LayoutParams tvParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                tvName.setLayoutParams(tvParams);
                tvName.setText(getThemeName(activity, position));
                tvName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                tvName.setTextColor(Color.parseColor("#263238"));

                TextView tvStatus = new TextView(activity);
                tvStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);

                row.addView(swatch);
                row.addView(tvName);

                if (unlocked) {
                    if (position == current) {
                        tvStatus.setText(activity.getString(R.string.theme_status_selected));
                        tvStatus.setTextColor(getPrimaryColor(position));
                    } else {
                        tvStatus.setText(activity.getString(R.string.theme_status_use));
                        tvStatus.setTextColor(Color.parseColor("#546E7A"));
                    }
                } else {
                    tvStatus.setText("🔒 " + price + " 🪙");
                    tvStatus.setTextColor(Color.parseColor("#D84315"));
                }
                row.addView(tvStatus);

                return row;
            }
        };

        new AlertDialog.Builder(activity)
                .setTitle(activity.getString(R.string.theme_dialog_title, userCoins))
                .setAdapter(adapter, (dialog, which) -> {
                    boolean unlocked = CoinManager.isThemeUnlocked(activity, which);
                    String chosenName = getThemeName(activity, which);
                    if (unlocked) {
                        setSelectedTheme(activity, which);
                        dialog.dismiss();
                        if (onThemeChanged != null) {
                            onThemeChanged.run();
                        }
                    } else {
                        int price = CoinManager.getThemePrice(which);
                        if (CoinManager.getCoins(activity) >= price) {
                            new AlertDialog.Builder(activity)
                                    .setTitle(R.string.theme_buy_title)
                                    .setMessage(activity.getString(R.string.theme_buy_message, chosenName, price))
                                    .setPositiveButton(R.string.buy_button, (d, w) -> {
                                        if (CoinManager.deductCoins(activity, price)) {
                                            CoinManager.unlockTheme(activity, which);
                                            setSelectedTheme(activity, which);
                                            Toast.makeText(activity, activity.getString(R.string.theme_buy_success, chosenName), Toast.LENGTH_SHORT).show();
                                            if (onThemeChanged != null) {
                                                onThemeChanged.run();
                                            }
                                        }
                                    })
                                    .setNegativeButton(R.string.cancel, null)
                                    .show();
                        } else {
                            new AlertDialog.Builder(activity)
                                    .setTitle(R.string.theme_insufficient_coins_title)
                                    .setMessage(activity.getString(R.string.theme_insufficient_coins_msg, price, CoinManager.getCoins(activity)))
                                    .setPositiveButton(R.string.all_puzzles_finished, null)
                                    .show();
                        }
                    }
                })
                .setNegativeButton(R.string.close, null)
                .show();
    }

    public static void applyStatusBar(Activity activity, int theme, boolean useBackgroundColor) {
        Window window = activity.getWindow();
        if (window == null) return;
        int color = useBackgroundColor ? getBackgroundColor(theme) : getToolbarColor(theme);
        window.setStatusBarColor(color);

        boolean lightIcons;
        if (useBackgroundColor) {
            lightIcons = !isDarkTheme(theme);
        } else {
            lightIcons = false;
        }
        new WindowInsetsControllerCompat(window, window.getDecorView())
                .setAppearanceLightStatusBars(lightIcons);
    }

    public static Drawable createRoundedDrawable(Context context, int fillColor, int strokeColor, int strokeWidthDp, float radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(fillColor);
        drawable.setCornerRadius(dpToPx(context, radiusDp));
        if (strokeWidthDp > 0) {
            drawable.setStroke(dpToPx(context, strokeWidthDp), strokeColor);
        }
        return drawable;
    }

    public static int dpToPx(Context context, float dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, context.getResources().getDisplayMetrics()));
    }

    // Screen background
    public static int getBackgroundColor(int theme) {
        switch (theme) {
            case THEME_DARK:
                return Color.parseColor("#121212");
            case THEME_WARM_PAPER:
                return Color.parseColor("#F5EBE0");
            case THEME_EMERALD:
                return Color.parseColor("#E8F5E9");
            case THEME_MIDNIGHT:
                return Color.parseColor("#F3E5F5");
            case THEME_DEEP_OCEAN:
                return Color.parseColor("#0A192F");
            case THEME_SUNSET:
                return Color.parseColor("#FFF3E0");
            case THEME_ROSE:
                return Color.parseColor("#FCE4EC");
            case THEME_NORDIC:
                return Color.parseColor("#ECEFF1");
            default:
                return Color.parseColor("#F0F4F8");
        }
    }

    // Toolbar & Primary Accent
    public static int getToolbarColor(int theme) {
        switch (theme) {
            case THEME_DARK:
                return Color.parseColor("#1F2933");
            case THEME_WARM_PAPER:
                return Color.parseColor("#6D4C41");
            case THEME_EMERALD:
                return Color.parseColor("#2E7D32");
            case THEME_MIDNIGHT:
                return Color.parseColor("#6A1B9A");
            case THEME_DEEP_OCEAN:
                return Color.parseColor("#112240");
            case THEME_SUNSET:
                return Color.parseColor("#D84315");
            case THEME_ROSE:
                return Color.parseColor("#AD1457");
            case THEME_NORDIC:
                return Color.parseColor("#455A64");
            default:
                return Color.parseColor("#1565C0");
        }
    }

    public static int getPrimaryColor(int theme) {
        switch (theme) {
            case THEME_DARK:
                return Color.parseColor("#3B82F6");
            case THEME_WARM_PAPER:
                return Color.parseColor("#8D5B4C");
            case THEME_EMERALD:
                return Color.parseColor("#2E7D32");
            case THEME_MIDNIGHT:
                return Color.parseColor("#7B1FA2");
            case THEME_DEEP_OCEAN:
                return Color.parseColor("#00B4D8");
            case THEME_SUNSET:
                return Color.parseColor("#E65100");
            case THEME_ROSE:
                return Color.parseColor("#C2185B");
            case THEME_NORDIC:
                return Color.parseColor("#546E7A");
            default:
                return Color.parseColor("#1565C0");
        }
    }

    public static int getCardBackgroundColor(int theme) {
        switch (theme) {
            case THEME_DARK:
                return Color.parseColor("#1E1E1E");
            case THEME_WARM_PAPER:
                return Color.parseColor("#FAF3EC");
            case THEME_DEEP_OCEAN:
                return Color.parseColor("#112240");
            case THEME_SUNSET:
                return Color.parseColor("#FFF8F1");
            case THEME_ROSE:
                return Color.parseColor("#FFF5F8");
            default:
                return Color.parseColor("#FFFFFF");
        }
    }

    public static int getCardBorderColor(int theme) {
        switch (theme) {
            case THEME_DARK:
                return Color.parseColor("#333333");
            case THEME_WARM_PAPER:
                return Color.parseColor("#DFD0C0");
            case THEME_EMERALD:
                return Color.parseColor("#C8E6C9");
            case THEME_MIDNIGHT:
                return Color.parseColor("#E1BEE7");
            case THEME_DEEP_OCEAN:
                return Color.parseColor("#233554");
            case THEME_SUNSET:
                return Color.parseColor("#FFCCBC");
            case THEME_ROSE:
                return Color.parseColor("#F8BBD0");
            case THEME_NORDIC:
                return Color.parseColor("#CFD8DC");
            default:
                return Color.parseColor("#DCE4EE");
        }
    }

    public static int getBoardBorderColor(int theme) {
        switch (theme) {
            case THEME_DARK:
                return Color.parseColor("#455A64");
            case THEME_WARM_PAPER:
                return Color.parseColor("#5D4037");
            case THEME_EMERALD:
                return Color.parseColor("#1B5E20");
            case THEME_MIDNIGHT:
                return Color.parseColor("#4A148C");
            case THEME_DEEP_OCEAN:
                return Color.parseColor("#1D3557");
            case THEME_SUNSET:
                return Color.parseColor("#BF360C");
            case THEME_ROSE:
                return Color.parseColor("#880E4F");
            case THEME_NORDIC:
                return Color.parseColor("#37474F");
            default:
                return Color.parseColor("#1A237E");
        }
    }

    public static int getCellBackgroundColor(int theme) {
        switch (theme) {
            case THEME_DARK:
                return Color.parseColor("#1E1E1E");
            case THEME_WARM_PAPER:
                return Color.parseColor("#F7EFE5");
            case THEME_DEEP_OCEAN:
                return Color.parseColor("#112240");
            default:
                return Color.WHITE;
        }
    }

    public static int getCellRelatedBackgroundColor(int theme) {
        switch (theme) {
            case THEME_DARK:
                return Color.parseColor("#2A2F3A");
            case THEME_WARM_PAPER:
                return Color.parseColor("#EADFD3");
            case THEME_EMERALD:
                return Color.parseColor("#E8F5E9");
            case THEME_MIDNIGHT:
                return Color.parseColor("#F3E5F5");
            case THEME_DEEP_OCEAN:
                return Color.parseColor("#1A2F4E");
            case THEME_SUNSET:
                return Color.parseColor("#FFE8D6");
            case THEME_ROSE:
                return Color.parseColor("#FCE4EC");
            case THEME_NORDIC:
                return Color.parseColor("#ECEFF1");
            default:
                return Color.parseColor("#E8EAF6");
        }
    }

    public static int getCellSelectedBackgroundColor(int theme) {
        switch (theme) {
            case THEME_DARK:
                return Color.parseColor("#37474F");
            case THEME_WARM_PAPER:
                return Color.parseColor("#D7CCC8");
            case THEME_EMERALD:
                return Color.parseColor("#A5D6A7");
            case THEME_MIDNIGHT:
                return Color.parseColor("#CE93D8");
            case THEME_DEEP_OCEAN:
                return Color.parseColor("#264B73");
            case THEME_SUNSET:
                return Color.parseColor("#FFAB91");
            case THEME_ROSE:
                return Color.parseColor("#F48FB1");
            case THEME_NORDIC:
                return Color.parseColor("#B0BEC5");
            default:
                return Color.parseColor("#BBDEFB");
        }
    }

    public static int getCellSameDigitBackgroundColor(int theme) {
        switch (theme) {
            case THEME_DARK:
                return Color.parseColor("#283593");
            case THEME_WARM_PAPER:
                return Color.parseColor("#DFC5B2");
            case THEME_EMERALD:
                return Color.parseColor("#C8E6C9");
            case THEME_MIDNIGHT:
                return Color.parseColor("#E1BEE7");
            case THEME_DEEP_OCEAN:
                return Color.parseColor("#1F3E63");
            case THEME_SUNSET:
                return Color.parseColor("#FFCCBC");
            case THEME_ROSE:
                return Color.parseColor("#F8BBD0");
            case THEME_NORDIC:
                return Color.parseColor("#CFD8DC");
            default:
                return Color.parseColor("#90CAF9");
        }
    }

    public static int getCellConflictBackgroundColor(int theme) {
        return isDarkTheme(theme) ? Color.parseColor("#5C2020") : Color.parseColor("#FFCDD2");
    }

    public static int getCellSelectedConflictBackgroundColor(int theme) {
        return isDarkTheme(theme) ? Color.parseColor("#7F2B2B") : Color.parseColor("#EF9A9A");
    }

    public static int getGivenTextColor(int theme) {
        switch (theme) {
            case THEME_DARK:
            case THEME_DEEP_OCEAN:
                return Color.parseColor("#FFFFFF");
            case THEME_WARM_PAPER:
                return Color.parseColor("#3E2723");
            default:
                return Color.parseColor("#1A1A2E");
        }
    }

    public static int getUserTextColor(int theme) {
        switch (theme) {
            case THEME_DARK:
            case THEME_DEEP_OCEAN:
                return Color.parseColor("#00E5FF");
            case THEME_WARM_PAPER:
                return Color.parseColor("#9C6644");
            case THEME_EMERALD:
                return Color.parseColor("#2E7D32");
            case THEME_MIDNIGHT:
                return Color.parseColor("#7B1FA2");
            case THEME_SUNSET:
                return Color.parseColor("#E65100");
            case THEME_ROSE:
                return Color.parseColor("#C2185B");
            case THEME_NORDIC:
                return Color.parseColor("#37474F");
            default:
                return Color.parseColor("#1565C0");
        }
    }

    public static int getSecondaryTextColor(int theme) {
        if (isDarkTheme(theme)) {
            return Color.parseColor("#CBD5E1");
        }
        return Color.parseColor("#546E7A");
    }

    public static int getNoteTextColor(int theme) {
        return isDarkTheme(theme) ? Color.parseColor("#CFD8DC") : Color.parseColor("#546E7A");
    }

    public static int getErrorTextColor(int theme) {
        return isDarkTheme(theme) ? Color.parseColor("#FF8A80") : Color.parseColor("#C62828");
    }

    public static int getActionBtnBackgroundColor(int theme) {
        switch (theme) {
            case THEME_DARK:
                return Color.parseColor("#1E293B");
            case THEME_DEEP_OCEAN:
                return Color.parseColor("#112240");
            case THEME_WARM_PAPER:
                return Color.parseColor("#FAF3EC");
            case THEME_SUNSET:
                return Color.parseColor("#FFF8F1");
            case THEME_ROSE:
                return Color.parseColor("#FFF5F8");
            default:
                return Color.parseColor("#FFFFFF");
        }
    }

    public static int getActionBtnTextColor(int theme) {
        switch (theme) {
            case THEME_DARK:
            case THEME_DEEP_OCEAN:
                return Color.parseColor("#E2E8F0");
            case THEME_WARM_PAPER:
                return Color.parseColor("#5D4037");
            case THEME_EMERALD:
                return Color.parseColor("#1B5E20");
            case THEME_MIDNIGHT:
                return Color.parseColor("#4A148C");
            case THEME_SUNSET:
                return Color.parseColor("#BF360C");
            case THEME_ROSE:
                return Color.parseColor("#880E4F");
            case THEME_NORDIC:
                return Color.parseColor("#37474F");
            default:
                return Color.parseColor("#1565C0");
        }
    }

    public static int getCompletedNumBtnBgColor(int theme) {
        return isDarkTheme(theme) ? Color.parseColor("#0F172A") : Color.parseColor("#ECEFF1");
    }

    public static int getCompletedNumBtnTextColor(int theme) {
        return isDarkTheme(theme) ? Color.parseColor("#475569") : Color.parseColor("#B0BEC5");
    }
}
