package com.example.university.service.impl;

import com.example.university.entity.News;
import com.example.university.mapper.NewsMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NewsServiceImplTest {

    private static final Long FIX_NEWS_ID = 2001L;
    private static final Long FIX_NEWS_ID_2 = 2002L;
    private static final Long FIX_AUTHOR_ID = 1002L;
    private static final String FIX_KEYWORD = "奖学金";

    @Mock
    private NewsMapper newsMapper;

    @InjectMocks
    private NewsServiceImpl newsService;

    @Test
    void getAllNews_shouldUseOffset20_whenPage3Size10() {
        int page = 3;
        int size = 10;
        int expectedOffset = 20;
        List<News> newsList = Collections.singletonList(buildNews(FIX_NEWS_ID));
        when(newsMapper.findAll(FIX_KEYWORD, expectedOffset, size)).thenReturn(newsList);
        when(newsMapper.countAll(FIX_KEYWORD)).thenReturn(1L);

        Map<String, Object> result = newsService.getAllNews(FIX_KEYWORD, page, size);

        verify(newsMapper, times(1)).findAll(FIX_KEYWORD, expectedOffset, size);
        verify(newsMapper, times(1)).countAll(FIX_KEYWORD);
        assertThat(result).containsOnlyKeys("data", "total", "page", "size");
        assertThat(result.get("data")).isEqualTo(newsList);
        assertThat(result.get("total")).isEqualTo(1L);
        assertThat(result.get("page")).isEqualTo(page);
        assertThat(result.get("size")).isEqualTo(size);
    }

    @Test
    void getNewsById_shouldIncrementViewCountBeforeFindById() {
        News news = buildNews(FIX_NEWS_ID);
        when(newsMapper.findById(FIX_NEWS_ID)).thenReturn(news);

        News result = newsService.getNewsById(FIX_NEWS_ID);

        InOrder inOrder = inOrder(newsMapper);
        inOrder.verify(newsMapper, times(1)).incrementViewCount(FIX_NEWS_ID);
        inOrder.verify(newsMapper, times(1)).findById(FIX_NEWS_ID);
        assertThat(result).isSameAs(news);
    }

    @Test
    void getNewsById_shouldReturnNull_whenNewsNotFound() {
        when(newsMapper.findById(FIX_NEWS_ID_2)).thenReturn(null);

        News result = newsService.getNewsById(FIX_NEWS_ID_2);

        InOrder inOrder = inOrder(newsMapper);
        inOrder.verify(newsMapper, times(1)).incrementViewCount(FIX_NEWS_ID_2);
        inOrder.verify(newsMapper, times(1)).findById(FIX_NEWS_ID_2);
        assertThat(result).isNull();
    }

    @Test
    void publishNews_shouldDelegateToInsert() {
        News news = buildNews(FIX_NEWS_ID);

        newsService.publishNews(news);

        verify(newsMapper, times(1)).insert(news);
    }

    @Test
    void deleteNews_shouldDelegateToDeleteById() {
        newsService.deleteNews(FIX_NEWS_ID);

        verify(newsMapper, times(1)).deleteById(FIX_NEWS_ID);
    }

    private News buildNews(Long id) {
        News news = new News();
        news.setId(id);
        news.setTitle("奖学金评定通知");
        news.setContent("正文内容");
        news.setAuthorId(FIX_AUTHOR_ID);
        return news;
    }
}
