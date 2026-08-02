package com.example.university.service.impl;

import com.example.university.entity.News;
import com.example.university.mapper.NewsMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NewsServiceImplTest {

    private static final Long FIX_NEWS_ID = 2001L;
    private static final String KEYWORD = "奖学金";
    private static final int PAGE = 3;
    private static final int SIZE = 10;
    private static final int EXPECTED_OFFSET = 20;

    @Mock
    private NewsMapper newsMapper;

    @InjectMocks
    private NewsServiceImpl newsService;

    private News buildNews(Long id, String title) {
        News news = new News();
        news.setId(id);
        news.setTitle(title);
        news.setContent("content-" + id);
        news.setViewCount(0);
        return news;
    }

    @Test
    void getAllNews_shouldPassExpectedOffsetAndReturnExactlyFourMapKeys() {
        News item = buildNews(FIX_NEWS_ID, "奖学金评定通知");
        List<News> newsList = Collections.singletonList(item);
        when(newsMapper.findAll(KEYWORD, EXPECTED_OFFSET, SIZE)).thenReturn(newsList);
        when(newsMapper.countAll(KEYWORD)).thenReturn(1L);

        Map<String, Object> result = newsService.getAllNews(KEYWORD, PAGE, SIZE);

        assertThat(result).containsOnlyKeys("data", "total", "page", "size");
        assertThat(result.get("data")).isEqualTo(newsList);
        assertThat(result.get("total")).isEqualTo(1L);
        assertThat(result.get("page")).isEqualTo(PAGE);
        assertThat(result.get("size")).isEqualTo(SIZE);

        verify(newsMapper).findAll(KEYWORD, EXPECTED_OFFSET, SIZE);
        verify(newsMapper).countAll(KEYWORD);
    }

    @Test
    void getNewsById_shouldIncrementViewCountBeforeFindById() {
        News news = buildNews(FIX_NEWS_ID, "奖学金评定通知");
        when(newsMapper.findById(FIX_NEWS_ID)).thenReturn(news);

        News result = newsService.getNewsById(FIX_NEWS_ID);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(FIX_NEWS_ID);

        InOrder inOrder = inOrder(newsMapper);
        inOrder.verify(newsMapper).incrementViewCount(FIX_NEWS_ID);
        inOrder.verify(newsMapper).findById(FIX_NEWS_ID);
    }

    @Test
    void publishNews_shouldDelegateToMapperInsert() {
        News news = buildNews(null, "新发布的资讯");

        newsService.publishNews(news);

        ArgumentCaptor<News> captor = ArgumentCaptor.forClass(News.class);
        verify(newsMapper).insert(captor.capture());
        assertThat(captor.getValue().getTitle()).isEqualTo("新发布的资讯");
    }

    @Test
    void deleteNews_shouldDelegateToMapperDeleteById() {
        newsService.deleteNews(FIX_NEWS_ID);

        verify(newsMapper).deleteById(eq(FIX_NEWS_ID));
    }
}
