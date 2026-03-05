package com.example.test_task.service;

import com.example.test_task.dto.ArticleRequest;
import com.example.test_task.dto.ArticleResponse;
import com.example.test_task.dto.StatisticsResponse;
import com.example.test_task.entity.Article;
import com.example.test_task.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleRepository articleRepository;

    @Transactional
    public ArticleResponse createArticle(ArticleRequest request) {
        Article article = new Article(
                request.getTitle(),
                request.getAuthor(),
                request.getContent(),
                request.getPublicationDate()
        );

        Article savedArticle = articleRepository.save(article);
        return mapToResponse(savedArticle);
    }

    public Page<ArticleResponse> getArticles(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return articleRepository.findAllByOrderByPublicationDateDesc(pageable)
                .map(this::mapToResponse);
    }

    public StatisticsResponse getStatistics() {
        OffsetDateTime sevenDaysAgo = OffsetDateTime.now().minusDays(7);
        long count = articleRepository.countArticlesPublishedAfter(sevenDaysAgo);
        return new StatisticsResponse(count);
    }

    private ArticleResponse mapToResponse(Article article) {
        ArticleResponse response = new ArticleResponse();
        response.setId(article.getId());
        response.setTitle(article.getTitle());
        response.setAuthor(article.getAuthor());
        response.setContent(article.getContent());
        response.setPublicationDate(article.getPublicationDate());
        return response;
    }
}
