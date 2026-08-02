package com.example.university.controller;

import com.example.university.entity.News;
import com.example.university.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    @Autowired
    private FavoriteService favoriteService;

    @PostMapping
    public void addFavorite(@RequestBody Map<String, Long> payload) {
        favoriteService.addFavorite(payload.get("userId"), payload.get("newsId"));
    }

    @DeleteMapping
    public void removeFavorite(@RequestParam Long userId, @RequestParam Long newsId) {
        favoriteService.removeFavorite(userId, newsId);
    }

    @GetMapping("/check")
    public boolean isFavorite(@RequestParam Long userId, @RequestParam Long newsId) {
        return favoriteService.isFavorite(userId, newsId);
    }

    @GetMapping("/user/{userId}")
    public List<News> getFavoritesByUserId(@PathVariable Long userId) {
        return favoriteService.getFavoritesByUserId(userId);
    }
}
