package com.example.university.service;

import com.example.university.entity.News;
import java.util.List;
import java.util.Map;

public interface NewsService {
    Map<String, Object> getAllNews(String keyword, int page, int size);
    News getNewsById(Long id);
    List<News> getNewsByAuthorId(Long authorId);
    void publishNews(News news);
    void updateNews(News news);
    void deleteNews(Long id);
}
