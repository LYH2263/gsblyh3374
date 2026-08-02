package com.example.university.controller;

import com.example.university.entity.News;
import com.example.university.mapper.CommentMapper;
import com.example.university.mapper.FavoriteMapper;
import com.example.university.mapper.NewsMapper;
import com.example.university.mapper.UserMapper;
import com.example.university.service.NewsService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.nio.charset.StandardCharsets;

/**
 * §12.3-A：@WebMvcTest NewsController。
 * 默认 size=12（§5，Controller 层）；GET /{id}；POST 标题空 → 400。
 * 约束见 §7；断言以 AssertJ 为主。
 */
@WebMvcTest(NewsController.class)
class NewsControllerTest {

    // §8 固定夹具
    private static final Long FIX_NEWS_ID = 2001L;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NewsService newsService;

    // @MapperScan 把所有 Mapper 注入 @WebMvcTest 上下文，但 Web 切片无 sqlSessionFactory；
    // 用 @MockBean 顶掉，避免真实库依赖（守 §7 ②③）。
    @MockBean
    private NewsMapper newsMapper;
    @MockBean
    private UserMapper userMapper;
    @MockBean
    private FavoriteMapper favoriteMapper;
    @MockBean
    private CommentMapper commentMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private Map<String, Object> pageMap() {
        Map<String, Object> m = new HashMap<>();
        m.put("data", List.of());
        m.put("total", 0L);
        m.put("page", 1);
        m.put("size", 12);
        return m;
    }

    @Test
    void getAllNews_noParams_usesControllerDefaultPage1Size12() throws Exception {
        // §5：Controller 默认 page=1,size=12（在 Controller 层验证，勿倒灌 Service 测）
        when(newsService.getAllNews(isNull(), anyInt(), anyInt())).thenReturn(pageMap());

        mockMvc.perform(get("/api/news")).andReturn();

        ArgumentCaptor<Integer> pageCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Integer> sizeCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(newsService).getAllNews(isNull(), pageCaptor.capture(), sizeCaptor.capture());
        assertThat(pageCaptor.getValue()).isEqualTo(1);
        assertThat(sizeCaptor.getValue()).isEqualTo(12);
    }

    @Test
    void getAllNews_withParams_passesThroughToService() throws Exception {
        // 显式传参透传：keyword="奖学金",page=3,size=10
        when(newsService.getAllNews(eq("奖学金"), eq(3), eq(10))).thenReturn(pageMap());

        mockMvc.perform(get("/api/news")
                        .param("keyword", "奖学金")
                        .param("page", "3")
                        .param("size", "10"))
                .andReturn();

        verify(newsService).getAllNews("奖学金", 3, 10);
    }

    @Test
    void getNewsById_returnsWrappedNews() throws Exception {
        News n = new News();
        n.setId(FIX_NEWS_ID);
        n.setTitle("详情");
        when(newsService.getNewsById(FIX_NEWS_ID)).thenReturn(n);

        MvcResult result = mockMvc.perform(get("/api/news/{id}", FIX_NEWS_ID)).andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        assertThat(body.path("data").path("id").asLong()).isEqualTo(FIX_NEWS_ID);
        assertThat(body.path("data").path("title").asText()).isEqualTo("详情");
        verify(newsService).getNewsById(FIX_NEWS_ID);
    }

    @Test
    void publishNews_blankTitle_returns400() throws Exception {
        // §3：title @NotBlank → 校验失败，GlobalExceptionHandler → HTTP 400
        MvcResult result = mockMvc.perform(post("/api/news")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"content\":\"正文\"}"))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(400);
    }
}
