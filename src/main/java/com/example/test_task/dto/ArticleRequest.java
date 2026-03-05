package com.example.test_task.dto;

import com.fasterxml.jackson.annotation.JsonFilter;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Data
public class ArticleRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "The title must not exceed 100 characters")
    private String title;

    @NotBlank(message = "Author required")
    private String author;

    @NotBlank(message = "Contents required")
    private String content;

    @NotNull(message = "Publication date is required")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
    private OffsetDateTime publicationDate;
}
