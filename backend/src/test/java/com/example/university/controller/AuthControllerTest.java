package com.example.university.controller;

import com.example.university.common.GlobalExceptionHandler;
import com.example.university.entity.User;
import com.example.university.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@ContextConfiguration(classes = {AuthController.class, GlobalExceptionHandler.class})
class AuthControllerTest {

    private static final String FIX_USER_USERNAME = "campus_user";
    private static final String FIX_PASSWORD = "plain-pass-1";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    private User buildUser(String username, String password, String role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(role);
        return user;
    }

    @Test
    void login_shouldReturn200WithSuccessTrueAndUser_whenCredentialsCorrect() throws Exception {
        User user = buildUser(FIX_USER_USERNAME, FIX_PASSWORD, "USER");
        user.setId(1001L);
        when(userService.login(FIX_USER_USERNAME, FIX_PASSWORD)).thenReturn(user);

        String body = objectMapper.writeValueAsString(
                buildUser(FIX_USER_USERNAME, FIX_PASSWORD, null));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.success").value(true))
                .andExpect(jsonPath("$.data.user.username").value(FIX_USER_USERNAME))
                .andExpect(jsonPath("$.data.user.role").value("USER"));

        verify(userService).login(FIX_USER_USERNAME, FIX_PASSWORD);
    }

    @Test
    void login_shouldReturn200WithSuccessFalseAndExactMessage_whenCredentialsInvalid() throws Exception {
        when(userService.login(eq(FIX_USER_USERNAME), any())).thenReturn(null);

        String body = objectMapper.writeValueAsString(
                buildUser(FIX_USER_USERNAME, "wrong-pass", null));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.success").value(false))
                .andExpect(jsonPath("$.data.message").value("用户名或密码错误"));

        verify(userService).login(FIX_USER_USERNAME, "wrong-pass");
    }

    @Test
    void register_shouldReturn200WithSuccessTrue_whenRegistrationSucceeds() throws Exception {
        String body = objectMapper.writeValueAsString(
                buildUser(FIX_USER_USERNAME, FIX_PASSWORD, null));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.success").value(true));

        verify(userService).register(any(User.class));
    }

    @Test
    void register_shouldReturn200WithSuccessFalseAndExactMessage_whenUsernameExists() throws Exception {
        doThrow(new RuntimeException("用户名已存在"))
                .when(userService).register(any(User.class));

        String body = objectMapper.writeValueAsString(
                buildUser(FIX_USER_USERNAME, FIX_PASSWORD, null));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.success").value(false))
                .andExpect(jsonPath("$.data.message").value("用户名已存在"));

        verify(userService).register(any(User.class));
    }
}
