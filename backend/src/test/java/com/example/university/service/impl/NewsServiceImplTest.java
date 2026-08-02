package com.example.university.service.impl;

import com.example.university.entity.News;
import com.example.university.mapper.NewsMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NewsServiceImplTest {

    private static final Long FIX_NEWS_ID = 2001L;
    private static final Long FIX_NEWS_ID_2 = 2002L;
    private static final String FIX_KEYWORD = "奖学金";
    private static final int FIX_PAGE = 3;
    private static final int FIX_SIZE = 10;
    private static final int FIX_OFFSET = 20;

    @Mock
    private NewsMapper newsMapper;

    @InjectMocks
    private NewsServiceImpl newsService;

    private News fixNews;

    @BeforeEach
    void setUp() {
        fixNews = new News();
        fixNews.setId(FIX_NEWS_ID);
        fixNews.setTitle("奖学金评定结果公示");
        fixNews.setContent("content");
        fixNews.setViewCount(0);
    }

    @Test
    @DisplayName("getAllNews: page=3,size=10 时 offset=20，返回 Map 恰含 data/total/page/size")
    void getAllNewsUsesComputedOffsetAndExactMapKeys() {
        News second = new News();
        second.setId(FIX_NEWS_ID_2);
        List<News> newsList = List.of(fixNews, second);
        when(newsMapper.findAll(FIX_KEYWORD, FIX_OFFSET, FIX_SIZE)).thenReturn(newsList);
        when(newsMapper.countAll(FIX_KEYWORD)).thenReturn(42L);

        Map<String, Object> result = newsService.getAllNews(FIX_KEYWORD, FIX_PAGE, FIX_SIZE);

        verify(newsMapper).findAll(FIX_KEYWORD, FIX_OFFSET, FIX_SIZE);
        verify(newsMapper).countAll(FIX_KEYWORD);
        assertThat(result).containsOnlyKeys("data", "total", "page", "size");
        assertThat(result.get("data")).isEqualTo(newsList);
        assertThat(result.get("total")).isEqualTo(42L);
        assertThat(result.get("page")).isEqualTo(FIX_PAGE);
        assertThat(result.get("size")).isEqualTo(FIX_SIZE);
    }

    @Test
    @DisplayName("getNewsById: 先 incrementViewCount 再 findById，并返回查询结果")
    void getNewsByIdIncrementsViewCountBeforeFind() {
        when(newsMapper.findById(FIX_NEWS_ID)).thenReturn(fixNews);

        News result = newsService.getNewsById(FIX_NEWS_ID);

        InOrder inOrder = inOrder(newsMapper);
        inOrder.verify(newsMapper).incrementViewCount(FIX_NEWS_ID);
        inOrder.verify(newsMapper).findById(FIX_NEWS_ID);
        assertThat(result).isSameAs(fixNews);
    }

    @Test
    @DisplayName("publishNews: 委托 NewsMapper.insert")
    void publishNewsDelegatesToInsert() {
        newsService.publishNews(fixNews);

        verify(newsMapper).insert(fixNews);
    }

    @Test
    @DisplayName("deleteNews: 委托 NewsMapper.deleteById")
    void deleteNewsDelegatesToDeleteById() {
        newsService.deleteNews(FIX_NEWS_ID);

        verify(newsMapper).deleteById(FIX_NEWS_ID);
    }
}
