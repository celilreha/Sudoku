package com.celilreha.sudoku.Activity;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.celilreha.sudoku.Helper.AdManager;
import com.celilreha.sudoku.Helper.CoinManager;
import com.celilreha.sudoku.Helper.DatabaseHelper;
import com.celilreha.sudoku.Helper.SudokuSolver;
import com.celilreha.sudoku.Helper.ThemeManager;
import com.celilreha.sudoku.Model.Global;
import com.celilreha.sudoku.Model.Level;
import com.celilreha.sudoku.Model.Sudoku;
import com.celilreha.sudoku.Model.Undo;
import com.celilreha.sudoku.R;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Locale;

public class PlayActivity extends AppCompatActivity {

    private final TextView[][] boardCells = new TextView[9][9];
    private final boolean[][] isGiven = new boolean[9][9];
    private final String[][] cellNotes = new String[9][9];
    private final Button[] digitButtons = new Button[9];
    private final Deque<Undo> undoStack = new ArrayDeque<>();

    private int selectedRow = -1;
    private int selectedCol = -1;
    private int cellHeightPx = 0;
    private boolean isGlobalNoteActive = false;

    private int levelId;
    private int difficultyId;
    private int puzzleId;
    private Sudoku sudoku;
    private char[] currentBoardChars;
    private String solutionString;

    private int mistakesCount = 0;
    private static final int MAX_MISTAKES = 3;

    private int remainingHints = 3;

    private long secondsElapsed = 0;
    private boolean isTimerRunning = false;
    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (isTimerRunning) {
                secondsElapsed++;
                updateTimerUI();
                timerHandler.postDelayed(this, 1000);
            }
        }
    };

    private TextView tvMistakes;
    private TextView tvTimer;
    private TextView tvGameLevel;
    private Button btnUndo;
    private Button btnClear;
    private Button btnNote;
    private Button btnHint;

    private DatabaseHelper databaseHelper;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(com.celilreha.sudoku.Helper.LanguageManager.applyLanguage(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.play_activity);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        databaseHelper = DatabaseHelper.getInstance(this);

        tvGameLevel = findViewById(R.id.tvGameLevel);
        tvMistakes = findViewById(R.id.tvMistakes);
        tvTimer = findViewById(R.id.tvTimer);
        btnUndo = findViewById(R.id.btnUndo);
        btnClear = findViewById(R.id.btnClear);
        btnNote = findViewById(R.id.btnNote);
        btnHint = findViewById(R.id.btnHint);

        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        ImageButton btnTheme = findViewById(R.id.btnTheme);
        if (btnTheme != null) {
            btnTheme.setOnClickListener(v -> ThemeManager.showThemeDialog(this, this::applyThemeUI));
        }

        if (savedInstanceState != null) {
            mistakesCount = savedInstanceState.getInt("mistakes_count", 0);
            secondsElapsed = savedInstanceState.getLong("seconds_elapsed", 0);
            remainingHints = savedInstanceState.getInt("remaining_hints", 3);
        }

        initPuzzleData();
        buildBoardUI();
        initControls();
        updateMistakesUI();
        updateTimerUI();
        updateHintButtonUI();
        applyThemeUI();

        LinearLayout adContainer = findViewById(R.id.adContainer);
        if (adContainer != null) {
            AdManager.loadBannerAd(this, adContainer);
        }

        startTimer();
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyThemeUI();
        if (!isTimerRunning && mistakesCount < MAX_MISTAKES) {
            startTimer();
        }
    }

    private void applyThemeUI() {
        int theme = ThemeManager.getSelectedTheme(this);
        View rootLayout = findViewById(R.id.rootLayout);
        if (rootLayout != null) {
            rootLayout.setBackgroundColor(ThemeManager.getBackgroundColor(theme));
        }

        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            if (ThemeManager.isDarkTheme(theme)) {
                btnBack.setImageResource(R.drawable.ic_back);
            } else {
                btnBack.setImageResource(R.drawable.ic_back_dark);
            }
        }

        ImageButton btnTheme = findViewById(R.id.btnTheme);
        if (btnTheme != null) {
            if (ThemeManager.isDarkTheme(theme)) {
                btnTheme.setImageResource(R.drawable.ic_palette_white);
            } else {
                btnTheme.setImageResource(R.drawable.ic_palette);
            }
        }

        if (tvGameLevel != null) {
            tvGameLevel.setTextColor(ThemeManager.getPrimaryColor(theme));
        }
        if (tvMistakes != null) {
            tvMistakes.setTextColor(ThemeManager.getErrorTextColor(theme));
        }
        if (tvTimer != null) {
            tvTimer.setTextColor(ThemeManager.getSecondaryTextColor(theme));
        }

        int btnBg = ThemeManager.getActionBtnBackgroundColor(theme);
        int btnText = ThemeManager.getActionBtnTextColor(theme);
        int strokeColor = ThemeManager.getCardBorderColor(theme);

        if (btnUndo != null) {
            btnUndo.setBackground(ThemeManager.createRoundedDrawable(this, btnBg, strokeColor, 1, 8));
            btnUndo.setTextColor(btnText);
        }
        if (btnClear != null) {
            btnClear.setBackground(ThemeManager.createRoundedDrawable(this, btnBg, strokeColor, 1, 8));
            btnClear.setTextColor(btnText);
        }
        if (btnNote != null) {
            if (isGlobalNoteActive) {
                btnNote.setBackground(ThemeManager.createRoundedDrawable(this, ThemeManager.getPrimaryColor(theme), ThemeManager.getPrimaryColor(theme), 1, 8));
                btnNote.setTextColor(Color.WHITE);
            } else {
                btnNote.setBackground(ThemeManager.createRoundedDrawable(this, btnBg, strokeColor, 1, 8));
                btnNote.setTextColor(btnText);
            }
        }
        updateHintButtonUI();

        updateDigitButtonCounts();
        buildBoardUI();
        highlightCells();
        ThemeManager.applyStatusBar(this, theme, true);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("mistakes_count", mistakesCount);
        outState.putLong("seconds_elapsed", secondsElapsed);
        outState.putInt("remaining_hints", remainingHints);
    }

    private void initPuzzleData() {
        Global global = (Global) getApplication();
        difficultyId = getIntent().getIntExtra("difficulty_id", global.getDifficultyId());

        Level level = null;
        if (getIntent().hasExtra("level")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                level = getIntent().getSerializableExtra("level", Level.class);
            } else {
                @SuppressWarnings("deprecation")
                Level legacyLevel = (Level) getIntent().getSerializableExtra("level");
                level = legacyLevel;
            }
        }

        if (global.isNextEnable()) {
            global.setNextEnable(false);
            levelId = global.getLevelId();
            sudoku = databaseHelper.getPuzzleByLevelAndDifficulty(levelId, difficultyId);
        } else if (level != null) {
            levelId = level.getId();
            puzzleId = level.getPuzzleId();
            sudoku = databaseHelper.getPuzzleById(puzzleId);
        } else {
            levelId = getIntent().getIntExtra("level_id", 1);
            puzzleId = getIntent().getIntExtra("puzzle_id", 0);
            if (puzzleId > 0) {
                sudoku = databaseHelper.getPuzzleById(puzzleId);
            } else {
                sudoku = databaseHelper.getPuzzleByLevelAndDifficulty(levelId, difficultyId);
            }
        }

        if (sudoku != null) {
            puzzleId = sudoku.getId();
            com.celilreha.sudoku.Helper.ProgressionHelper.saveLastPlayed(this, puzzleId, levelId, difficultyId);
            String puzzleTitle = getString(R.string.puzzle_title, levelId);
            setTitle(puzzleTitle);
            if (tvGameLevel != null) {
                tvGameLevel.setText(puzzleTitle);
            }

            String puzzleSolving = sudoku.getPuzzleSolving();
            String puzzleUnsolved = sudoku.getPuzzleUnsolved();
            currentBoardChars = puzzleSolving.toCharArray();

            if (secondsElapsed == 0) {
                secondsElapsed = sudoku.getSecondsElapsed();
            }
            if (mistakesCount == 0) {
                mistakesCount = sudoku.getMistakesCount();
            }

            decodeNotes(sudoku.getPuzzleNotes());

            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 9; j++) {
                    int index = i * 9 + j;
                    char unsolvedChar = (index < puzzleUnsolved.length()) ? puzzleUnsolved.charAt(index) : '0';
                    isGiven[i][j] = (unsolvedChar != '0');
                }
            }

            // Compute solution via solver
            solutionString = SudokuSolver.solve(puzzleUnsolved);
        } else {
            currentBoardChars = new char[81];
            Arrays.fill(currentBoardChars, '0');
            clearNotes();
        }
    }

    private String encodeNotes() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                String notes = cellNotes[i][j];
                sb.append(notes == null ? "" : notes);
                if (i * 9 + j < 80) {
                    sb.append(";");
                }
            }
        }
        return sb.toString();
    }

    private void decodeNotes(String dbNotes) {
        clearNotes();
        if (dbNotes == null || dbNotes.isEmpty()) return;
        String[] parts = dbNotes.split(";", -1);
        for (int i = 0; i < Math.min(81, parts.length); i++) {
            int r = i / 9;
            int c = i % 9;
            cellNotes[r][c] = parts[i];
        }
    }

    private void clearNotes() {
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                cellNotes[i][j] = "";
            }
        }
    }

    private String formatNoteGrid(String notes) {
        if (notes == null || notes.isEmpty()) return "";
        StringBuilder line1 = new StringBuilder();
        StringBuilder line2 = new StringBuilder();
        StringBuilder line3 = new StringBuilder();

        line1.append(notes.contains("1") ? "1" : " ").append(" ")
                .append(notes.contains("2") ? "2" : " ").append(" ")
                .append(notes.contains("3") ? "3" : " ");

        line2.append(notes.contains("4") ? "4" : " ").append(" ")
                .append(notes.contains("5") ? "5" : " ").append(" ")
                .append(notes.contains("6") ? "6" : " ");

        line3.append(notes.contains("7") ? "7" : " ").append(" ")
                .append(notes.contains("8") ? "8" : " ").append(" ")
                .append(notes.contains("9") ? "9" : " ");

        return line1.toString() + "\n" + line2.toString() + "\n" + line3.toString();
    }

    private void buildBoardUI() {
        LinearLayout container = findViewById(R.id.linearLayout_Play);
        container.removeAllViews();

        int theme = ThemeManager.getSelectedTheme(this);
        int displayWidth = getResources().getDisplayMetrics().widthPixels;

        int padOuterPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 3.5f, getResources().getDisplayMetrics());
        int boxGapPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 3.5f, getResources().getDisplayMetrics());
        int cellGapPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1.0f, getResources().getDisplayMetrics());

        int boardPaddingPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20, getResources().getDisplayMetrics());
        int availableWidth = displayWidth - boardPaddingPx;

        int totalGapsWidth = (2 * padOuterPx) + (2 * boxGapPx) + (6 * cellGapPx);
        cellHeightPx = Math.max(30, (availableWidth - totalGapsWidth) / 9);

        container.setBackgroundColor(ThemeManager.getBoardBorderColor(theme));
        container.setPadding(padOuterPx, padOuterPx, padOuterPx, padOuterPx);

        for (int i = 0; i < 9; i++) {
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setBaselineAligned(false);
            rowLayout.setBackgroundColor(ThemeManager.getBoardBorderColor(theme));

            int bottomMargin = (i == 8) ? 0 : ((i == 2 || i == 5) ? boxGapPx : cellGapPx);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, cellHeightPx);
            rowParams.setMargins(0, 0, 0, bottomMargin);
            rowLayout.setLayoutParams(rowParams);

            for (int j = 0; j < 9; j++) {
                TextView cell = new TextView(this);
                boardCells[i][j] = cell;

                int rightMargin = (j == 8) ? 0 : ((j == 2 || j == 5) ? boxGapPx : cellGapPx);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, cellHeightPx, 1f);
                params.setMargins(0, 0, rightMargin, 0);
                cell.setLayoutParams(params);

                cell.setIncludeFontPadding(false);
                cell.setPadding(0, 0, 0, 0);
                cell.setBackgroundColor(ThemeManager.getCellBackgroundColor(theme));

                updateCellUI(i, j);

                final int r = i;
                final int c = j;
                cell.setOnClickListener(v -> onCellClicked(r, c));

                rowLayout.addView(cell);
            }
            container.addView(rowLayout);
        }
    }

    private void updateCellUI(int row, int col) {
        TextView cell = boardCells[row][col];
        if (cell == null) return;

        int theme = ThemeManager.getSelectedTheme(this);
        int index = row * 9 + col;
        char val = (index < currentBoardChars.length) ? currentBoardChars[index] : '0';

        cell.setIncludeFontPadding(false);
        cell.setPadding(0, 0, 0, 0);

        if (isGiven[row][col]) {
            cell.setLineSpacing(0f, 1.0f);
            cell.setText(String.valueOf(val));
            cell.setTextColor(ThemeManager.getGivenTextColor(theme));
            cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            cell.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
            cell.setGravity(Gravity.CENTER);
        } else if (val != '0') {
            cell.setLineSpacing(0f, 1.0f);
            cell.setText(String.valueOf(val));
            cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            cell.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
            cell.setGravity(Gravity.CENTER);

            if (solutionString != null && index < solutionString.length()) {
                char expectedChar = solutionString.charAt(index);
                if (val != expectedChar) {
                    cell.setTextColor(ThemeManager.getErrorTextColor(theme));
                } else {
                    cell.setTextColor(ThemeManager.getUserTextColor(theme));
                }
            } else {
                cell.setTextColor(ThemeManager.getUserTextColor(theme));
            }
        } else {
            String notes = cellNotes[row][col];
            if (notes != null && !notes.isEmpty()) {
                cell.setLineSpacing(0f, 0.85f);
                cell.setText(formatNoteGrid(notes));
                cell.setTextSize(TypedValue.COMPLEX_UNIT_PX, cellHeightPx > 0 ? cellHeightPx * 0.25f : 22f);
                cell.setTypeface(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.NORMAL);
                cell.setGravity(Gravity.CENTER);
                cell.setTextColor(ThemeManager.getNoteTextColor(theme));
            } else {
                cell.setLineSpacing(0f, 1.0f);
                cell.setText("");
                cell.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
                cell.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL);
                cell.setGravity(Gravity.CENTER);
            }
        }
    }

    private void initControls() {
        if (btnUndo != null) {
            btnUndo.setOnClickListener(v -> onUndoClicked());
        }
        if (btnClear != null) {
            btnClear.setOnClickListener(v -> onClearClicked());
        }
        if (btnNote != null) {
            btnNote.setOnClickListener(v -> onNoteToggleClicked());
        }
        if (btnHint != null) {
            btnHint.setOnClickListener(v -> onHintClicked());
        }

        LinearLayout numberPad = findViewById(R.id.layoutNumberPad);
        numberPad.removeAllViews();

        int btnHeightDp = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 52, getResources().getDisplayMetrics());

        for (int num = 1; num <= 9; num++) {
            final int digit = num;
            Button btn = new Button(this);
            digitButtons[num - 1] = btn;

            btn.setText(String.valueOf(digit));
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            btn.setPadding(0, 0, 0, 0);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, btnHeightDp, 1f);
            if (num < 9) {
                params.setMargins(0, 0, 4, 0);
            }
            btn.setLayoutParams(params);
            btn.setOnClickListener(v -> onDigitInput(digit));

            numberPad.addView(btn);
        }

        updateDigitButtonCounts();
        updateHintButtonUI();
    }

    private void onCellClicked(int row, int col) {
        selectedRow = row;
        selectedCol = col;
        highlightCells();
    }

    private void highlightCells() {
        int theme = ThemeManager.getSelectedTheme(this);
        int defaultBg = ThemeManager.getCellBackgroundColor(theme);
        int relatedBg = ThemeManager.getCellRelatedBackgroundColor(theme);
        int sameDigitBg = ThemeManager.getCellSameDigitBackgroundColor(theme);
        int conflictBg = ThemeManager.getCellConflictBackgroundColor(theme);
        int selectedBg = ThemeManager.getCellSelectedBackgroundColor(theme);
        int selectedConflictBg = ThemeManager.getCellSelectedConflictBackgroundColor(theme);

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                boardCells[i][j].setBackgroundColor(defaultBg);
            }
        }

        if (selectedRow >= 0 && selectedCol >= 0) {
            int boxStartRow = (selectedRow / 3) * 3;
            int boxStartCol = (selectedCol / 3) * 3;

            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 9; j++) {
                    boolean inRow = (i == selectedRow);
                    boolean inCol = (j == selectedCol);
                    boolean inBox = (i >= boxStartRow && i < boxStartRow + 3 && j >= boxStartCol && j < boxStartCol + 3);
                    if (inRow || inCol || inBox) {
                        boardCells[i][j].setBackgroundColor(relatedBg);
                    }
                }
            }

            char selectedVal = currentBoardChars[selectedRow * 9 + selectedCol];
            if (selectedVal != '0') {
                for (int i = 0; i < 9; i++) {
                    for (int j = 0; j < 9; j++) {
                        if (currentBoardChars[i * 9 + j] == selectedVal) {
                            boardCells[i][j].setBackgroundColor(sameDigitBg);
                        }
                    }
                }
            }
        }

        // Global conflict check: highlight all conflicting cells on board
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                char val = currentBoardChars[i * 9 + j];
                if (val != '0' && !isGiven[i][j]) {
                    if (isCellConflicting(i, j, val)) {
                        boardCells[i][j].setBackgroundColor(conflictBg);
                    }
                }
            }
        }

        if (selectedRow >= 0 && selectedCol >= 0) {
            char selVal = currentBoardChars[selectedRow * 9 + selectedCol];
            if (selVal != '0' && !isGiven[selectedRow][selectedCol] && isCellConflicting(selectedRow, selectedCol, selVal)) {
                boardCells[selectedRow][selectedCol].setBackgroundColor(selectedConflictBg);
            } else {
                boardCells[selectedRow][selectedCol].setBackgroundColor(selectedBg);
            }
        }
    }

    private boolean isCellConflicting(int row, int col, char val) {
        if (val < '1' || val > '9') return false;

        for (int c = 0; c < 9; c++) {
            if (c != col && currentBoardChars[row * 9 + c] == val) return true;
        }
        for (int r = 0; r < 9; r++) {
            if (r != row && currentBoardChars[r * 9 + col] == val) return true;
        }
        int bStartR = (row / 3) * 3;
        int bStartC = (col / 3) * 3;
        for (int r = bStartR; r < bStartR + 3; r++) {
            for (int c = bStartC; c < bStartC + 3; c++) {
                if ((r != row || c != col) && currentBoardChars[r * 9 + c] == val) return true;
            }
        }
        return false;
    }

    private void onDigitInput(int digit) {
        if (selectedRow < 0 || selectedCol < 0 || isGiven[selectedRow][selectedCol]) {
            return;
        }

        int boardIndex = selectedRow * 9 + selectedCol;
        String prevValueStr = String.valueOf(currentBoardChars[boardIndex]);
        String prevNotesStr = cellNotes[selectedRow][selectedCol];

        undoStack.push(new Undo(selectedRow, selectedCol, prevValueStr, prevNotesStr));

        if (isGlobalNoteActive) {
            currentBoardChars[boardIndex] = '0';
            String existing = cellNotes[selectedRow][selectedCol];
            if (existing == null) existing = "";

            String digitStr = String.valueOf(digit);
            if (existing.contains(digitStr)) {
                existing = existing.replace(digitStr, "");
            } else {
                existing = sortNotes(existing + digitStr);
            }
            cellNotes[selectedRow][selectedCol] = existing;
            updateCellUI(selectedRow, selectedCol);
        } else {
            cellNotes[selectedRow][selectedCol] = "";
            char inputChar = Character.forDigit(digit, 10);
            currentBoardChars[boardIndex] = inputChar;

            updateCellUI(selectedRow, selectedCol);

            if (solutionString != null && solutionString.length() == 81) {
                char expectedChar = solutionString.charAt(boardIndex);
                if (inputChar != expectedChar) {
                    mistakesCount++;
                    updateMistakesUI();

                    if (mistakesCount >= MAX_MISTAKES) {
                        saveProgressAndCheckWin();
                        showGameOverDialog();
                        return;
                    }
                } else {
                    removeNoteFromRelated(selectedRow, selectedCol, digit);
                }
            }
        }

        updateDigitButtonCounts();
        highlightCells();
        saveProgressAndCheckWin();
    }

    private String sortNotes(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        char[] chars = raw.toCharArray();
        Arrays.sort(chars);
        StringBuilder sb = new StringBuilder();
        char prev = 0;
        for (char ch : chars) {
            if (ch >= '1' && ch <= '9' && ch != prev) {
                sb.append(ch);
                prev = ch;
            }
        }
        return sb.toString();
    }

    private void removeNoteFromRelated(int row, int col, int digit) {
        String digitStr = String.valueOf(digit);
        int bStartR = (row / 3) * 3;
        int bStartC = (col / 3) * 3;

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                boolean inRow = (i == row);
                boolean inCol = (j == col);
                boolean inBox = (i >= bStartR && i < bStartR + 3 && j >= bStartC && j < bStartC + 3);
                if (inRow || inCol || inBox) {
                    String notes = cellNotes[i][j];
                    if (notes != null && notes.contains(digitStr)) {
                        cellNotes[i][j] = notes.replace(digitStr, "");
                        updateCellUI(i, j);
                    }
                }
            }
        }
    }

    private void onClearClicked() {
        if (selectedRow < 0 || selectedCol < 0 || isGiven[selectedRow][selectedCol]) {
            return;
        }

        int boardIndex = selectedRow * 9 + selectedCol;
        String prevValueStr = String.valueOf(currentBoardChars[boardIndex]);
        String prevNotesStr = cellNotes[selectedRow][selectedCol];

        undoStack.push(new Undo(selectedRow, selectedCol, prevValueStr, prevNotesStr));

        currentBoardChars[boardIndex] = '0';
        cellNotes[selectedRow][selectedCol] = "";

        updateCellUI(selectedRow, selectedCol);
        updateDigitButtonCounts();
        highlightCells();
        saveProgressAndCheckWin();
    }

    private void onNoteToggleClicked() {
        isGlobalNoteActive = !isGlobalNoteActive;
        int theme = ThemeManager.getSelectedTheme(this);
        if (isGlobalNoteActive) {
            btnNote.setBackground(ThemeManager.createRoundedDrawable(this, ThemeManager.getPrimaryColor(theme), ThemeManager.getPrimaryColor(theme), 1, 8));
            btnNote.setTextColor(Color.WHITE);
            Toast.makeText(this, R.string.note_mode_enabled, Toast.LENGTH_SHORT).show();
        } else {
            btnNote.setBackground(ThemeManager.createRoundedDrawable(this, ThemeManager.getActionBtnBackgroundColor(theme), ThemeManager.getCardBorderColor(theme), 1, 8));
            btnNote.setTextColor(ThemeManager.getActionBtnTextColor(theme));
            Toast.makeText(this, R.string.note_mode_disabled, Toast.LENGTH_SHORT).show();
        }
    }

    private void onUndoClicked() {
        if (undoStack.isEmpty()) {
            Toast.makeText(this, R.string.no_undo, Toast.LENGTH_SHORT).show();
            return;
        }

        Undo lastMove = undoStack.pop();
        int r = lastMove.getRow();
        int c = lastMove.getCol();
        int idx = r * 9 + c;

        char restoredChar = (lastMove.getValue() != null && !lastMove.getValue().isEmpty())
                ? lastMove.getValue().charAt(0) : '0';
        currentBoardChars[idx] = restoredChar;
        cellNotes[r][c] = (lastMove.getNotes() != null) ? lastMove.getNotes() : "";

        updateCellUI(r, c);

        selectedRow = r;
        selectedCol = c;
        updateDigitButtonCounts();
        highlightCells();
        saveProgressAndCheckWin();
    }

    private void onHintClicked() {
        if (remainingHints <= 0) {
            Toast.makeText(this, R.string.no_hint_left, Toast.LENGTH_SHORT).show();
            return;
        }
        if (solutionString == null || solutionString.length() != 81) {
            return;
        }

        int targetRow = -1;
        int targetCol = -1;

        if (selectedRow >= 0 && selectedCol >= 0 && !isGiven[selectedRow][selectedCol]) {
            int idx = selectedRow * 9 + selectedCol;
            if (currentBoardChars[idx] != solutionString.charAt(idx)) {
                targetRow = selectedRow;
                targetCol = selectedCol;
            }
        }

        if (targetRow == -1) {
            for (int i = 0; i < 9; i++) {
                for (int j = 0; j < 9; j++) {
                    if (!isGiven[i][j]) {
                        int idx = i * 9 + j;
                        if (currentBoardChars[idx] != solutionString.charAt(idx)) {
                            targetRow = i;
                            targetCol = j;
                            break;
                        }
                    }
                }
                if (targetRow != -1) break;
            }
        }

        if (targetRow == -1) {
            Toast.makeText(this, R.string.no_hint_left, Toast.LENGTH_SHORT).show();
            return;
        }

        remainingHints--;
        updateHintButtonUI();

        int idx = targetRow * 9 + targetCol;
        char correctChar = solutionString.charAt(idx);

        String prevValueStr = String.valueOf(currentBoardChars[idx]);
        String prevNotesStr = cellNotes[targetRow][targetCol];
        undoStack.push(new Undo(targetRow, targetCol, prevValueStr, prevNotesStr));

        currentBoardChars[idx] = correctChar;
        cellNotes[targetRow][targetCol] = "";

        updateCellUI(targetRow, targetCol);

        selectedRow = targetRow;
        selectedCol = targetCol;

        removeNoteFromRelated(targetRow, targetCol, Character.getNumericValue(correctChar));
        updateDigitButtonCounts();
        highlightCells();
        saveProgressAndCheckWin();
    }

    private void updateHintButtonUI() {
        if (btnHint != null) {
            int theme = ThemeManager.getSelectedTheme(this);
            btnHint.setText(getString(R.string.btn_hint) + " (" + remainingHints + ")");
            if (remainingHints <= 0) {
                btnHint.setEnabled(false);
                btnHint.setTextColor(ThemeManager.getCompletedNumBtnTextColor(theme));
                btnHint.setBackground(ThemeManager.createRoundedDrawable(this, ThemeManager.getCompletedNumBtnBgColor(theme), ThemeManager.getCardBorderColor(theme), 1, 8));
            } else {
                btnHint.setEnabled(true);
                btnHint.setTextColor(ThemeManager.getActionBtnTextColor(theme));
                btnHint.setBackground(ThemeManager.createRoundedDrawable(this, ThemeManager.getActionBtnBackgroundColor(theme), ThemeManager.getCardBorderColor(theme), 1, 8));
            }
        }
    }

    private void updateDigitButtonCounts() {
        int[] counts = new int[10];
        for (int i = 0; i < 81; i++) {
            char ch = currentBoardChars[i];
            if (ch >= '1' && ch <= '9') {
                if (solutionString != null && i < solutionString.length() && ch == solutionString.charAt(i)) {
                    counts[ch - '0']++;
                }
            }
        }

        int theme = ThemeManager.getSelectedTheme(this);
        for (int num = 1; num <= 9; num++) {
            Button btn = digitButtons[num - 1];
            if (btn == null) continue;

            if (counts[num] >= 9) {
                btn.setEnabled(false);
                btn.setTextColor(ThemeManager.getCompletedNumBtnTextColor(theme));
                btn.setBackground(ThemeManager.createRoundedDrawable(this, ThemeManager.getCompletedNumBtnBgColor(theme), ThemeManager.getCardBorderColor(theme), 1, 8));
            } else {
                btn.setEnabled(true);
                btn.setTextColor(ThemeManager.getUserTextColor(theme));
                btn.setBackground(ThemeManager.createRoundedDrawable(this, ThemeManager.getActionBtnBackgroundColor(theme), ThemeManager.getPrimaryColor(theme), 1, 8));
            }
        }
    }

    private void updateMistakesUI() {
        if (tvMistakes != null) {
            tvMistakes.setText(getString(R.string.mistakes_format, mistakesCount));
        }
    }

    private void startTimer() {
        isTimerRunning = true;
        timerHandler.postDelayed(timerRunnable, 1000);
    }

    private void stopTimer() {
        isTimerRunning = false;
        timerHandler.removeCallbacks(timerRunnable);
    }

    private void updateTimerUI() {
        if (tvTimer != null) {
            long minutes = secondsElapsed / 60;
            long seconds = secondsElapsed % 60;
            tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
        }
    }

    private void saveProgressAndCheckWin() {
        String puzzleSolving = new String(currentBoardChars);
        boolean isFinished = isSolvedCorrectly(puzzleSolving);
        String puzzleNotes = encodeNotes();

        if (sudoku != null) {
            databaseHelper.updatePuzzleProgress(sudoku.getId(), puzzleSolving, isFinished, puzzleNotes, mistakesCount, secondsElapsed);
        }

        if (isFinished) {
            stopTimer();
            showWinDialog();
        }
    }

    private boolean isSolvedCorrectly(String boardStr) {
        if (boardStr == null || boardStr.length() != 81 || boardStr.contains("0")) {
            return false;
        }

        for (int i = 0; i < 9; i++) {
            boolean[] rowCheck = new boolean[9];
            boolean[] colCheck = new boolean[9];
            boolean[] boxCheck = new boolean[9];

            for (int j = 0; j < 9; j++) {
                char rVal = boardStr.charAt(i * 9 + j);
                if (rVal < '1' || rVal > '9' || rowCheck[rVal - '1']) return false;
                rowCheck[rVal - '1'] = true;

                char cVal = boardStr.charAt(j * 9 + i);
                if (cVal < '1' || cVal > '9' || colCheck[cVal - '1']) return false;
                colCheck[cVal - '1'] = true;

                int boxRow = (i / 3) * 3 + (j / 3);
                int boxCol = (i % 3) * 3 + (j % 3);
                char bVal = boardStr.charAt(boxRow * 9 + boxCol);
                if (bVal < '1' || bVal > '9' || boxCheck[bVal - '1']) return false;
                boxCheck[bVal - '1'] = true;
            }
        }
        return true;
    }

    private void showGameOverDialog() {
        stopTimer();
        new AlertDialog.Builder(this)
                .setTitle(R.string.game_over_title)
                .setMessage(R.string.game_over_message)
                .setCancelable(false)
                .setNegativeButton(R.string.homepage, (dialog, which) -> {
                    Intent intent = new Intent(PlayActivity.this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                })
                .setPositiveButton(R.string.retry, (dialog, which) -> {
                    mistakesCount = 0;
                    updateMistakesUI();
                    secondsElapsed = 0;
                    updateTimerUI();
                    remainingHints = 3;
                    updateHintButtonUI();
                    undoStack.clear();
                    clearNotes();

                    if (sudoku != null) {
                        String unsolved = sudoku.getPuzzleUnsolved();
                        currentBoardChars = unsolved.toCharArray();
                        databaseHelper.updatePuzzleProgress(sudoku.getId(), unsolved, false, "", 0, 0);
                    }
                    buildBoardUI();
                    updateDigitButtonCounts();
                    startTimer();
                })
                .show();
    }

    private void showWinDialog() {
        int maxLevelId = databaseHelper.getMaxLevelId(difficultyId);
        if (levelId >= maxLevelId) {
            com.celilreha.sudoku.Helper.ProgressionHelper.clearLastPlayed(this);
        } else {
            com.celilreha.sudoku.Helper.ProgressionHelper.saveLastPlayed(this, 0, levelId + 1, difficultyId);
        }

        long minutes = secondsElapsed / 60;
        long seconds = secondsElapsed % 60;
        String timeStr = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);

        int stars = (mistakesCount == 0) ? 3 : ((mistakesCount == 1) ? 2 : 1);
        int baseReward = (stars == 3) ? 50 : ((stars == 2) ? 35 : 20);
        CoinManager.addCoins(this, baseReward);

        String starStr = (stars == 3) ? "⭐⭐⭐" : ((stars == 2) ? "⭐⭐" : "⭐");
        String message = "🎉 Tebrikler! Seviye Tamamlandı!\n\n" +
                "⏱️ Süre: " + timeStr + "\n" +
                "❌ Hatalar: " + mistakesCount + "\n" +
                "⭐ Derece: " + starStr + "\n" +
                "🪙 Kazanılan Jeton: +" + baseReward + " (Toplam: " + CoinManager.getCoins(this) + " 🪙)";

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle("Seviye Geçildi! 🏆")
                .setMessage(message)
                .setCancelable(false)
                .setNegativeButton(R.string.homepage, (dialog, which) -> {
                    Intent intent = new Intent(PlayActivity.this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                });

        if (AdManager.ADS_ENABLED) {
            builder.setNeutralButton("🎬 2x Jeton (+" + baseReward + " 🪙)", (dialog, which) -> {
                AdManager.showRewardedAd(this, () -> {
                    CoinManager.addCoins(this, baseReward);
                    Toast.makeText(this, "🎬 Reklam İzlendi! Bonus +" + baseReward + " Jeton Kazanıldı! 🪙", Toast.LENGTH_LONG).show();
                    showWinDialogAfterAd(maxLevelId);
                });
            });
        }

        if (levelId >= maxLevelId) {
            builder.setPositiveButton(R.string.all_puzzles_finished, (dialog, which) -> finish());
        } else {
            builder.setPositiveButton(R.string.next_puzzle, (dialog, which) -> {
                AdManager.showInterstitialAd(PlayActivity.this, () -> {
                    Global global = (Global) getApplication();
                    global.setNextEnable(true);
                    global.setLevelId(levelId + 1);

                    Intent intent = new Intent(PlayActivity.this, PlayActivity.class);
                    intent.putExtra("level_id", levelId + 1);
                    intent.putExtra("difficulty_id", difficultyId);
                    startActivity(intent);
                    finish();
                });
            });
        }

        builder.show();
    }

    private void showWinDialogAfterAd(int maxLevelId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle("Ödül İkiye Katlandı! 🪙✨")
                .setMessage("Tebrikler! Toplam Jetonunuz: " + CoinManager.getCoins(this) + " 🪙")
                .setCancelable(false)
                .setNegativeButton(R.string.homepage, (dialog, which) -> {
                    Intent intent = new Intent(PlayActivity.this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                });

        if (levelId >= maxLevelId) {
            builder.setPositiveButton(R.string.all_puzzles_finished, (dialog, which) -> finish());
        } else {
            builder.setPositiveButton(R.string.next_puzzle, (dialog, which) -> {
                AdManager.showInterstitialAd(PlayActivity.this, () -> {
                    Global global = (Global) getApplication();
                    global.setNextEnable(true);
                    global.setLevelId(levelId + 1);

                    Intent intent = new Intent(PlayActivity.this, PlayActivity.class);
                    intent.putExtra("level_id", levelId + 1);
                    intent.putExtra("difficulty_id", difficultyId);
                    startActivity(intent);
                    finish();
                });
            });
        }

        builder.show();
    }

    @Override
    protected void onPause() {
        stopTimer();
        saveProgressAndCheckWin();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        stopTimer();
        super.onDestroy();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
