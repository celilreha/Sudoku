package com.celilreha.sudoku.Model;

import java.io.Serializable;

public class Difficulty implements Serializable {
    private int id;
    private int count;
    private String name;
    private int status;
    private int earnedStars;

    public Difficulty(int id, int count, String name, int status) {
        this.id = id;
        this.count = count;
        this.name = name;
        this.status = status;
    }

    public Difficulty(int id, int count, String name, int status, int earnedStars) {
        this.id = id;
        this.count = count;
        this.name = name;
        this.status = status;
        this.earnedStars = earnedStars;
    }

    public Difficulty() {
    }

    public int getEarnedStars() {
        return earnedStars;
    }

    public void setEarnedStars(int earnedStars) {
        this.earnedStars = earnedStars;
    }

    public int getMaxStars() {
        return count * 3;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
