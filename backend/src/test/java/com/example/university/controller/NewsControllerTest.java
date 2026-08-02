package com.example.university.controller;

import com.example.university.common.GlobalExceptionHandler;
import com.example.university.entity.News;
import com.example.university.service.NewsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NewsController.class)
@ContextConfiguration(classes = {NewsController.class, GlobalExceptionHandler.class})
class NewsControllerTest {

    private static final Long FIX_NEWS_ID = 2001L;
    private static final String KEYWORD = "奖学金";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private NewsService newsService;

    private News buildNews(Long id, String title, String content) {
        News news = new News();
        news.setId(id);
        news.setTitle(title);
        news.setContent(content);
        news.setViewCount(0);
        return news;
    }

    private Map<String, Object> buildPageMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("data", Collections.singletonList(buildNews(FIX_NEWS_ID, "奖学金评定通知", "正文")));
        map.put("total", 1L);
        map.put("page", 1);
        map.put("size", 12);
        return map;
    }

    @Test
    void getAllNews_shouldUseDefaultPage1AndSize12_whenNoParamsProvided() throws Exception {
        when(newsService.getAllNews(null, 1, 12)).thenReturn(buildPageMap());

        MvcResult result = mockMvc.perform(get("/api/news"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.size").value(12))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        verify(newsService).getAllNews(null, 1, 12);
    }

    @Test
    void getAllNews_shouldForwardKeywordPageAndSize_whenParamsProvided() throws Exception {
        Map<String, Object> map = new HashMap<>();
        map.put("data", Collections.emptyList());
        map.put("total", 0L);
        map.put("page", 3);
        map.put("size", 10);
        when(newsService.getAllNews(KEYWORD, 3, 10)).thenReturn(map);

        MvcResult result = mockMvc.perform(get("/api/news")
                        .param("keyword", KEYWORD)
                        .param("page", "3")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(3))
                .andExpect(jsonPath("$.data.size").value(10))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        verify(newsService).getAllNews(KEYWORD, 3, 10);
    }

    @Test
    void getNewsById_shouldReturnNews_whenIdExists() throws Exception {
        News news = buildNews(FIX_NEWS_ID, "奖学金评定通知", "正文内容");
        when(newsService.getNewsById(FIX_NEWS_ID)).thenReturn(news);

        MvcResult result = mockMvc.perform(get("/api/news/{id}", FIX_NEWS_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(FIX_NEWS_ID))
                .andExpect(jsonPath("$.data.title").value("奖学金评定通知"))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        verify(newsService).getNewsById(FIX_NEWS_ID);
    }

    @Test
    void publishNews_shouldReturn400_whenTitleIsBlank() throws Exception {
        News invalid = buildNews(null, "", "正文内容");

        MvcResult result = mockMvc.perform(post("/api/news")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(400);
        assertThat(result.getResponse().getContentAsString()).contains("title");
    }

    @Test
    void publishNews_shouldReturn200AndDelegate_whenPayloadValid() throws Exception {
        News valid = buildNews(null, "新发布的资讯", "合法正文");

        mockMvc.perform(post("/api/news")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(valid)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        ArgumentCaptor<News> captor = ArgumentCaptor.forClass(News.class);
        verify(newsService).publishNews(captor.capture());
        assertThat(captor.getValue().getTitle()).isEqualTo("新发布的资讯");
        assertThat(captor.getValue().getContent()).isEqualTo("合法正文");
    }
}
