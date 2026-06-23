package com.snnu.forum.mapper;

import com.snnu.forum.entity.Favorite;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FavoriteMapper {

    @Insert("INSERT INTO favorites (user_id, post_id) VALUES (#{userId}, #{postId})")
    int addFavorite(@Param("userId") int userId, @Param("postId") int postId);

    @Delete("DELETE FROM favorites WHERE user_id = #{userId} AND post_id = #{postId}")
    int removeFavorite(@Param("userId") int userId, @Param("postId") int postId);

    @Select("SELECT COUNT(*) FROM favorites WHERE user_id = #{userId} AND post_id = #{postId}")
    int isFavorited(@Param("userId") int userId, @Param("postId") int postId);

    @Select("SELECT f.*, p.title as postTitle, u.username as postUsername, p.created_at as postCreatedAt " +
            "FROM favorites f " +
            "JOIN posts p ON f.post_id = p.id " +
            "JOIN users u ON p.user_id = u.id " +
            "WHERE f.user_id = #{userId} " +
            "ORDER BY f.created_at DESC")
    List<Favorite> findFavoritesByUserId(@Param("userId") int userId);

    @Select("SELECT COUNT(*) FROM favorites WHERE post_id = #{postId}")
    int countFavoritesByPostId(@Param("postId") int postId);
}