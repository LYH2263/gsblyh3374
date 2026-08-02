package com.example.university.mapper;

import com.example.university.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CommentMapper {
    List<Comment> findByNewsId(@Param("newsId") Long newsId);
    List<Comment> findByUserId(@Param("userId") Long userId);
    void insert(Comment comment);
    void deleteById(@Param("id") Long id);
}
