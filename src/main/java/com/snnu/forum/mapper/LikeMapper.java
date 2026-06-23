package com.snnu.forum.mapper;

import com.snnu.forum.entity.Like;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface LikeMapper {

    @Insert("INSERT INTO likes (user_id, post_id) VALUES (#{userId}, #{postId})")
    int addLike(@Param("userId") int userId, @Param("postId") int postId);

    @Delete("DELETE FROM likes WHERE user_id = #{userId} AND post_id = #{postId}")
    int removeLike(@Param("userId") int userId, @Param("postId") int postId);

    @Select("SELECT COUNT(*) FROM likes WHERE user_id = #{userId} AND post_id = #{postId}")
    int isLiked(@Param("userId") int userId, @Param("postId") int postId);

    @Select("SELECT l.*, p.title as postTitle, u.username as postUsername, p.created_at as postCreatedAt " +
            "FROM likes l " +
            "JOIN posts p ON l.post_id = p.id " +
            "JOIN users u ON p.user_id = u.id " +
            "WHERE l.user_id = #{userId} " +
            "ORDER BY l.created_at DESC")
    List<Like> findLikesByUserId(@Param("userId") int userId);

    @Select("SELECT COUNT(*) FROM likes WHERE post_id = #{postId}")
    int countLikesByPostId(@Param("postId") int postId);
}