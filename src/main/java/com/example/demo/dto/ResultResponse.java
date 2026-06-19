package com.example.demo.dto;

public class ResultResponse {

    private int rank;
    private String name;
    private int score;

    public ResultResponse(int rank,
                          String name,
                          int score) {
        this.rank = rank;
        this.name = name;
        this.score = score;
    }

    public int getRank() {
        return rank;
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }
}