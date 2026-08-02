package com.example.university.controller;

import com.example.university.entity.User;
import com.example.university.service.UserService;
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
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(AuthController.class)
class AuthControllerTest {

    @SpringBootConfiguration
    static class TestConfig {
    }

    private static final Long FIX_USER_ID = 1001L;
    private static final String FIX_USERNAME = "campus_user";
    private static final String FIX_PASSWORD = "plain-pass-1";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @Test
    void login_shouldReturn200WithSuccessTrueAndUser_whenCredentialsValid() throws Exception {
        User user = buildUser(FIX_USER_ID, FIX_USERNAME, FIX_PASSWORD, "USER");
        when(userService.login(FIX_USERNAME, FIX_PASSWORD)).thenReturn(user);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildLoginPayload(FIX_USERNAME, FIX_PASSWORD))))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        assertThat(root.get("code").asInt()).isEqualTo(200);
        assertThat(root.get("data").get("success").asBoolean()).isTrue();
        assertThat(root.get("data").get("user").get("id").asLong()).isEqualTo(FIX_USER_ID);
        assertThat(root.get("data").get("user").get("username").asText()).isEqualTo(FIX_USERNAME);
        verify(userService, times(1)).login(FIX_USERNAME, FIX_PASSWORD);
    }

    @Test
    void login_shouldReturn200WithSuccessFalseAndMessage_whenCredentialsInvalid() throws Exception {
        when(userService.login(eq(FIX_USERNAME), eq("wrong-pass"))).thenReturn(null);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildLoginPayload(FIX_USERNAME, "wrong-pass"))))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        assertThat(root.get("code").asInt()).isEqualTo(200);
        assertThat(root.get("data").get("success").asBoolean()).isFalse();
        assertThat(root.get("data").get("message").asText()).isEqualTo("用户名或密码错误");
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        verify(userService, times(1)).login(FIX_USERNAME, "wrong-pass");
    }

    @Test
    void register_shouldReturn200WithSuccessTrue_whenRegistrationSucceeds() throws Exception {
        User payload = buildUser(null, FIX_USERNAME, FIX_PASSWORD, "USER");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        assertThat(root.get("code").asInt()).isEqualTo(200);
        assertThat(root.get("data").get("success").asBoolean()).isTrue();
        verify(userService, times(1)).register(any(User.class));
    }

    @Test
    void register_shouldReturn200WithSuccessFalseAndMessage_whenUsernameExists() throws Exception {
        User payload = buildUser(null, FIX_USERNAME, FIX_PASSWORD, "USER");
        org.mockito.Mockito.doThrow(new RuntimeException("用户名已存在"))
                .when(userService).register(any(User.class));

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
        assertThat(root.get("code").asInt()).isEqualTo(200);
        assertThat(root.get("data").get("success").asBoolean()).isFalse();
        assertThat(root.get("data").get("message").asText()).isEqualTo("用户名已存在");
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        verify(userService, times(1)).register(any(User.class));
    }

    private User buildUser(Long id, String username, String password, String role) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(role);
        return user;
    }

    private Map<String, String> buildLoginPayload(String username, String password) {
        Map<String, String> payload = new HashMap<>();
        payload.put("username", username);
        payload.put("password", password);
        return payload;
    }
}
