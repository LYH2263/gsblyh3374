package com.example.university.service.impl;

import com.example.university.entity.Comment;
import com.example.university.mapper.CommentMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

    private static final Long FIX_COMMENT_ID = 3001L;
    private static final Long FIX_USER_ID = 1001L;
    private static final Long FIX_NEWS_ID = 2001L;

    @Mock
    private CommentMapper commentMapper;

    @InjectMocks
    private CommentServiceImpl commentService;

    @Test
    void getCommentsByNewsId_CMT01_shouldDelegateToMapper() {
        Comment comment = buildComment(FIX_COMMENT_ID);
        List<Comment> expected = Collections.singletonList(comment);
        when(commentMapper.findByNewsId(FIX_NEWS_ID)).thenReturn(expected);

        List<Comment> result = commentService.getCommentsByNewsId(FIX_NEWS_ID);

        assertThat(result).isEqualTo(expected);
        verify(commentMapper, times(1)).findByNewsId(FIX_NEWS_ID);
    }

    @Test
    void getCommentsByUserId_CMT01_shouldDelegateToMapper() {
        Comment comment = buildComment(FIX_COMMENT_ID);
        List<Comment> expected = Collections.singletonList(comment);
        when(commentMapper.findByUserId(FIX_USER_ID)).thenReturn(expected);

        List<Comment> result = commentService.getCommentsByUserId(FIX_USER_ID);

        assertThat(result).isEqualTo(expected);
        verify(commentMapper, times(1)).findByUserId(FIX_USER_ID);
    }

    @Test
    void addComment_CMT02_shouldDelegateToInsert() {
        Comment comment = buildComment(FIX_COMMENT_ID);

        commentService.addComment(comment);

        verify(commentMapper, times(1)).insert(comment);
    }

    @Test
    void deleteComment_CMT03_shouldDelegateToDeleteById() {
        commentService.deleteComment(FIX_COMMENT_ID);

        verify(commentMapper, times(1)).deleteById(FIX_COMMENT_ID);
    }

    private Comment buildComment(Long id) {
        Comment comment = new Comment();
        comment.setId(id);
        comment.setContent("评论内容");
        comment.setUserId(FIX_USER_ID);
        comment.setNewsId(FIX_NEWS_ID);
        return comment;
    }
}
