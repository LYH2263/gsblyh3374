package com.example.university.service.impl;

import com.example.university.entity.User;
import com.example.university.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    private static final Long FIX_USER_ID = 1001L;
    private static final Long FIX_ADMIN_ID = 1002L;
    private static final String FIX_USER_USERNAME = "campus_user";
    private static final String FIX_ADMIN_USERNAME = "campus_admin";
    private static final String FIX_PASSWORD = "plain-pass-1";

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private User fixUser;
    private User fixAdmin;

    @BeforeEach
    void setUp() {
        fixUser = new User();
        fixUser.setId(FIX_USER_ID);
        fixUser.setUsername(FIX_USER_USERNAME);
        fixUser.setPassword(FIX_PASSWORD);
        fixUser.setRole("USER");

        fixAdmin = new User();
        fixAdmin.setId(FIX_ADMIN_ID);
        fixAdmin.setUsername(FIX_ADMIN_USERNAME);
        fixAdmin.setPassword(FIX_PASSWORD);
        fixAdmin.setRole("ADMIN");
    }

    @Test
    @DisplayName("login: 用户名存在且密码匹配时返回该用户")
    void loginSuccessReturnsUser() {
        when(userMapper.findByUsername(FIX_USER_USERNAME)).thenReturn(fixUser);

        User result = userService.login(FIX_USER_USERNAME, FIX_PASSWORD);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(FIX_USER_ID);
        assertThat(result.getUsername()).isEqualTo(FIX_USER_USERNAME);
        assertThat(result.getRole()).isEqualTo("USER");
    }

    @Test
    @DisplayName("login: 用户不存在时返回 null")
    void loginUserNotFoundReturnsNull() {
        when(userMapper.findByUsername("ghost_user")).thenReturn(null);

        User result = userService.login("ghost_user", FIX_PASSWORD);

        assertThat(result).isNull();
    }

    @Test
    @DisplayName("login: 密码不匹配时返回 null")
    void loginWrongPasswordReturnsNull() {
        when(userMapper.findByUsername(FIX_USER_USERNAME)).thenReturn(fixUser);

        User result = userService.login(FIX_USER_USERNAME, "wrong-pass-9");

        assertThat(result).isNull();
    }

    @Test
    @DisplayName("register: 用户名未占用时插入用户")
    void registerSuccessInsertsUser() {
        User newUser = new User();
        newUser.setUsername("new_user");
        newUser.setPassword(FIX_PASSWORD);
        newUser.setRole("USER");
        when(userMapper.findByUsername("new_user")).thenReturn(null);

        userService.register(newUser);

        verify(userMapper).insert(newUser);
    }

    @Test
    @DisplayName("register: 用户名已存在时抛出『用户名已存在』且不插入")
    void registerConflictThrowsWithMessage() {
        when(userMapper.findByUsername(FIX_USER_USERNAME)).thenReturn(fixUser);
        User duplicated = new User();
        duplicated.setUsername(FIX_USER_USERNAME);
        duplicated.setPassword(FIX_PASSWORD);

        assertThatThrownBy(() -> userService.register(duplicated))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("用户名已存在");
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    @DisplayName("register: role 为 null 时默认设为 USER")
    void registerNullRoleDefaultsToUser() {
        User newUser = new User();
        newUser.setUsername("role_null_user");
        newUser.setPassword(FIX_PASSWORD);
        newUser.setRole(null);
        when(userMapper.findByUsername("role_null_user")).thenReturn(null);

        userService.register(newUser);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        assertThat(captor.getValue().getRole()).isEqualTo("USER");
    }

    @Test
    @DisplayName("register: role 为空串时默认设为 USER")
    void registerEmptyRoleDefaultsToUser() {
        User newUser = new User();
        newUser.setUsername("role_empty_user");
        newUser.setPassword(FIX_PASSWORD);
        newUser.setRole("");
        when(userMapper.findByUsername("role_empty_user")).thenReturn(null);

        userService.register(newUser);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        assertThat(captor.getValue().getRole()).isEqualTo("USER");
    }

    @Test
    @DisplayName("deleteUser: 普通 USER 用户正常删除")
    void deleteNormalUserDeletes() {
        when(userMapper.findById(FIX_USER_ID)).thenReturn(fixUser);

        userService.deleteUser(FIX_USER_ID);

        verify(userMapper).deleteById(FIX_USER_ID);
    }

    @Test
    @DisplayName("deleteUser: ADMIN 用户抛出『不能删除管理员用户』且不删除")
    void deleteAdminThrowsWithMessage() {
        when(userMapper.findById(FIX_ADMIN_ID)).thenReturn(fixAdmin);

        assertThatThrownBy(() -> userService.deleteUser(FIX_ADMIN_ID))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("不能删除管理员用户");
        verify(userMapper, never()).deleteById(any(Long.class));
    }
}
