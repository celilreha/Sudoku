package com.celilreha.sudoku.Model;

public class Undo {
    private int row;
    private int col;
    private String value;
    private String notes;

    public Undo() {
    }

    public Undo(int row, int col, String value, String notes) {
        this.row = row;
        this.col = col;
        this.value = value;
        this.notes = notes;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getCol() {
        return col;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
