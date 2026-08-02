package com.example.university.service.impl;

import com.example.university.entity.News;
import com.example.university.mapper.NewsMapper;
import com.example.university.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NewsServiceImpl implements NewsService {
    @Autowired
    private NewsMapper newsMapper;

    @Override
    public Map<String, Object> getAllNews(String keyword, int page, int size) {
        int offset = (page - 1) * size;
        List<News> newsList = newsMapper.findAll(keyword, offset, size);
        long total = newsMapper.countAll(keyword);
        
        Map<String, Object> result = new HashMap<>();
        result.put("data", newsList);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        return result;
    }

    @Override
    public News getNewsById(Long id) {
        newsMapper.incrementViewCount(id);
        return newsMapper.findById(id);
    }

    @Override
    public List<News> getNewsByAuthorId(Long authorId) {
        return newsMapper.findByAuthorId(authorId);
    }

    @Override
    public void publishNews(News news) {
        newsMapper.insert(news);
    }

    @Override
    public void updateNews(News news) {
        newsMapper.update(news);
    }

    @Override
    public void deleteNews(Long id) {
        newsMapper.deleteById(id);
    }
}
