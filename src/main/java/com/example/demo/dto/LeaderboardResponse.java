package com.example.demo.dto;

public class LeaderboardResponse {

    private Long userId;
    private String name;
    private Integer score;

    public LeaderboardResponse(
            Long userId,
            String name,
            Integer score) {

        this.userId = userId;
        this.name = name;
        this.score = score;
    }

    public Long getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public Integer getScore() {
        return score;
    }
}