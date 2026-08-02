package com.example.university.controller;

import com.example.university.entity.User;
import com.example.university.mapper.CommentMapper;
import com.example.university.mapper.FavoriteMapper;
import com.example.university.mapper.NewsMapper;
import com.example.university.mapper.UserMapper;
import com.example.university.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    private static final Long FIX_USER_ID = 1001L;
    private static final String FIX_USER_USERNAME = "campus_user";
    private static final String FIX_PASSWORD = "plain-pass-1";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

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

    @Test
    @DisplayName("login: 登录成功返回 HTTP 200 + data.success=true + user")
    void loginSuccessReturns200WithSuccessTrue() throws Exception {
        User fixUser = new User();
        fixUser.setId(FIX_USER_ID);
        fixUser.setUsername(FIX_USER_USERNAME);
        fixUser.setPassword(FIX_PASSWORD);
        fixUser.setRole("USER");
        when(userService.login(FIX_USER_USERNAME, FIX_PASSWORD)).thenReturn(fixUser);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "username", FIX_USER_USERNAME,
                                "password", FIX_PASSWORD))))
                .andReturn();

        String body = responseBody(result);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(JsonPath.<Integer>read(body, "$.code")).isEqualTo(200);
        assertThat(JsonPath.<Boolean>read(body, "$.data.success")).isTrue();
        assertThat(JsonPath.<Integer>read(body, "$.data.user.id")).isEqualTo(1001);
        assertThat(JsonPath.<String>read(body, "$.data.user.username")).isEqualTo(FIX_USER_USERNAME);
        assertThat(JsonPath.<String>read(body, "$.data.user.role")).isEqualTo("USER");
    }

    @Test
    @DisplayName("login: 登录失败仍为 HTTP 200，data.success=false 且文案全等『用户名或密码错误』")
    void loginFailureStillReturns200WithSuccessFalse() throws Exception {
        when(userService.login("ghost_user", FIX_PASSWORD)).thenReturn(null);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "username", "ghost_user",
                                "password", FIX_PASSWORD))))
                .andReturn();

        String body = responseBody(result);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(JsonPath.<Boolean>read(body, "$.data.success")).isFalse();
        assertThat(JsonPath.<String>read(body, "$.data.message")).isEqualTo("用户名或密码错误");
    }

    @Test
    @DisplayName("register: 注册成功返回 HTTP 200 + data.success=true")
    void registerSuccessReturns200WithSuccessTrue() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "username", "new_user",
                                "password", FIX_PASSWORD))))
                .andReturn();

        String body = responseBody(result);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(JsonPath.<Boolean>read(body, "$.data.success")).isTrue();

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userService).register(captor.capture());
        assertThat(captor.getValue().getUsername()).isEqualTo("new_user");
    }

    @Test
    @DisplayName("register: 用户名冲突返回 HTTP 200 + data.success=false + 文案全等『用户名已存在』")
    void registerConflictReturns200WithSuccessFalse() throws Exception {
        doThrow(new RuntimeException("用户名已存在"))
                .when(userService).register(any(User.class));

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of(
                                "username", FIX_USER_USERNAME,
                                "password", FIX_PASSWORD))))
                .andReturn();

        String body = responseBody(result);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        assertThat(JsonPath.<Boolean>read(body, "$.data.success")).isFalse();
        assertThat(JsonPath.<String>read(body, "$.data.message")).isEqualTo("用户名已存在");
    }
}
