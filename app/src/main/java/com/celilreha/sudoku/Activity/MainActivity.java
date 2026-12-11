package com.celilreha.sudoku.Activity;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.celilreha.sudoku.Helper.CoinManager;
import com.celilreha.sudoku.Helper.DatabaseHelper;
import com.celilreha.sudoku.Helper.LanguageManager;
import com.celilreha.sudoku.Helper.ProgressionHelper;
import com.celilreha.sudoku.Helper.ThemeManager;
import com.celilreha.sudoku.R;

public class MainActivity extends AppCompatActivity {

    private View mainLayout;
    private TextView tvMainTitle;
    private TextView tvCoins;
    private View cardProgression;
    private TextView tvRankTitle;
    private TextView tvRankStars;
    private TextView tvNextRankHint;
    private Button btnContinue;
    private Button btnPlay;
    private Button btnTheme;
    private Button btnLanguage;
    private DatabaseHelper databaseHelper;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageManager.applyLanguage(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.hide();
        }

        databaseHelper = DatabaseHelper.getInstance(this);

        mainLayout = findViewById(R.id.mainLayout);
        tvMainTitle = findViewById(R.id.tvMainTitle);
        tvCoins = findViewById(R.id.tvCoins);

        cardProgression = findViewById(R.id.cardProgression);
        tvRankTitle = findViewById(R.id.tvRankTitle);
        tvRankStars = findViewById(R.id.tvRankStars);
        tvNextRankHint = findViewById(R.id.tvNextRankHint);

        btnContinue = findViewById(R.id.btnContinue);
        btnPlay = findViewById(R.id.btnPlay);
        btnPlay.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DifficultyActivity.class);
            startActivity(intent);
        });

        btnTheme = findViewById(R.id.btnTheme);
        btnTheme.setOnClickListener(v -> {
            ThemeManager.showThemeDialog(this, this::applyThemeUI);
        });

        btnLanguage = findViewById(R.id.btnLanguage);
        btnLanguage.setOnClickListener(v -> {
            LanguageManager.showLanguageDialog(this, this::recreate);
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showExitConfirmationDialog();
            }
        });

        applyThemeUI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyThemeUI();
    }

    private void applyThemeUI() {
        int theme = ThemeManager.getSelectedTheme(this);
        if (mainLayout != null) {
            mainLayout.setBackgroundColor(ThemeManager.getBackgroundColor(theme));
        }
        if (tvMainTitle != null) {
            tvMainTitle.setTextColor(ThemeManager.getBoardBorderColor(theme));
        }
        if (tvCoins != null) {
            tvCoins.setText("🪙 " + CoinManager.getCoins(this));
            tvCoins.setBackground(ThemeManager.createRoundedDrawable(
                    this,
                    ThemeManager.getCardBackgroundColor(theme),
                    ThemeManager.getCardBorderColor(theme),
                    1, 12
            ));
            tvCoins.setTextColor(ThemeManager.isDarkTheme(theme) ? Color.parseColor("#FFB74D") : Color.parseColor("#E65100"));
        }

        // Progression info
        int totalStars = databaseHelper.getTotalEarnedStars();
        int completedPuzzles = databaseHelper.getTotalCompletedPuzzles();
        ProgressionHelper.RankInfo rankInfo = ProgressionHelper.getRankInfo(totalStars);

        if (cardProgression != null) {
            cardProgression.setBackground(ThemeManager.createRoundedDrawable(
                    this,
                    ThemeManager.getCardBackgroundColor(theme),
                    ThemeManager.getCardBorderColor(theme),
                    1, 14
            ));
        }
        if (tvRankTitle != null) {
            tvRankTitle.setText("🏆 " + rankInfo.title);
            tvRankTitle.setTextColor(ThemeManager.getPrimaryColor(theme));
        }
        if (tvRankStars != null) {
            tvRankStars.setText(getString(R.string.progress_summary_format, completedPuzzles, 500, totalStars));
            tvRankStars.setTextColor(ThemeManager.getSecondaryTextColor(theme));
        }
        if (tvNextRankHint != null) {
            if (rankInfo.nextTitle != null) {
                tvNextRankHint.setText(getString(R.string.rank_next_format, rankInfo.nextTitle, rankInfo.starsToNext));
            } else {
                tvNextRankHint.setText(R.string.rank_max_reached);
            }
            tvNextRankHint.setTextColor(ThemeManager.getSecondaryTextColor(theme));
        }

        // Continue Button
        int lastDifficultyId = ProgressionHelper.getLastDifficultyId(this);
        int lastLevelId = ProgressionHelper.getLastLevelId(this);
        int lastPuzzleId = ProgressionHelper.getLastPuzzleId(this);

        if (lastDifficultyId > 0 && lastLevelId > 0 && lastPuzzleId > 0) {
            String diffName = DatabaseHelper.getLocalizedDifficultyName(this, lastDifficultyId);
            if (btnContinue != null) {
                btnContinue.setVisibility(View.VISIBLE);
                btnContinue.setText(getString(R.string.continue_game) + " (" + diffName + " #" + lastLevelId + ")");
                btnContinue.setBackground(ThemeManager.createRoundedDrawable(this, ThemeManager.getPrimaryColor(theme), ThemeManager.getPrimaryColor(theme), 1, 12));
                btnContinue.setTextColor(Color.WHITE);
                btnContinue.setOnClickListener(v -> {
                    Intent intent = new Intent(MainActivity.this, PlayActivity.class);
                    intent.putExtra("level_id", lastLevelId);
                    intent.putExtra("puzzle_id", lastPuzzleId);
                    intent.putExtra("difficulty_id", lastDifficultyId);
                    startActivity(intent);
                });
            }
            if (btnPlay != null) {
                btnPlay.setText(R.string.difficulty_selection);
                btnPlay.setBackground(ThemeManager.createRoundedDrawable(this, ThemeManager.getActionBtnBackgroundColor(theme), ThemeManager.getCardBorderColor(theme), 1, 12));
                btnPlay.setTextColor(ThemeManager.getActionBtnTextColor(theme));
            }
        } else {
            if (btnContinue != null) {
                btnContinue.setVisibility(View.GONE);
            }
            if (btnPlay != null) {
                btnPlay.setText(R.string.play);
                btnPlay.setBackground(ThemeManager.createRoundedDrawable(this, ThemeManager.getPrimaryColor(theme), ThemeManager.getPrimaryColor(theme), 1, 12));
                btnPlay.setTextColor(Color.WHITE);
            }
        }

        if (btnTheme != null) {
            btnTheme.setText(R.string.btn_theme);
            btnTheme.setBackground(ThemeManager.createRoundedDrawable(this, ThemeManager.getActionBtnBackgroundColor(theme), ThemeManager.getCardBorderColor(theme), 1, 10));
            btnTheme.setTextColor(ThemeManager.getActionBtnTextColor(theme));
        }
        if (btnLanguage != null) {
            String currentLang = LanguageManager.getSelectedLanguage(this);
            if (LanguageManager.LANG_ENGLISH.equals(currentLang)) {
                btnLanguage.setText("🇬🇧 EN");
            } else {
                btnLanguage.setText("🇹🇷 TR");
            }
            btnLanguage.setBackground(ThemeManager.createRoundedDrawable(this, ThemeManager.getActionBtnBackgroundColor(theme), ThemeManager.getCardBorderColor(theme), 1, 10));
            btnLanguage.setTextColor(ThemeManager.getActionBtnTextColor(theme));
        }
        ThemeManager.applyStatusBar(this, theme, true);
    }

    private void showExitConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.exit_dialog_title)
                .setMessage(R.string.exit_dialog_message)
                .setNegativeButton(R.string.no, null)
                .setPositiveButton(R.string.yes, (dialog, which) -> finish())
                .show();
    }
}
