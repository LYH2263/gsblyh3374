package com.example.university.service;

import com.example.university.entity.User;
import java.util.List;

public interface UserService {
    User login(String username, String password);
    void register(User user);
    User getUserById(Long id);
    void updateUser(User user);
    void deleteUser(Long id);
    List<User> getAllUsers();
}
