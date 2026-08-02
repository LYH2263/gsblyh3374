package com.example.university.controller;

import com.example.university.common.ApiResponse;
import com.example.university.entity.User;
import com.example.university.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody User loginUser) {
        User user = userService.login(loginUser.getUsername(), loginUser.getPassword());
        Map<String, Object> result = new HashMap<>();
        if (user != null) {
            result.put("success", true);
            result.put("user", user);
            return ApiResponse.success(result);
        } else {
            result.put("success", false);
            result.put("message", "用户名或密码错误");
            // Here we return success(result) because the frontend expects 200 OK with success=false in body
            // Alternatively we could return error(401, ...) but that would change frontend logic significantly
            return ApiResponse.success(result);
        }
    }

    @PostMapping("/register")
    public ApiResponse<Map<String, Object>> register(@Valid @RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        try {
            userService.register(user);
            result.put("success", true);
            return ApiResponse.success(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", e.getMessage());
            return ApiResponse.success(result);
        }
    }
}
