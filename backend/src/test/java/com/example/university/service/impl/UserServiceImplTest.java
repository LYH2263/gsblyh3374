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

    private User buildUser(Long id, String username, String role) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPassword(FIX_PASSWORD);
        user.setRole(role);
        return user;
    }

    @Test
    void login_shouldReturnUser_whenCredentialsCorrect() {
        User existing = buildUser(FIX_USER_ID, FIX_USER_USERNAME, "USER");
        when(userMapper.findByUsername(FIX_USER_USERNAME)).thenReturn(existing);

        User result = userService.login(FIX_USER_USERNAME, FIX_PASSWORD);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(FIX_USER_ID);
        assertThat(result.getUsername()).isEqualTo(FIX_USER_USERNAME);
        assertThat(result.getRole()).isEqualTo("USER");
        verify(userMapper).findByUsername(FIX_USER_USERNAME);
    }

    @Test
    void login_shouldReturnNull_whenUserNotFound() {
        when(userMapper.findByUsername(FIX_USER_USERNAME)).thenReturn(null);

        User result = userService.login(FIX_USER_USERNAME, FIX_PASSWORD);

        assertThat(result).isNull();
        verify(userMapper).findByUsername(FIX_USER_USERNAME);
    }

    @Test
    void login_shouldReturnNull_whenPasswordMismatch() {
        User existing = buildUser(FIX_USER_ID, FIX_USER_USERNAME, "USER");
        when(userMapper.findByUsername(FIX_USER_USERNAME)).thenReturn(existing);

        User result = userService.login(FIX_USER_USERNAME, "wrong-pass");

        assertThat(result).isNull();
        verify(userMapper).findByUsername(FIX_USER_USERNAME);
    }

    @Test
    void register_shouldInsertUser_whenUsernameNotExists() {
        User newUser = buildUser(null, FIX_USER_USERNAME, "USER");
        when(userMapper.findByUsername(FIX_USER_USERNAME)).thenReturn(null);

        userService.register(newUser);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        assertThat(captor.getValue().getUsername()).isEqualTo(FIX_USER_USERNAME);
        assertThat(captor.getValue().getRole()).isEqualTo("USER");
    }

    @Test
    void register_shouldThrowExactMessage_whenUsernameExists() {
        User existing = buildUser(FIX_USER_ID, FIX_USER_USERNAME, "USER");
        when(userMapper.findByUsername(FIX_USER_USERNAME)).thenReturn(existing);

        User duplicate = buildUser(null, FIX_USER_USERNAME, "USER");

        assertThatThrownBy(() -> userService.register(duplicate))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("用户名已存在");

        verify(userMapper, never()).insert(any());
    }

    @Test
    void register_shouldSetDefaultRoleUSER_whenRoleIsNull() {
        User newUser = buildUser(null, FIX_USER_USERNAME, null);
        when(userMapper.findByUsername(FIX_USER_USERNAME)).thenReturn(null);

        userService.register(newUser);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        assertThat(captor.getValue().getRole()).isEqualTo("USER");
    }

    @Test
    void register_shouldSetDefaultRoleUSER_whenRoleIsEmpty() {
        User newUser = buildUser(null, FIX_USER_USERNAME, "");
        when(userMapper.findByUsername(FIX_USER_USERNAME)).thenReturn(null);

        userService.register(newUser);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        assertThat(captor.getValue().getRole()).isEqualTo("USER");
    }

    @Test
    void deleteUser_shouldCallDeleteById_whenUserIsUSER() {
        User regularUser = buildUser(FIX_USER_ID, FIX_USER_USERNAME, "USER");
        when(userMapper.findById(FIX_USER_ID)).thenReturn(regularUser);

        userService.deleteUser(FIX_USER_ID);

        verify(userMapper).deleteById(FIX_USER_ID);
    }

    @Test
    void deleteUser_shouldThrowExactMessageAndNotDelete_whenUserIsADMIN() {
        User admin = buildUser(FIX_ADMIN_ID, FIX_ADMIN_USERNAME, "ADMIN");
        when(userMapper.findById(FIX_ADMIN_ID)).thenReturn(admin);

        assertThatThrownBy(() -> userService.deleteUser(FIX_ADMIN_ID))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("不能删除管理员用户");

        verify(userMapper, never()).deleteById(FIX_ADMIN_ID);
    }
}
