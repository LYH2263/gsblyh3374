package com.example.university.controller;

import com.example.university.common.ApiResponse;
import com.example.university.entity.News;
import com.example.university.service.NewsService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/news")
public class NewsController {
    @Autowired
    private NewsService newsService;

    @GetMapping
    public ApiResponse<Map<String, Object>> getAllNews(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ApiResponse.success(newsService.getAllNews(keyword, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<News> getNewsById(@PathVariable Long id) {
        return ApiResponse.success(newsService.getNewsById(id));
    }

    @GetMapping("/author/{authorId}")
    public ApiResponse<List<News>> getNewsByAuthorId(@PathVariable Long authorId) {
        return ApiResponse.success(newsService.getNewsByAuthorId(authorId));
    }

    @PostMapping
    public ApiResponse<Void> publishNews(@Valid @RequestBody News news) {
        newsService.publishNews(news);
        return ApiResponse.success(null);
    }

    @PutMapping
    public ApiResponse<Void> updateNews(@Valid @RequestBody News news) {
        newsService.updateNews(news);
        return ApiResponse.success(null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteNews(@PathVariable Long id) {
        newsService.deleteNews(id);
        return ApiResponse.success(null);
    }
}
