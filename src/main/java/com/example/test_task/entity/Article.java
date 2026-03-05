package com.example.test_task.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Entity
@Table(name = "articles")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "The title must not exceed 100 characters")
    @Column(nullable = false)
    private String title;

    @NotBlank(message = "Author required")
    @Column(nullable = false)
    private String author;

    @NotBlank(message = "Contents required")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private OffsetDateTime publicationDate;

    public Article(String title, String author, String content, OffsetDateTime publicationDate) {
        this.title = title;
        this.author = author;
        this.content = content;
        this.publicationDate = publicationDate;
    }
}
