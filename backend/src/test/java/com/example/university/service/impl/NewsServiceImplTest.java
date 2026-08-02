package com.example.university.service.impl;

import com.example.university.entity.News;
import com.example.university.mapper.NewsMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * §12.2：NewsServiceImpl。
 * 约束见 §7；分页/阅读数契约见 §6；夹具与抽样见 §8。
 */
@ExtendWith(MockitoExtension.class)
class NewsServiceImplTest {

    // §8 固定夹具与分页抽样
    private static final Long FIX_NEWS_ID = 2001L;
    private static final Long FIX_NEWS_ID_2 = 2002L;
    private static final String KEYWORD = "奖学金";
    private static final int PAGE = 3;
    private static final int SIZE = 10;
    private static final int EXPECTED_OFFSET = 20; // (3-1)*10

    @Mock
    private NewsMapper newsMapper;

    @InjectMocks
    private NewsServiceImpl newsService;

    private News news(Long id, String title) {
        News n = new News();
        n.setId(id);
        n.setTitle(title);
        return n;
    }

    // ---- getAllNews：§6 offset 与 Map keys ----

    @Test
    void getAllNews_usesOffsetFromSample_andVerifiesMapperArgs() {
        // §8 抽样 page=3,size=10 → offset=(3-1)*10=20；keyword="奖学金"
        List<News> rows = List.of(news(FIX_NEWS_ID, "t1"), news(FIX_NEWS_ID_2, "t2"));
        when(newsMapper.findAll(eq(KEYWORD), eq(EXPECTED_OFFSET), eq(SIZE))).thenReturn(rows);
        when(newsMapper.countAll(KEYWORD)).thenReturn(42L);

        Map<String, Object> result = newsService.getAllNews(KEYWORD, PAGE, SIZE);

        // 验证传入 Mapper 的 offset 恰为文档期望值 20（而非 page*size=30）
        verify(newsMapper).findAll(KEYWORD, EXPECTED_OFFSET, SIZE);
        verify(newsMapper).countAll(KEYWORD);
        assertThat(result.get("data")).isEqualTo(rows);
        assertThat(result.get("total")).isEqualTo(42L);
        assertThat(result.get("page")).isEqualTo(PAGE);
        assertThat(result.get("size")).isEqualTo(SIZE);
    }

    @Test
    void getAllNews_returnMap_hasExactlyRequiredKeys() {
        // §6：返回 Map keys 恰好 data,total,page,size
        when(newsMapper.findAll(eq(KEYWORD), eq(EXPECTED_OFFSET), eq(SIZE))).thenReturn(List.of());
        when(newsMapper.countAll(KEYWORD)).thenReturn(0L);

        Map<String, Object> result = newsService.getAllNews(KEYWORD, PAGE, SIZE);

        assertThat(result).containsOnlyKeys("data", "total", "page", "size");
    }

    // ---- getNewsById：§6 顺序契约 ----

    @Test
    void getNewsById_incrementsViewCountThenFindsById_inOrder() {
        // §6：先 incrementViewCount 再 findById，须顺序验证
        News stored = news(FIX_NEWS_ID, "详情");
        when(newsMapper.findById(FIX_NEWS_ID)).thenReturn(stored);

        News result = newsService.getNewsById(FIX_NEWS_ID);

        InOrder order = inOrder(newsMapper);
        order.verify(newsMapper).incrementViewCount(FIX_NEWS_ID);
        order.verify(newsMapper).findById(FIX_NEWS_ID);
        assertThat(result).isSameAs(stored);
    }

    // ---- publishNews / deleteNews：委托 ----

    @Test
    void publishNews_delegatesToMapperInsert() {
        News toPublish = news(null, "new");

        newsService.publishNews(toPublish);

        verify(newsMapper).insert(toPublish);
    }

    @Test
    void deleteNews_delegatesToMapperDeleteById() {
        newsService.deleteNews(FIX_NEWS_ID);

        verify(newsMapper).deleteById(FIX_NEWS_ID);
    }
}
