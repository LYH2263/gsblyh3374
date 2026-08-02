package com.example.university.service;

import com.example.university.entity.Comment;
import java.util.List;

public interface CommentService {
    List<Comment> getCommentsByNewsId(Long newsId);
    List<Comment> getCommentsByUserId(Long userId);
    void addComment(Comment comment);
    void deleteComment(Long id);
}
