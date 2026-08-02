package com.example.university.service.impl;

import com.example.university.entity.Favorite;
import com.example.university.entity.News;
import com.example.university.mapper.FavoriteMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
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

    @Test
    void addFavorite_FAV01_shouldNotInsert_whenAlreadyFavorited() {
        Favorite existing = new Favorite();
        existing.setUserId(FIX_USER_ID);
        existing.setNewsId(FIX_NEWS_ID);
        when(favoriteMapper.findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID)).thenReturn(existing);

        favoriteService.addFavorite(FIX_USER_ID, FIX_NEWS_ID);

        verify(favoriteMapper, times(1)).findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID);
        verify(favoriteMapper, never()).insert(any(Favorite.class));
    }

    @Test
    void addFavorite_FAV02_shouldInsertOnce_whenNotFavorited() {
        when(favoriteMapper.findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID)).thenReturn(null);

        favoriteService.addFavorite(FIX_USER_ID, FIX_NEWS_ID);

        verify(favoriteMapper, times(1)).findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID);
        ArgumentCaptor<Favorite> captor = ArgumentCaptor.forClass(Favorite.class);
        verify(favoriteMapper, times(1)).insert(captor.capture());
        Favorite inserted = captor.getValue();
        assertThat(inserted.getUserId()).isEqualTo(FIX_USER_ID);
        assertThat(inserted.getNewsId()).isEqualTo(FIX_NEWS_ID);
    }

    @Test
    void isFavorite_FAV03_shouldReturnTrue_whenRecordExists() {
        Favorite existing = new Favorite();
        existing.setUserId(FIX_USER_ID);
        existing.setNewsId(FIX_NEWS_ID);
        when(favoriteMapper.findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID)).thenReturn(existing);

        boolean result = favoriteService.isFavorite(FIX_USER_ID, FIX_NEWS_ID);

        assertThat(result).isTrue();
        verify(favoriteMapper, times(1)).findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID);
    }

    @Test
    void isFavorite_FAV04_shouldReturnFalse_whenRecordMissing() {
        when(favoriteMapper.findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID)).thenReturn(null);

        boolean result = favoriteService.isFavorite(FIX_USER_ID, FIX_NEWS_ID);

        assertThat(result).isFalse();
        verify(favoriteMapper, times(1)).findByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID);
    }

    @Test
    void removeFavorite_FAV05_shouldCallDeleteByUserIdAndNewsId() {
        favoriteService.removeFavorite(FIX_USER_ID, FIX_NEWS_ID);

        verify(favoriteMapper, times(1)).deleteByUserIdAndNewsId(FIX_USER_ID, FIX_NEWS_ID);
    }

    @Test
    void getFavoritesByUserId_shouldDelegateToMapper() {
        News news = new News();
        news.setId(FIX_NEWS_ID);
        List<News> expected = Collections.singletonList(news);
        when(favoriteMapper.findFavoritesByUserId(FIX_USER_ID)).thenReturn(expected);

        List<News> result = favoriteService.getFavoritesByUserId(FIX_USER_ID);

        assertThat(result).isEqualTo(expected);
        verify(favoriteMapper, times(1)).findFavoritesByUserId(FIX_USER_ID);
    }
}
