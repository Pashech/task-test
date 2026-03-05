package com.example.test_task.dto;

import lombok.Data;

@Data
public class StatisticsResponse {

    private long articlesLastSevenDays;
    private String period;

    public StatisticsResponse(long articlesLastSevenDays) {
        this.articlesLastSevenDays = articlesLastSevenDays;
        this.period = "последние 7 дней";
    }
}
