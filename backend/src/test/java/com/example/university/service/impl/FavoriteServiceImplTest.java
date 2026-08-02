package com.example.university.service.impl;

import com.example.university.entity.Favorite;
import com.example.university.mapper.FavoriteMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceImplTest {

    private static final Long FIX_USER_ID = 1001L;
    private static final Long FIX_NEWS_ID = 2001L;
    private static final Long FIX_NEWS_ID_2 = 2002L;

    @Mock
    private FavoriteMapper favoriteMapper;

    @InjectMocks
    private FavoriteServiceImpl favoriteService;

    @Test
    @DisplayName("FAV-01: 收藏已存在时 addFavorite 不执行 insert")
    void addFavoriteWhenExistsNeverInserts() {
        Favorite existing = new Favorite();
        existing.setUserId(FIX_USER_ID);
        existing.setNewsId(FIX_NEWS_ID);
        when(favoriteMapper.findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID)).thenReturn(existing);

        favoriteService.addFavorite(FIX_USER_ID, FIX_NEWS_ID);

        verify(favoriteMapper, never()).insert(any(Favorite.class));
    }

    @Test
    @DisplayName("FAV-02: 收藏不存在时 addFavorite 执行 1 次 insert 且字段正确")
    void addFavoriteWhenNotExistsInsertsOnce() {
        when(favoriteMapper.findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID)).thenReturn(null);

        favoriteService.addFavorite(FIX_USER_ID, FIX_NEWS_ID);

        ArgumentCaptor<Favorite> captor = ArgumentCaptor.forClass(Favorite.class);
        verify(favoriteMapper).insert(captor.capture());
        assertThat(captor.getValue().getUserId()).isEqualTo(FIX_USER_ID);
        assertThat(captor.getValue().getNewsId()).isEqualTo(FIX_NEWS_ID);
    }

    @Test
    @DisplayName("FAV-03: 记录存在时 isFavorite 返回 true")
    void isFavoriteReturnsTrueWhenExists() {
        Favorite existing = new Favorite();
        existing.setUserId(FIX_USER_ID);
        existing.setNewsId(FIX_NEWS_ID);
        when(favoriteMapper.findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID)).thenReturn(existing);

        boolean result = favoriteService.isFavorite(FIX_USER_ID, FIX_NEWS_ID);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("FAV-04: 记录不存在时 isFavorite 返回 false")
    void isFavoriteReturnsFalseWhenNotExists() {
        when(favoriteMapper.findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID_2)).thenReturn(null);

        boolean result = favoriteService.isFavorite(FIX_USER_ID, FIX_NEWS_ID_2);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("FAV-05: removeFavorite 调用 deleteByUserIdAndNewsId")
    void removeFavoriteDelegatesToDeleteByUserIdAndNewsId() {
        favoriteService.removeFavorite(FIX_USER_ID, FIX_NEWS_ID);

        verify(favoriteMapper).deleteByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID);
    }
}
