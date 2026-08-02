package com.example.university.service.impl;

import com.example.university.entity.Comment;
import com.example.university.mapper.CommentMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

    private static final Long FIX_USER_ID = 1001L;
    private static final Long FIX_NEWS_ID = 2001L;
    private static final Long FIX_COMMENT_ID = 3001L;

    @Mock
    private CommentMapper commentMapper;

    @InjectMocks
    private CommentServiceImpl commentService;

    private Comment buildComment(Long id, Long userId, Long newsId, String content) {
        Comment comment = new Comment();
        comment.setId(id);
        comment.setUserId(userId);
        comment.setNewsId(newsId);
        comment.setContent(content);
        return comment;
    }

    @Test
    void getCommentsByNewsId_CMT01_shouldReturnListFromMapper() {
        List<Comment> comments = Collections.singletonList(
                buildComment(FIX_COMMENT_ID, FIX_USER_ID, FIX_NEWS_ID, "好资讯"));
        when(commentMapper.findByNewsId(FIX_NEWS_ID)).thenReturn(comments);

        List<Comment> result = commentService.getCommentsByNewsId(FIX_NEWS_ID);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(FIX_COMMENT_ID);
        assertThat(result.get(0).getContent()).isEqualTo("好资讯");
        verify(commentMapper).findByNewsId(FIX_NEWS_ID);
    }

    @Test
    void getCommentsByUserId_CMT01_shouldReturnListFromMapper() {
        List<Comment> comments = Collections.singletonList(
                buildComment(FIX_COMMENT_ID, FIX_USER_ID, FIX_NEWS_ID, "我的评论"));
        when(commentMapper.findByUserId(FIX_USER_ID)).thenReturn(comments);

        List<Comment> result = commentService.getCommentsByUserId(FIX_USER_ID);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUserId()).isEqualTo(FIX_USER_ID);
        verify(commentMapper).findByUserId(FIX_USER_ID);
    }

    @Test
    void addComment_CMT02_shouldDelegateToMapperInsert() {
        Comment comment = buildComment(null, FIX_USER_ID, FIX_NEWS_ID, "新增评论");

        commentService.addComment(comment);

        ArgumentCaptor<Comment> captor = ArgumentCaptor.forClass(Comment.class);
        verify(commentMapper).insert(captor.capture());
        assertThat(captor.getValue().getContent()).isEqualTo("新增评论");
        assertThat(captor.getValue().getUserId()).isEqualTo(FIX_USER_ID);
        assertThat(captor.getValue().getNewsId()).isEqualTo(FIX_NEWS_ID);
    }

    @Test
    void deleteComment_CMT03_shouldDelegateToMapperDeleteById() {
        commentService.deleteComment(FIX_COMMENT_ID);

        verify(commentMapper).deleteById(FIX_COMMENT_ID);
    }
}
