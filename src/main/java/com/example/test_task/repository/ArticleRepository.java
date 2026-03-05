package com.example.test_task.repository;

import com.example.test_task.entity.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    Page<Article> findAllByOrderByPublicationDateDesc(Pageable pageable);

    @Query("SELECT COUNT(a) FROM Article a WHERE a.publicationDate >= :startDate")
    long countArticlesPublishedAfter(@Param("startDate") OffsetDateTime startDate);
}
