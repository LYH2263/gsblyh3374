package com.example.university.service;

import com.example.university.entity.Favorite;
import com.example.university.entity.News;
import java.util.List;

public interface FavoriteService {
    void addFavorite(Long userId, Long newsId);
    void removeFavorite(Long userId, Long newsId);
    boolean isFavorite(Long userId, Long newsId);
    List<News> getFavoritesByUserId(Long userId);
}
