package com.celilreha.sudoku.Helper;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.celilreha.sudoku.Model.Difficulty;
import com.celilreha.sudoku.Model.Level;
import com.celilreha.sudoku.Model.Sudoku;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String TAG = "DatabaseHelper";
    private static final String DB_NAME = "sudoku.db";
    private static final int DATABASE_VERSION = 3;

    private static DatabaseHelper instance;
    private final Context appContext;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DATABASE_VERSION);
        this.appContext = context.getApplicationContext();
        ensureDatabaseExists();
    }

    private void ensureDatabaseExists() {
        File dbFile = appContext.getDatabasePath(DB_NAME);
        SharedPreferences prefs = appContext.getSharedPreferences("sudoku_prefs", Context.MODE_PRIVATE);
        int savedVersion = prefs.getInt("db_version", 0);

        if (!dbFile.exists() || savedVersion < DATABASE_VERSION) {
            File parentDir = dbFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            close();
            SQLiteDatabase.deleteDatabase(dbFile);
            try {
                copyDatabase(dbFile);
                prefs.edit().putInt("db_version", DATABASE_VERSION).apply();
                Log.d(TAG, "Database copied successfully from assets to version " + DATABASE_VERSION);
            } catch (IOException e) {
                Log.e(TAG, "Error copying database from assets", e);
            }
        }

        try {
            SQLiteDatabase db = getWritableDatabase();
            ensureColumnsExist(db);
        } catch (Exception e) {
            Log.e(TAG, "Error ensuring database columns exist", e);
        }
    }

    private void ensureColumnsExist(SQLiteDatabase db) {
        try {
            db.execSQL("ALTER TABLE Puzzle ADD COLUMN puzzle_notes TEXT;");
        } catch (Exception ignored) {
        }
        try {
            db.execSQL("ALTER TABLE Puzzle ADD COLUMN mistakes_count INTEGER DEFAULT 0;");
        } catch (Exception ignored) {
        }
        try {
            db.execSQL("ALTER TABLE Puzzle ADD COLUMN seconds_elapsed INTEGER DEFAULT 0;");
        } catch (Exception ignored) {
        }
        try {
            db.execSQL("ALTER TABLE Puzzle ADD COLUMN stars INTEGER DEFAULT 0;");
        } catch (Exception ignored) {
        }
    }

    private void copyDatabase(File destination) throws IOException {
        try (InputStream inputStream = appContext.getAssets().open(DB_NAME);
             OutputStream outputStream = new FileOutputStream(destination)) {
            byte[] buffer = new byte[4096];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.flush();
        }
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        ensureColumnsExist(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        ensureColumnsExist(db);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        ensureColumnsExist(db);
    }

    public ArrayList<Difficulty> getAllDifficulties() {
        ArrayList<Difficulty> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT d.id, d.name, COUNT(p.id) AS total_count, " +
                "SUM(CASE WHEN p.is_finished = 1 THEN 1 ELSE 0 END) AS finished_count, " +
                "SUM(CASE WHEN p.is_finished = 1 THEN COALESCE(p.stars, 0) ELSE 0 END) AS earned_stars " +
                "FROM Difficulty d " +
                "LEFT JOIN Puzzle p ON d.id = p.difficulty_id " +
                "GROUP BY d.id, d.name ORDER BY d.id ASC";

        try (Cursor cursor = db.rawQuery(query, null)) {
            int idIndex = cursor.getColumnIndexOrThrow("id");
            int nameIndex = cursor.getColumnIndexOrThrow("name");
            int totalIndex = cursor.getColumnIndexOrThrow("total_count");
            int finishedIndex = cursor.getColumnIndexOrThrow("finished_count");
            int starsIndex = cursor.getColumnIndex("earned_stars");

            while (cursor.moveToNext()) {
                int id = cursor.getInt(idIndex);
                String name = cursor.getString(nameIndex);
                int totalCount = cursor.getInt(totalIndex);
                int finishedCount = cursor.getInt(finishedIndex);
                int earnedStars = (starsIndex != -1 && !cursor.isNull(starsIndex)) ? cursor.getInt(starsIndex) : 0;
                list.add(new Difficulty(id, totalCount, name, finishedCount, earnedStars));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error fetching difficulties", e);
        }
        return list;
    }

    public Difficulty getDifficultyById(int difficultyId) {
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT d.id, d.name, COUNT(p.id) AS total_count, " +
                "SUM(CASE WHEN p.is_finished = 1 THEN 1 ELSE 0 END) AS finished_count, " +
                "SUM(CASE WHEN p.is_finished = 1 THEN COALESCE(p.stars, 0) ELSE 0 END) AS earned_stars " +
                "FROM Difficulty d " +
                "LEFT JOIN Puzzle p ON d.id = p.difficulty_id " +
                "WHERE d.id = ? " +
                "GROUP BY d.id, d.name";

        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(difficultyId)})) {
            if (cursor.moveToFirst()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                int totalCount = cursor.getInt(cursor.getColumnIndexOrThrow("total_count"));
                int finishedCount = cursor.getInt(cursor.getColumnIndexOrThrow("finished_count"));
                int starsIndex = cursor.getColumnIndex("earned_stars");
                int earnedStars = (starsIndex != -1 && !cursor.isNull(starsIndex)) ? cursor.getInt(starsIndex) : 0;
                return new Difficulty(id, totalCount, name, finishedCount, earnedStars);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error fetching difficulty by id", e);
        }
        return null;
    }

    public int getTotalEarnedStars() {
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT SUM(stars) FROM Puzzle WHERE is_finished = 1";
        try (Cursor cursor = db.rawQuery(query, null)) {
            if (cursor.moveToFirst() && !cursor.isNull(0)) {
                return cursor.getInt(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error fetching total stars", e);
        }
        return 0;
    }

    public int getTotalCompletedPuzzles() {
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT COUNT(*) FROM Puzzle WHERE is_finished = 1";
        try (Cursor cursor = db.rawQuery(query, null)) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error fetching completed puzzles count", e);
        }
        return 0;
    }

    public static String getLocalizedDifficultyName(Context context, int difficultyId) {
        switch (difficultyId) {
            case 1:
                return context.getString(com.celilreha.sudoku.R.string.diff_1);
            case 2:
                return context.getString(com.celilreha.sudoku.R.string.diff_2);
            case 3:
                return context.getString(com.celilreha.sudoku.R.string.diff_3);
            case 4:
                return context.getString(com.celilreha.sudoku.R.string.diff_4);
            case 5:
                return context.getString(com.celilreha.sudoku.R.string.diff_5);
            default:
                return "";
        }
    }

    public String getDifficultyName(int difficultyId) {
        return getLocalizedDifficultyName(appContext, difficultyId);
    }

    public String getDifficultyName(Context context, int difficultyId) {
        return getLocalizedDifficultyName(context, difficultyId);
    }

    public ArrayList<Level> getLevelsForDifficulty(int difficultyId) {
        ArrayList<Level> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT id, level_id, is_finished, puzzle_unsolved, puzzle_solving, stars " +
                "FROM Puzzle WHERE difficulty_id = ? ORDER BY level_id ASC";

        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(difficultyId)})) {
            int idIndex = cursor.getColumnIndexOrThrow("id");
            int levelIdIndex = cursor.getColumnIndexOrThrow("level_id");
            int finishedIndex = cursor.getColumnIndexOrThrow("is_finished");
            int unsolvedIndex = cursor.getColumnIndexOrThrow("puzzle_unsolved");
            int solvingIndex = cursor.getColumnIndexOrThrow("puzzle_solving");
            int starsIndex = cursor.getColumnIndex("stars");

            boolean previousFinished = true;

            while (cursor.moveToNext()) {
                int puzzleId = cursor.getInt(idIndex);
                int levelId = cursor.getInt(levelIdIndex);
                boolean isFinished = cursor.getInt(finishedIndex) == 1;
                String puzzleUnsolved = cursor.getString(unsolvedIndex);
                String puzzleSolving = cursor.getString(solvingIndex);
                int stars = (starsIndex != -1 && !cursor.isNull(starsIndex)) ? cursor.getInt(starsIndex) : 0;

                boolean isUnlocked = (levelId == 1) || previousFinished;
                previousFinished = isFinished;

                int unsolvedBlanks = 0;
                int remainingBlanks = 0;
                int length = Math.min(puzzleUnsolved.length(), puzzleSolving.length());
                for (int i = 0; i < length; i++) {
                    if (puzzleUnsolved.charAt(i) == '0') {
                        unsolvedBlanks++;
                    }
                    if (puzzleSolving.charAt(i) == '0') {
                        remainingBlanks++;
                    }
                }
                int filledBlanks = unsolvedBlanks - remainingBlanks;
                list.add(new Level(levelId, puzzleId, filledBlanks, unsolvedBlanks, isFinished, isUnlocked, stars));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error fetching levels", e);
        }
        return list;
    }

    public Sudoku getPuzzleById(int puzzleId) {
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT id, level_id, puzzle_unsolved, puzzle_solving, is_finished, puzzle_notes, mistakes_count, seconds_elapsed FROM Puzzle WHERE id = ?";
        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(puzzleId)})) {
            if (cursor.moveToFirst()) {
                return parseSudokuCursor(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error fetching puzzle by id", e);
        }
        return null;
    }

    public Sudoku getPuzzleByLevelAndDifficulty(int levelId, int difficultyId) {
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT id, level_id, puzzle_unsolved, puzzle_solving, is_finished, puzzle_notes, mistakes_count, seconds_elapsed FROM Puzzle WHERE level_id = ? AND difficulty_id = ?";
        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(levelId), String.valueOf(difficultyId)})) {
            if (cursor.moveToFirst()) {
                return parseSudokuCursor(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error fetching puzzle by level and difficulty", e);
        }
        return null;
    }

    private Sudoku parseSudokuCursor(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
        String puzzleUnsolved = cursor.getString(cursor.getColumnIndexOrThrow("puzzle_unsolved"));
        String puzzleSolving = cursor.getString(cursor.getColumnIndexOrThrow("puzzle_solving"));
        boolean isFinished = cursor.getInt(cursor.getColumnIndexOrThrow("is_finished")) == 1;

        int notesIndex = cursor.getColumnIndex("puzzle_notes");
        String puzzleNotes = (notesIndex != -1 && !cursor.isNull(notesIndex)) ? cursor.getString(notesIndex) : "";

        int mistakesIndex = cursor.getColumnIndex("mistakes_count");
        int mistakesCount = (mistakesIndex != -1 && !cursor.isNull(mistakesIndex)) ? cursor.getInt(mistakesIndex) : 0;

        int secondsIndex = cursor.getColumnIndex("seconds_elapsed");
        long secondsElapsed = (secondsIndex != -1 && !cursor.isNull(secondsIndex)) ? cursor.getLong(secondsIndex) : 0;

        Sudoku sudoku = new Sudoku(id, puzzleUnsolved, puzzleSolving, isFinished, puzzleNotes, mistakesCount, secondsElapsed);
        char[] arr = new char[puzzleUnsolved.length()];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = (puzzleUnsolved.charAt(i) == '0') ? '0' : '1';
        }
        sudoku.setKnownIds(new String(arr));
        return sudoku;
    }

    public void updatePuzzleProgress(int puzzleId, String puzzleSolving, boolean isFinished, String puzzleNotes, int mistakesCount, long secondsElapsed) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("puzzle_solving", puzzleSolving);
        cv.put("is_finished", isFinished ? 1 : 0);
        cv.put("puzzle_notes", puzzleNotes);
        cv.put("mistakes_count", mistakesCount);
        cv.put("seconds_elapsed", secondsElapsed);
        if (isFinished) {
            int stars = (mistakesCount == 0) ? 3 : ((mistakesCount == 1) ? 2 : 1);
            cv.put("stars", stars);
        }
        db.update("Puzzle", cv, "id = ?", new String[]{String.valueOf(puzzleId)});
    }

    public void updatePuzzleProgress(int puzzleId, String puzzleSolving, boolean isFinished) {
        updatePuzzleProgress(puzzleId, puzzleSolving, isFinished, "", 0, 0);
    }

    public int getMaxLevelId(int difficultyId) {
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT MAX(level_id) FROM Puzzle WHERE difficulty_id = ?";
        try (Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(difficultyId)})) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error fetching max level id", e);
        }
        return 0;
    }
}
