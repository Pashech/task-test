package com.example.test_task.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Data
public class ArticleResponse {

    private Long id;
    private String title;
    private String author;
    private String content;
    private OffsetDateTime publicationDate;
}
