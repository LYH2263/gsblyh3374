package com.example.university.service.impl;

import com.example.university.entity.Comment;
import com.example.university.mapper.CommentMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

    @Test
    @DisplayName("CMT-01: getCommentsByNewsId 委托 findByNewsId 并返回列表")
    void getCommentsByNewsIdDelegatesToFindByNewsId() {
        Comment comment = new Comment();
        comment.setId(FIX_COMMENT_ID);
        comment.setNewsId(FIX_NEWS_ID);
        comment.setUserId(FIX_USER_ID);
        comment.setContent("资讯很有用");
        when(commentMapper.findByNewsId(FIX_NEWS_ID)).thenReturn(List.of(comment));

        List<Comment> result = commentService.getCommentsByNewsId(FIX_NEWS_ID);

        verify(commentMapper).findByNewsId(FIX_NEWS_ID);
        assertThat(result).containsExactly(comment);
    }

    @Test
    @DisplayName("CMT-02: addComment 委托 insert")
    void addCommentDelegatesToInsert() {
        Comment comment = new Comment();
        comment.setNewsId(FIX_NEWS_ID);
        comment.setUserId(FIX_USER_ID);
        comment.setContent("资讯很有用");

        commentService.addComment(comment);

        verify(commentMapper).insert(comment);
    }

    @Test
    @DisplayName("CMT-03: deleteComment 委托 deleteById")
    void deleteCommentDelegatesToDeleteById() {
        commentService.deleteComment(FIX_COMMENT_ID);

        verify(commentMapper).deleteById(FIX_COMMENT_ID);
    }
}
