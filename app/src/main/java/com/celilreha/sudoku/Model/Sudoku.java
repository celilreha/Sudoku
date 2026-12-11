package com.celilreha.sudoku.Model;

public class Sudoku {
    private int id;
    private String knownIds;
    private String puzzleUnsolved;
    private String puzzleSolving;
    private boolean isFinished;
    private String puzzleNotes;
    private int mistakesCount;
    private long secondsElapsed;

    public Sudoku() {
    }

    public Sudoku(int id, String puzzleUnsolved, String puzzleSolving, boolean isFinished) {
        this.id = id;
        this.puzzleUnsolved = puzzleUnsolved;
        this.puzzleSolving = puzzleSolving;
        this.isFinished = isFinished;
    }

    public Sudoku(int id, String puzzleUnsolved, String puzzleSolving, boolean isFinished, String puzzleNotes, int mistakesCount, long secondsElapsed) {
        this.id = id;
        this.puzzleUnsolved = puzzleUnsolved;
        this.puzzleSolving = puzzleSolving;
        this.isFinished = isFinished;
        this.puzzleNotes = puzzleNotes;
        this.mistakesCount = mistakesCount;
        this.secondsElapsed = secondsElapsed;
    }

    public boolean isFinished() {
        return isFinished;
    }

    public void setFinished(boolean finished) {
        isFinished = finished;
    }

    public String getPuzzleNotes() {
        return puzzleNotes;
    }

    public void setPuzzleNotes(String puzzleNotes) {
        this.puzzleNotes = puzzleNotes;
    }

    public int getMistakesCount() {
        return mistakesCount;
    }

    public void setMistakesCount(int mistakesCount) {
        this.mistakesCount = mistakesCount;
    }

    public long getSecondsElapsed() {
        return secondsElapsed;
    }

    public void setSecondsElapsed(long secondsElapsed) {
        this.secondsElapsed = secondsElapsed;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKnownIds() {
        return knownIds;
    }

    public void setKnownIds(String knownIds) {
        this.knownIds = knownIds;
    }

    public String getPuzzleUnsolved() {
        return puzzleUnsolved;
    }

    public void setPuzzleUnsolved(String puzzleUnsolved) {
        this.puzzleUnsolved = puzzleUnsolved;
    }

    public String getPuzzleSolving() {
        return puzzleSolving;
    }

    public void setPuzzleSolving(String puzzleSolving) {
        this.puzzleSolving = puzzleSolving;
    }
}
