package com.example.university.service.impl;

import com.example.university.entity.User;
import com.example.university.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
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

    @Test
    void login_shouldReturnUser_whenCredentialsValid() {
        User user = buildUser(FIX_USER_ID, FIX_USER_USERNAME, FIX_PASSWORD, "USER");
        when(userMapper.findByUsername(FIX_USER_USERNAME)).thenReturn(user);

        User result = userService.login(FIX_USER_USERNAME, FIX_PASSWORD);

        assertThat(result).isSameAs(user);
        verify(userMapper, times(1)).findByUsername(FIX_USER_USERNAME);
    }

    @Test
    void login_shouldReturnNull_whenUserNotFound() {
        when(userMapper.findByUsername(FIX_USER_USERNAME)).thenReturn(null);

        User result = userService.login(FIX_USER_USERNAME, FIX_PASSWORD);

        assertThat(result).isNull();
        verify(userMapper, times(1)).findByUsername(FIX_USER_USERNAME);
    }

    @Test
    void login_shouldReturnNull_whenPasswordIncorrect() {
        User user = buildUser(FIX_USER_ID, FIX_USER_USERNAME, FIX_PASSWORD, "USER");
        when(userMapper.findByUsername(FIX_USER_USERNAME)).thenReturn(user);

        User result = userService.login(FIX_USER_USERNAME, "wrong-password");

        assertThat(result).isNull();
        verify(userMapper, times(1)).findByUsername(FIX_USER_USERNAME);
    }

    @Test
    void register_shouldInsertUser_whenUsernameNotExists() {
        User user = buildUser(null, FIX_USER_USERNAME, FIX_PASSWORD, "USER");
        when(userMapper.findByUsername(FIX_USER_USERNAME)).thenReturn(null);

        userService.register(user);

        verify(userMapper, times(1)).findByUsername(FIX_USER_USERNAME);
        verify(userMapper, times(1)).insert(user);
    }

    @Test
    void register_shouldThrowException_whenUsernameExists() {
        User existing = buildUser(FIX_USER_ID, FIX_USER_USERNAME, FIX_PASSWORD, "USER");
        when(userMapper.findByUsername(FIX_USER_USERNAME)).thenReturn(existing);

        User incoming = buildUser(null, FIX_USER_USERNAME, FIX_PASSWORD, "USER");

        assertThatThrownBy(() -> userService.register(incoming))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("用户名已存在");

        verify(userMapper, times(1)).findByUsername(FIX_USER_USERNAME);
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    void register_shouldSetDefaultRoleToUser_whenRoleIsNull() {
        User user = buildUser(null, FIX_USER_USERNAME, FIX_PASSWORD, null);
        when(userMapper.findByUsername(FIX_USER_USERNAME)).thenReturn(null);

        userService.register(user);

        assertThat(user.getRole()).isEqualTo("USER");
        verify(userMapper, times(1)).insert(user);
    }

    @Test
    void register_shouldSetDefaultRoleToUser_whenRoleIsEmpty() {
        User user = buildUser(null, FIX_USER_USERNAME, FIX_PASSWORD, "");
        when(userMapper.findByUsername(FIX_USER_USERNAME)).thenReturn(null);

        userService.register(user);

        assertThat(user.getRole()).isEqualTo("USER");
        verify(userMapper, times(1)).insert(user);
    }

    @Test
    void deleteUser_shouldDelete_whenUserIsRegularUser() {
        User user = buildUser(FIX_USER_ID, FIX_USER_USERNAME, FIX_PASSWORD, "USER");
        when(userMapper.findById(FIX_USER_ID)).thenReturn(user);

        userService.deleteUser(FIX_USER_ID);

        verify(userMapper, times(1)).findById(FIX_USER_ID);
        verify(userMapper, times(1)).deleteById(FIX_USER_ID);
    }

    @Test
    void deleteUser_shouldThrowException_whenUserIsAdmin() {
        User admin = buildUser(FIX_ADMIN_ID, FIX_ADMIN_USERNAME, FIX_PASSWORD, "ADMIN");
        when(userMapper.findById(FIX_ADMIN_ID)).thenReturn(admin);

        assertThatThrownBy(() -> userService.deleteUser(FIX_ADMIN_ID))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("不能删除管理员用户");

        verify(userMapper, times(1)).findById(FIX_ADMIN_ID);
        verify(userMapper, never()).deleteById(any(Long.class));
    }

    private User buildUser(Long id, String username, String password, String role) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(role);
        return user;
    }
}
