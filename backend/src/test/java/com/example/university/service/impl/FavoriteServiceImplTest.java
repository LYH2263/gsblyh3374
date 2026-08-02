package com.example.university.service.impl;

import com.example.university.entity.Favorite;
import com.example.university.mapper.FavoriteMapper;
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

    @Mock
    private FavoriteMapper favoriteMapper;

    @InjectMocks
    private FavoriteServiceImpl favoriteService;

    private Favorite buildFavorite(Long userId, Long newsId) {
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setNewsId(newsId);
        return favorite;
    }

    @Test
    void addFavorite_FAV01_shouldNotInsert_whenAlreadyFavorited() {
        when(favoriteMapper.findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID))
                .thenReturn(buildFavorite(FIX_USER_ID, FIX_NEWS_ID));

        favoriteService.addFavorite(FIX_USER_ID, FIX_NEWS_ID);

        verify(favoriteMapper).findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID);
        verify(favoriteMapper, never()).insert(any(Favorite.class));
    }

    @Test
    void addFavorite_FAV02_shouldInsertOnce_whenNotYetFavorited() {
        when(favoriteMapper.findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID)).thenReturn(null);

        favoriteService.addFavorite(FIX_USER_ID, FIX_NEWS_ID);

        ArgumentCaptor<Favorite> captor = ArgumentCaptor.forClass(Favorite.class);
        verify(favoriteMapper).insert(captor.capture());
        Favorite inserted = captor.getValue();
        assertThat(inserted.getUserId()).isEqualTo(FIX_USER_ID);
        assertThat(inserted.getNewsId()).isEqualTo(FIX_NEWS_ID);
        verify(favoriteMapper).findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID);
    }

    @Test
    void isFavorite_FAV03_shouldReturnTrue_whenFavoriteExists() {
        when(favoriteMapper.findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID))
                .thenReturn(buildFavorite(FIX_USER_ID, FIX_NEWS_ID));

        boolean result = favoriteService.isFavorite(FIX_USER_ID, FIX_NEWS_ID);

        assertThat(result).isTrue();
        verify(favoriteMapper).findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID);
    }

    @Test
    void isFavorite_FAV04_shouldReturnFalse_whenFavoriteDoesNotExist() {
        when(favoriteMapper.findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID)).thenReturn(null);

        boolean result = favoriteService.isFavorite(FIX_USER_ID, FIX_NEWS_ID);

        assertThat(result).isFalse();
        verify(favoriteMapper).findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID);
    }

    @Test
    void removeFavorite_FAV05_shouldCallDeleteByUserIdAndNewsId() {
        favoriteService.removeFavorite(FIX_USER_ID, FIX_NEWS_ID);

        verify(favoriteMapper).deleteByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID);
    }
}
