package com.example.university.controller;

import com.example.university.entity.User;
import com.example.university.mapper.CommentMapper;
import com.example.university.mapper.FavoriteMapper;
import com.example.university.mapper.NewsMapper;
import com.example.university.mapper.UserMapper;
import com.example.university.service.UserService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.nio.charset.StandardCharsets;

/**
 * §12.3-A：@WebMvcTest AuthController。
 * 登录失败守 §4（HTTP 200 + data.success=false，禁改 401）；文案守 §4。
 * 约束见 §7（@WebMvcTest + mock Service）；断言以 AssertJ 为主。
 */
@WebMvcTest(AuthController.class)
class AuthControllerTest {

    // §8 固定夹具
    private static final String FIX_USER_NAME = "campus_user";
    private static final String FIX_PASSWORD = "plain-pass-1";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    // @MapperScan 会把所有 Mapper 注入到 @WebMvcTest 上下文（因主类注解），
    // 但 Web 切片无 sqlSessionFactory；用 @MockBean 顶掉，避免真实库依赖（守 §7 ②③）。
    @MockBean
    private UserMapper userMapper;
    @MockBean
    private NewsMapper newsMapper;
    @MockBean
    private FavoriteMapper favoriteMapper;
    @MockBean
    private CommentMapper commentMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private User fixUser() {
        User u = new User();
        u.setId(1001L);
        u.setUsername(FIX_USER_NAME);
        u.setPassword(FIX_PASSWORD);
        u.setRole("USER");
        return u;
    }

    @Test
    void login_success_returns200_withSuccessTrueAndUser() throws Exception {
        when(userService.login(FIX_USER_NAME, FIX_PASSWORD)).thenReturn(fixUser());

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + FIX_USER_NAME + "\",\"password\":\"" + FIX_PASSWORD + "\"}"))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        assertThat(body.path("data").path("success").asBoolean()).isTrue();
        assertThat(body.path("data").path("user").path("username").asText()).isEqualTo(FIX_USER_NAME);
    }

    @Test
    void login_failure_returns200_withSuccessFalseAndExactMessage() throws Exception {
        // §4：登录失败仍 HTTP 200，data.success=false，data.message=「用户名或密码错误」，禁改 401
        when(userService.login(FIX_USER_NAME, "wrong")).thenReturn(null);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + FIX_USER_NAME + "\",\"password\":\"wrong\"}"))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        assertThat(body.path("data").path("success").asBoolean()).isFalse();
        assertThat(body.path("data").path("message").asText()).isEqualTo("用户名或密码错误");
    }

    @Test
    void register_success_returns200_withSuccessTrue() throws Exception {
        // register 无异常 → success=true
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + FIX_USER_NAME + "\",\"password\":\"" + FIX_PASSWORD + "\"}"))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        assertThat(body.path("data").path("success").asBoolean()).isTrue();
    }

    @Test
    void register_conflict_returns200_withSuccessFalseAndExactMessage() throws Exception {
        // §4：注册冲突可为 200 + success=false，文案全等「用户名已存在」
        org.mockito.Mockito.doThrow(new RuntimeException("用户名已存在"))
                .when(userService).register(any(User.class));

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + FIX_USER_NAME + "\",\"password\":\"" + FIX_PASSWORD + "\"}"))
                .andReturn();

        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        assertThat(body.path("data").path("success").asBoolean()).isFalse();
        assertThat(body.path("data").path("message").asText()).isEqualTo("用户名已存在");
    }
}
