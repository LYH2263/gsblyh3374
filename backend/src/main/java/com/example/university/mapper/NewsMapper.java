package com.example.university.mapper;

import com.example.university.entity.News;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface NewsMapper {
    News findById(@Param("id") Long id);
    List<News> findAll(@Param("keyword") String keyword, @Param("offset") int offset, @Param("limit") int limit);
    long countAll(@Param("keyword") String keyword);
    List<News> findByAuthorId(@Param("authorId") Long authorId);
    void insert(News news);
    void update(News news);
    void deleteById(@Param("id") Long id);
    void incrementViewCount(@Param("id") Long id);
}
