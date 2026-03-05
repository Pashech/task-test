package com.example.test_task.controller;

import com.example.test_task.dto.ArticleRequest;
import com.example.test_task.entity.Article;
import com.example.test_task.repository.ArticleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ArticleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ArticleRepository articleRepository;

    @BeforeEach
    void setUp() {
        articleRepository.deleteAll();
    }

    @Test
    void createArticleValidRequestReturnsCreated() throws Exception {
        ArticleRequest request = new ArticleRequest();
        request.setTitle("Тестовая статья");
        request.setAuthor("Иван Иванов");
        request.setContent("Содержимое статьи");
        request.setContent("Содержание статьи");
        request.setPublicationDate(OffsetDateTime.now(ZoneOffset.ofHours(3)));

        mockMvc.perform(post("/api/articles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Тестовая статья"))
                .andExpect(jsonPath("$.author").value("Иван Иванов"));
    }

    @Test
    void createArticleTitleTooLongReturnsBadRequest() throws Exception {
        ArticleRequest request = new ArticleRequest();
        request.setTitle("C".repeat(101));
        request.setAuthor("Иван Иванов");
        request.setContent("Содержимое статьи");
        request.setContent("Содержание статьи");
        request.setPublicationDate(OffsetDateTime.now(ZoneOffset.ofHours(3)));

        mockMvc.perform(post("/api/articles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

    }

    @Test
    void getArticlesReturnsPaginatedResults() throws Exception{

        for(int i = 0; i < 15; i++) {
            Article article = new Article(
                    "Статья" + i,
                    "Автор" + i,
                    "Содержание" + i,
                    OffsetDateTime.now().minusDays(i)
            );
            articleRepository.save(article);
        }

        mockMvc.perform(get("/api/articles")
                .param("page", "0")
                .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.totalElements").value(15))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getStatisticsWithAdminRoleReturnsCount() throws Exception {

        for(int i = 0; i < 5; i++) {
            Article article = new Article(
                    "Статья" + i,
                    "Автор" + i,
                    "Содержание" + i,
                    OffsetDateTime.now().minusDays(i)
            );
            articleRepository.save(article);
        }

        Article oldArticle = new Article(
                "Старая статья",
                "Автор",
                "Содержание",
                OffsetDateTime.now().minusDays(10)
        );
        articleRepository.save(oldArticle);

        mockMvc.perform(get("/api/articles/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.articlesLastSevenDays").value(5))
                .andExpect(jsonPath("$.period").value("последние 7 дней"));
    }

    @Test
    void getStatisticsWithoutAdminRoleReturnsForbidden() throws Exception {

        mockMvc.perform(get("/api/articles/statistics"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getStatisticsWithUserRoleReturnsForbidden() throws Exception {

        mockMvc.perform(get("/api/articles/statistics"))
                .andExpect(status().isForbidden());
    }

    @Test
    void createArticleMissingRequiredFieldsReturnsBadRequest() throws Exception {
        ArticleRequest article = new ArticleRequest();

        mockMvc.perform(post("/api/articles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(article)))
                .andExpect(status().isBadRequest());
    }
}