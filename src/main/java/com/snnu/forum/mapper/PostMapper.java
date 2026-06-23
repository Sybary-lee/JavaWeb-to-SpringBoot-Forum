package com.snnu.forum.mapper;

import com.snnu.forum.entity.Post;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PostMapper {

    @Insert("INSERT INTO posts (user_id, title, content) VALUES (#{userId}, #{title}, #{content})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int save(Post post);

    // 新增：更新帖子
    @Update("UPDATE posts SET title = #{title}, content = #{content}, updated_at = GETDATE() WHERE id = #{id} AND user_id = #{userId}")
    int update(Post post);

    @Select("SELECT p.id, p.user_id as userId, p.title, p.content, p.created_at as createdAt, u.username, " +
            "ISNULL((SELECT COUNT(*) FROM likes WHERE post_id = p.id), 0) as likeCount, " +
            "ISNULL((SELECT COUNT(*) FROM favorites WHERE post_id = p.id), 0) as favoriteCount " +
            "FROM posts p JOIN users u ON p.user_id = u.id " +
            "ORDER BY p.created_at DESC")
    List<Post> findAllWithUser();

    @Select("SELECT p.id, p.user_id as userId, p.title, p.content, p.created_at as createdAt, u.username, " +
            "ISNULL((SELECT COUNT(*) FROM likes WHERE post_id = p.id), 0) as likeCount, " +
            "ISNULL((SELECT COUNT(*) FROM favorites WHERE post_id = p.id), 0) as favoriteCount " +
            "FROM posts p JOIN users u ON p.user_id = u.id " +
            "WHERE p.id = #{id}")
    Post findById(@Param("id") int id);

    @Delete("DELETE FROM posts WHERE id = #{id} AND user_id = #{userId}")
    int delete(@Param("id") int id, @Param("userId") int userId);

    @Select("SELECT p.id, p.user_id as userId, p.title, p.content, p.created_at as createdAt, u.username, " +
            "ISNULL((SELECT COUNT(*) FROM likes WHERE post_id = p.id), 0) as likeCount, " +
            "ISNULL((SELECT COUNT(*) FROM favorites WHERE post_id = p.id), 0) as favoriteCount " +
            "FROM posts p JOIN users u ON p.user_id = u.id " +
            "WHERE p.user_id = #{userId} " +
            "ORDER BY p.created_at DESC")
    List<Post> findByUserId(@Param("userId") int userId);
}
/*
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
}*/
