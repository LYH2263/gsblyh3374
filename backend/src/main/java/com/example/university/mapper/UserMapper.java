package com.example.university.mapper;

import com.example.university.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface UserMapper {
    User findById(@Param("id") Long id);
    User findByUsername(@Param("username") String username);
    void insert(User user);
    void update(User user);
    void deleteById(@Param("id") Long id);
    List<User> findAll();
}
