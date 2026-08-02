package com.example.university.controller;

import com.example.university.entity.News;
import com.example.university.mapper.CommentMapper;
import com.example.university.mapper.FavoriteMapper;
import com.example.university.mapper.NewsMapper;
import com.example.university.mapper.UserMapper;
import com.example.university.service.NewsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@WebMvcTest(NewsController.class)
class NewsControllerTest {

    private static final Long FIX_NEWS_ID = 2001L;
    private static final String FIX_KEYWORD = "奖学金";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private NewsService newsService;

    // 主类 @MapperScan 在切片中仍会注册 Mapper，这里以 mock 顶替，避免触碰数据库装配
    @MockBean
    private UserMapper userMapper;
    @MockBean
    private NewsMapper newsMapper;
    @MockBean
    private CommentMapper commentMapper;
    @MockBean
    private FavoriteMapper favoriteMapper;

    private String responseBody(MvcResult result) throws Exception {
        return result.getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    private News fixNews() {
        News news = new News();
        news.setId(FIX_NEWS_ID);
        news.setTitle("奖学金评定结果公示");
        news.setContent("content");
        return news;
    }

    @Test
    @DisplayName("GET /api/news: 无参数时使用 Controller 默认 page=1,size=12")
    void getAllNewsWithoutParamsUsesControllerDefaults() throws Exception {
        Map<String, Object> serviceResult = Map.<String, Object>of(
                "data", List.of(), "total", 0L, "page", 1, "size", 12);
        when(newsService.getAllNews(null, 1, 12)).thenReturn(serviceResult);

        MvcResult result = mockMvc.perform(get("/api/news")).andReturn();

        String body = responseBody(result);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(JsonPath.<Integer>read(body, "$.code")).isEqualTo(200);
        assertThat(JsonPath.<Integer>read(body, "$.data.size")).isEqualTo(12);
        verify(newsService).getAllNews(null, 1, 12);
    }

    @Test
    @DisplayName("GET /api/news: keyword=奖学金&page=3&size=10 透传 Service 并返回分页 Map")
    void getAllNewsPassesKeywordAndPagingToService() throws Exception {
        Map<String, Object> serviceResult = Map.<String, Object>of(
                "data", List.of(fixNews()), "total", 42L, "page", 3, "size", 10);
        when(newsService.getAllNews(FIX_KEYWORD, 3, 10)).thenReturn(serviceResult);

        MvcResult result = mockMvc.perform(get("/api/news")
                        .param("keyword", FIX_KEYWORD)
                        .param("page", "3")
                        .param("size", "10"))
                .andReturn();

        String body = responseBody(result);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(JsonPath.<Integer>read(body, "$.data.total")).isEqualTo(42);
        assertThat(JsonPath.<Integer>read(body, "$.data.page")).isEqualTo(3);
        assertThat(JsonPath.<Integer>read(body, "$.data.size")).isEqualTo(10);
        assertThat(JsonPath.<Integer>read(body, "$.data.data[0].id")).isEqualTo(2001);
        assertThat(JsonPath.<String>read(body, "$.data.data[0].title")).isEqualTo("奖学金评定结果公示");
        verify(newsService).getAllNews(FIX_KEYWORD, 3, 10);
    }

    @Test
    @DisplayName("GET /api/news/{id}: 返回 ApiResponse 包装的资讯详情")
    void getNewsByIdReturnsWrappedNews() throws Exception {
        when(newsService.getNewsById(FIX_NEWS_ID)).thenReturn(fixNews());

        MvcResult result = mockMvc.perform(get("/api/news/{id}", FIX_NEWS_ID)).andReturn();

        String body = responseBody(result);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(JsonPath.<Integer>read(body, "$.data.id")).isEqualTo(2001);
        assertThat(JsonPath.<String>read(body, "$.data.title")).isEqualTo("奖学金评定结果公示");
        verify(newsService).getNewsById(FIX_NEWS_ID);
    }

    @Test
    @DisplayName("POST /api/news: 标题为空时校验失败返回 400 且不调用 Service")
    void publishNewsWithBlankTitleReturns400() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/news")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "title", "",
                                "content", "正文内容"))))
                .andReturn();

        String body = responseBody(result);
        assertThat(result.getResponse().getStatus()).isEqualTo(400);
        assertThat(JsonPath.<Integer>read(body, "$.code")).isEqualTo(400);
        verify(newsService, never()).publishNews(any(News.class));
    }
}
