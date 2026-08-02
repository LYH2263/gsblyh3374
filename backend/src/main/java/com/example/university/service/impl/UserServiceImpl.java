package com.example.university.service.impl;

import com.example.university.entity.User;
import com.example.university.mapper.UserMapper;
import com.example.university.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;

    @Override
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    @Override
    public void register(User user) {
        if (userMapper.findByUsername(user.getUsername()) != null) {
            throw new RuntimeException("用户名已存在");
        }
        // 设置默认角色
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("USER");
        }
        userMapper.insert(user);
    }

    @Override
    public User getUserById(Long id) {
        return userMapper.findById(id);
    }

    @Override
    public void updateUser(User user) {
        userMapper.update(user);
    }

    @Override
    public void deleteUser(Long id) {
        User user = userMapper.findById(id);
        if (user != null && "ADMIN".equals(user.getRole())) {
            throw new RuntimeException("不能删除管理员用户");
        }
        userMapper.deleteById(id);
    }

    @Override
    public List<User> getAllUsers() {
        return userMapper.findAll();
    }
}
