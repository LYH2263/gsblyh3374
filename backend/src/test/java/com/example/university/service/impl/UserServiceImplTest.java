package com.example.university.service.impl;

import com.example.university.entity.User;
import com.example.university.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * §12.1 本轮：仅 UserServiceImpl。
 * 约束见 §7（JUnit5+Mockito mock Mapper，断言一律 AssertJ）；夹具见 §8。
 */
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    // §8 固定夹具
    private static final Long FIX_USER_ID = 1001L;
    private static final Long FIX_ADMIN_ID = 1002L;
    private static final String FIX_USER_NAME = "campus_user";
    private static final String FIX_ADMIN_NAME = "campus_admin";
    private static final String FIX_PASSWORD = "plain-pass-1";

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private User fixUser(Long id, String username, String password, String role) {
        User u = new User();
        u.setId(id);
        u.setUsername(username);
        u.setPassword(password);
        u.setRole(role);
        return u;
    }

    // ---- login ----

    @Test
    void login_success_returnsUser() {
        // 用户名存在且密码明文相等 → 返回该 user
        User stored = fixUser(FIX_USER_ID, FIX_USER_NAME, FIX_PASSWORD, "USER");
        when(userMapper.findByUsername(FIX_USER_NAME)).thenReturn(stored);

        User result = userService.login(FIX_USER_NAME, FIX_PASSWORD);

        assertThat(result).isSameAs(stored);
    }

    @Test
    void login_userNotFound_returnsNull() {
        // 用户不存在 → Service 返回 null
        when(userMapper.findByUsername("ghost")).thenReturn(null);

        User result = userService.login("ghost", FIX_PASSWORD);

        assertThat(result).isNull();
    }

    @Test
    void login_wrongPassword_returnsNull() {
        // 用户存在但密码不匹配（明文比对）→ Service 返回 null
        User stored = fixUser(FIX_USER_ID, FIX_USER_NAME, FIX_PASSWORD, "USER");
        when(userMapper.findByUsername(FIX_USER_NAME)).thenReturn(stored);

        User result = userService.login(FIX_USER_NAME, "wrong-pass");

        assertThat(result).isNull();
    }

    // ---- register ----

    @Test
    void register_success_insertsUser() {
        // 用户名未占用 → 执行 insert
        User newUser = fixUser(null, FIX_USER_NAME, FIX_PASSWORD, "USER");
        when(userMapper.findByUsername(FIX_USER_NAME)).thenReturn(null);

        userService.register(newUser);

        verify(userMapper).insert(newUser);
    }

    @Test
    void register_duplicateUsername_throwsWithExactMessage() {
        // 用户名已存在 → 抛异常，文案必须全等「用户名已存在」，且不 insert
        User newUser = fixUser(null, FIX_USER_NAME, FIX_PASSWORD, "USER");
        when(userMapper.findByUsername(FIX_USER_NAME)).thenReturn(fixUser(FIX_USER_ID, FIX_USER_NAME, FIX_PASSWORD, "USER"));

        assertThatThrownBy(() -> userService.register(newUser))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("用户名已存在");
        verify(userMapper, never()).insert(newUser);
    }

    @Test
    void register_nullRole_defaultsToUser() {
        // role 为 null → 落库前被置为默认 USER
        User newUser = fixUser(null, FIX_USER_NAME, FIX_PASSWORD, null);
        when(userMapper.findByUsername(FIX_USER_NAME)).thenReturn(null);

        userService.register(newUser);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        assertThat(captor.getValue().getRole()).isEqualTo("USER");
    }

    @Test
    void register_emptyRole_defaultsToUser() {
        // role 为空字符串 → 落库前被置为默认 USER
        User newUser = fixUser(null, FIX_USER_NAME, FIX_PASSWORD, "");
        when(userMapper.findByUsername(FIX_USER_NAME)).thenReturn(null);

        userService.register(newUser);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        assertThat(captor.getValue().getRole()).isEqualTo("USER");
    }

    // ---- deleteUser ----

    @Test
    void deleteUser_regularUser_deletesById() {
        // 目标为 USER → 正常删除
        when(userMapper.findById(FIX_USER_ID)).thenReturn(fixUser(FIX_USER_ID, FIX_USER_NAME, FIX_PASSWORD, "USER"));

        userService.deleteUser(FIX_USER_ID);

        verify(userMapper).deleteById(FIX_USER_ID);
    }

    @Test
    void deleteUser_admin_throwsWithExactMessage() {
        // 目标为 ADMIN → 抛异常，文案必须全等「不能删除管理员用户」，且不删除
        when(userMapper.findById(FIX_ADMIN_ID)).thenReturn(fixUser(FIX_ADMIN_ID, FIX_ADMIN_NAME, FIX_PASSWORD, "ADMIN"));

        assertThatThrownBy(() -> userService.deleteUser(FIX_ADMIN_ID))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("不能删除管理员用户");
        verify(userMapper, never()).deleteById(FIX_ADMIN_ID);
    }
}
