package com.example.university.service.impl;

import com.example.university.entity.Favorite;
import com.example.university.mapper.FavoriteMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * §12.2：FavoriteServiceImpl，逐条落地 §9 FAV-01～FAV-05。
 * 约束见 §7；夹具见 §8。
 */
@ExtendWith(MockitoExtension.class)
class FavoriteServiceImplTest {

    // §8 固定夹具
    private static final Long FIX_USER_ID = 1001L;
    private static final Long FIX_NEWS_ID = 2001L;

    @Mock
    private FavoriteMapper favoriteMapper;

    @InjectMocks
    private FavoriteServiceImpl favoriteService;

    private Favorite existing() {
        Favorite f = new Favorite();
        f.setUserId(FIX_USER_ID);
        f.setNewsId(FIX_NEWS_ID);
        return f;
    }

    // FAV-01：已存在 → addFavorite 零次 insert
    @Test
    void addFavorite_whenAlreadyExists_doesNotInsert() {
        when(favoriteMapper.findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID)).thenReturn(existing());

        favoriteService.addFavorite(FIX_USER_ID, FIX_NEWS_ID);

        verify(favoriteMapper, never()).insert(org.mockito.ArgumentMatchers.any());
    }

    // FAV-02：不存在 → insert 1 次
    @Test
    void addFavorite_whenNotExists_insertsOnce() {
        when(favoriteMapper.findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID)).thenReturn(null);

        favoriteService.addFavorite(FIX_USER_ID, FIX_NEWS_ID);

        verify(favoriteMapper, times(1)).insert(org.mockito.ArgumentMatchers.any(Favorite.class));
    }

    // FAV-03：isFavorite → true
    @Test
    void isFavorite_whenRecordExists_returnsTrue() {
        when(favoriteMapper.findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID)).thenReturn(existing());

        boolean result = favoriteService.isFavorite(FIX_USER_ID, FIX_NEWS_ID);

        assertThat(result).isTrue();
    }

    // FAV-04：isFavorite → false
    @Test
    void isFavorite_whenRecordAbsent_returnsFalse() {
        when(favoriteMapper.findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID)).thenReturn(null);

        boolean result = favoriteService.isFavorite(FIX_USER_ID, FIX_NEWS_ID);

        assertThat(result).isFalse();
    }

    // FAV-05：remove 调用 deleteByUserIdAndNewsId
    @Test
    void removeFavorite_delegatesToDeleteByUserIdAndNewsId() {
        favoriteService.removeFavorite(FIX_USER_ID, FIX_NEWS_ID);

        verify(favoriteMapper).deleteByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID);
    }
}
