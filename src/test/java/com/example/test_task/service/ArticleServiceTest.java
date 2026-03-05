package com.example.test_task.service;

import static org.junit.jupiter.api.Assertions.*;

import com.example.test_task.dto.ArticleRequest;
import com.example.test_task.dto.ArticleResponse;
import com.example.test_task.dto.StatisticsResponse;
import com.example.test_task.entity.Article;
import com.example.test_task.repository.ArticleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    @Mock
    private ArticleRepository articleRepository;

    @InjectMocks
    private ArticleService articleService;

    private ArticleRequest articleRequest;
    private Article article;
    private OffsetDateTime testDate;

    @BeforeEach
    void setUp() {
        testDate = OffsetDateTime.now(ZoneOffset.ofHours(3));

        articleRequest = new ArticleRequest();
        articleRequest.setTitle("Тестовая статья");
        articleRequest.setAuthor("Иван Иванов");
        articleRequest.setContent("Содержание тестовой статьи");
        articleRequest.setPublicationDate(testDate);

        article = new Article(
                "Тестовая статья",
                "Иван Иванов",
                "Содержание тестовой статьи",
                testDate
        );
        article.setId(1L);
    }

    @Test
    void createArticle_ShouldReturnArticleResponse() {
        // Arrange
        when(articleRepository.save(any(Article.class))).thenReturn(article);

        // Act
        ArticleResponse response = articleService.createArticle(articleRequest);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo("Тестовая статья");
        assertThat(response.getAuthor()).isEqualTo("Иван Иванов");
        assertThat(response.getContent()).isEqualTo("Содержание тестовой статьи");
        assertThat(response.getPublicationDate()).isEqualTo(testDate);

        verify(articleRepository, times(1)).save(any(Article.class));
    }

    @Test
    void getArticles_ShouldReturnPagedResults() {
        // Arrange
        int page = 0;
        int size = 10;
        Pageable pageable = PageRequest.of(page, size);

        List<Article> articles = Arrays.asList(
                createArticle(1L, "Статья 1", "Автор 1", "Содержание 1", testDate.minusDays(1)),
                createArticle(2L, "Статья 2", "Автор 2", "Содержание 2", testDate.minusDays(2)),
                createArticle(3L, "Статья 3", "Автор 3", "Содержание 3", testDate.minusDays(3))
        );

        Page<Article> articlePage = new PageImpl<>(articles, pageable, articles.size());

        when(articleRepository.findAllByOrderByPublicationDateDesc(pageable)).thenReturn(articlePage);

        // Act
        Page<ArticleResponse> result = articleService.getArticles(page, size);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(3);
        assertThat(result.getTotalElements()).isEqualTo(3);

        ArticleResponse firstArticle = result.getContent().get(0);
        assertThat(firstArticle.getId()).isEqualTo(1L);
        assertThat(firstArticle.getTitle()).isEqualTo("Статья 1");
        assertThat(firstArticle.getAuthor()).isEqualTo("Автор 1");

        verify(articleRepository, times(1)).findAllByOrderByPublicationDateDesc(pageable);
    }

    @Test
    void getArticles_WithEmptyResult_ShouldReturnEmptyPage() {
        // Arrange
        int page = 0;
        int size = 10;
        Pageable pageable = PageRequest.of(page, size);

        Page<Article> emptyPage = Page.empty(pageable);

        when(articleRepository.findAllByOrderByPublicationDateDesc(pageable)).thenReturn(emptyPage);

        // Act
        Page<ArticleResponse> result = articleService.getArticles(page, size);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();

        verify(articleRepository, times(1)).findAllByOrderByPublicationDateDesc(pageable);
    }

    @Test
    void getStatistics_ShouldReturnCorrectCount() {
        // Arrange
        long expectedCount = 5L;
        OffsetDateTime sevenDaysAgo = OffsetDateTime.now().minusDays(7);

        when(articleRepository.countArticlesPublishedAfter(any(OffsetDateTime.class)))
                .thenReturn(expectedCount);

        // Act
        StatisticsResponse response = articleService.getStatistics();

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getArticlesLastSevenDays()).isEqualTo(expectedCount);
        assertThat(response.getPeriod()).isEqualTo("последние 7 дней");

        verify(articleRepository, times(1)).countArticlesPublishedAfter(any(OffsetDateTime.class));
    }

    @Test
    void getStatistics_WithNoArticles_ShouldReturnZero() {
        // Arrange
        when(articleRepository.countArticlesPublishedAfter(any(OffsetDateTime.class)))
                .thenReturn(0L);

        // Act
        StatisticsResponse response = articleService.getStatistics();

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getArticlesLastSevenDays()).isZero();
        assertThat(response.getPeriod()).isEqualTo("последние 7 дней");

        verify(articleRepository, times(1)).countArticlesPublishedAfter(any(OffsetDateTime.class));
    }

    @Test
    void createArticle_WithVeryLongTitle_ShouldSaveSuccessfully() {
        // Arrange
        String longTitle = "А".repeat(100); // Максимальная длина 100 символов
        articleRequest.setTitle(longTitle);

        Article articleWithLongTitle = new Article(
                longTitle,
                articleRequest.getAuthor(),
                articleRequest.getContent(),
                articleRequest.getPublicationDate()
        );
        articleWithLongTitle.setId(5L);

        when(articleRepository.save(any(Article.class))).thenReturn(articleWithLongTitle);

        // Act
        ArticleResponse response = articleService.createArticle(articleRequest);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getTitle()).isEqualTo(longTitle);
        assertThat(response.getTitle().length()).isEqualTo(100);

        verify(articleRepository, times(1)).save(any(Article.class));
    }

    @Test
    void createArticle_ShouldThrowException_WhenRepositoryFails() {
        // Arrange
        when(articleRepository.save(any(Article.class)))
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            articleService.createArticle(articleRequest);
        });

        verify(articleRepository, times(1)).save(any(Article.class));
    }

    // Вспомогательные методы
    private Article createArticle(Long id, String title, String author, String content, OffsetDateTime date) {
        Article article = new Article(title, author, content, date);
        article.setId(id);
        return article;
    }

    private ArticleRequest createRequestFromArticle(Article article) {
        ArticleRequest request = new ArticleRequest();
        request.setTitle(article.getTitle());
        request.setAuthor(article.getAuthor());
        request.setContent(article.getContent());
        request.setPublicationDate(article.getPublicationDate());
        return request;
    }

}