package com.example.university.service.impl;

import com.example.university.entity.Comment;
import com.example.university.mapper.CommentMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * §12.2（可选）：CommentServiceImpl 最小单测 CMT-01～CMT-03。
 * 约束见 §7；夹具见 §8。
 */
@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

    // §8 固定夹具
    private static final Long FIX_NEWS_ID = 2001L;
    private static final Long FIX_COMMENT_ID = 3001L;

    @Mock
    private CommentMapper commentMapper;

    @InjectMocks
    private CommentServiceImpl commentService;

    // CMT-01：按 newsId 查询委托
    @Test
    void getCommentsByNewsId_delegatesToMapper() {
        List<Comment> rows = List.of(new Comment());
        when(commentMapper.findByNewsId(FIX_NEWS_ID)).thenReturn(rows);

        List<Comment> result = commentService.getCommentsByNewsId(FIX_NEWS_ID);

        assertThat(result).isSameAs(rows);
        verify(commentMapper).findByNewsId(FIX_NEWS_ID);
    }

    // CMT-02：insert 委托
    @Test
    void addComment_delegatesToMapperInsert() {
        Comment comment = new Comment();

        commentService.addComment(comment);

        verify(commentMapper).insert(comment);
    }

    // CMT-03：deleteById 委托
    @Test
    void deleteComment_delegatesToMapperDeleteById() {
        commentService.deleteComment(FIX_COMMENT_ID);

        verify(commentMapper).deleteById(FIX_COMMENT_ID);
    }
}
