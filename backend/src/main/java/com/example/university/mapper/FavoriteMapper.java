package com.example.university.mapper;

import com.example.university.entity.Favorite;
import com.example.university.entity.News;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface FavoriteMapper {
    void insert(Favorite favorite);
    void deleteByUserIdAndNewsId(@Param("userId") Long userId, @Param("newsId") Long newsId);
    Favorite findByUserIdAndNewsId(@Param("userId") Long userId, @Param("newsId") Long newsId);
    List<News> findFavoritesByUserId(Long userId);
}
