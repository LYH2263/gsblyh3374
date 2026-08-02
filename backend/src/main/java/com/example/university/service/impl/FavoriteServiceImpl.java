package com.example.university.service.impl;

import com.example.university.entity.Favorite;
import com.example.university.entity.News;
import com.example.university.mapper.FavoriteMapper;
import com.example.university.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FavoriteServiceImpl implements FavoriteService {
    @Autowired
    private FavoriteMapper favoriteMapper;

    @Override
    public void addFavorite(Long userId, Long newsId) {
        if (favoriteMapper.findByUserIdAndNewsId(userId, newsId) == null) {
            Favorite favorite = new Favorite();
            favorite.setUserId(userId);
            favorite.setNewsId(newsId);
            favoriteMapper.insert(favorite);
        }
    }

    @Override
    public void removeFavorite(Long userId, Long newsId) {
        favoriteMapper.deleteByUserIdAndNewsId(userId, newsId);
    }

    @Override
    public boolean isFavorite(Long userId, Long newsId) {
        return favoriteMapper.findByUserIdAndNewsId(userId, newsId) != null;
    }

    @Override
    public List<News> getFavoritesByUserId(Long userId) {
        return favoriteMapper.findFavoritesByUserId(userId);
    }
}
