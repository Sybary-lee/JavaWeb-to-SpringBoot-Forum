package com.snnu.forum.mapper;

import com.snnu.forum.entity.Post;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PostMapper {

    @Insert("INSERT INTO posts (user_id, title, content) VALUES (#{userId}, #{title}, #{content})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int save(Post post);

    @Select("SELECT p.*, u.username FROM posts p JOIN users u ON p.user_id = u.id ORDER BY p.created_at DESC")
    List<Post> findAllWithUser();

    @Select("SELECT p.*, u.username FROM posts p JOIN users u ON p.user_id = u.id WHERE p.id = #{id}")
    Post findById(@Param("id") int id);

    @Delete("DELETE FROM posts WHERE id = #{id} AND user_id = #{userId}")
    int delete(@Param("id") int id, @Param("userId") int userId);
}