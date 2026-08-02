package com.example.university.controller;

import com.example.university.common.GlobalExceptionHandler;
import com.example.university.entity.News;
import com.example.university.service.NewsService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NewsController.class)
@Import({NewsController.class, GlobalExceptionHandler.class})
class NewsControllerTest {

    @SpringBootConfiguration
    static class TestConfig {
    }

    private static final Long FIX_NEWS_ID = 2001L;
    private static final Long FIX_AUTHOR_ID = 1002L;
    private static final String FIX_KEYWORD = "奖学金";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private NewsService newsService;

    @Test
    void getAllNews_shouldUseDefaultPage1Size12_whenNoParamsProvided() throws Exception {
        Map<String, Object> serviceResult = buildPaginationMap(1, 12);
        when(newsService.getAllNews(isNull(), eq(1), eq(12))).thenReturn(serviceResult);

        MvcResult result = mockMvc.perform(get("/api/news"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        assertThat(root.get("code").asInt()).isEqualTo(200);
        assertThat(root.get("data").get("page").asInt()).isEqualTo(1);
        assertThat(root.get("data").get("size").asInt()).isEqualTo(12);
        verify(newsService, times(1)).getAllNews(isNull(), eq(1), eq(12));
    }

    @Test
    void getAllNews_shouldPassKeywordPageSize_whenParamsProvided() throws Exception {
        int page = 3;
        int size = 10;
        Map<String, Object> serviceResult = buildPaginationMap(page, size);
        when(newsService.getAllNews(eq(FIX_KEYWORD), eq(page), eq(size))).thenReturn(serviceResult);

        MvcResult result = mockMvc.perform(get("/api/news")
                        .param("keyword", FIX_KEYWORD)
                        .param("page", String.valueOf(page))
                        .param("size", String.valueOf(size)))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        assertThat(root.get("code").asInt()).isEqualTo(200);
        assertThat(root.get("data").get("page").asInt()).isEqualTo(page);
        assertThat(root.get("data").get("size").asInt()).isEqualTo(size);
        verify(newsService, times(1)).getAllNews(eq(FIX_KEYWORD), eq(page), eq(size));
    }

    @Test
    void getNewsById_shouldReturnNews_whenExists() throws Exception {
        News news = buildNews(FIX_NEWS_ID, "奖学金评定通知", "正文内容");
        when(newsService.getNewsById(FIX_NEWS_ID)).thenReturn(news);

        MvcResult result = mockMvc.perform(get("/api/news/{id}", FIX_NEWS_ID))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        assertThat(root.get("code").asInt()).isEqualTo(200);
        assertThat(root.get("data").get("id").asLong()).isEqualTo(FIX_NEWS_ID);
        assertThat(root.get("data").get("title").asText()).isEqualTo("奖学金评定通知");
        verify(newsService, times(1)).getNewsById(FIX_NEWS_ID);
    }

    @Test
    void publishNews_shouldReturn400_whenTitleIsBlank() throws Exception {
        News payload = buildNews(null, "", "正文内容");

        MvcResult result = mockMvc.perform(post("/api/news")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest())
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(400);
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        assertThat(root.get("code").asInt()).isEqualTo(400);
        assertThat(root.get("message").asText()).contains("title");
        verify(newsService, times(0)).publishNews(org.mockito.ArgumentMatchers.any(News.class));
    }

    private Map<String, Object> buildPaginationMap(int page, int size) {
        Map<String, Object> map = new HashMap<>();
        List<News> data = Collections.singletonList(buildNews(FIX_NEWS_ID, "奖学金评定通知", "正文内容"));
        map.put("data", data);
        map.put("total", 1L);
        map.put("page", page);
        map.put("size", size);
        return map;
    }

    private News buildNews(Long id, String title, String content) {
        News news = new News();
        news.setId(id);
        news.setTitle(title);
        news.setContent(content);
        news.setAuthorId(FIX_AUTHOR_ID);
        return news;
    }
}
