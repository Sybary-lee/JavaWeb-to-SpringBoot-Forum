package com.snnu.forum.mapper;

import com.snnu.forum.entity.Comment;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CommentMapper {

    @Insert("INSERT INTO comments (post_id, user_id, content) VALUES (#{postId}, #{userId}, #{content})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int save(Comment comment);

    @Select("SELECT c.*, u.username FROM comments c JOIN users u ON c.user_id = u.id WHERE c.post_id = #{postId} ORDER BY c.created_at ASC")
    List<Comment> findByPostId(@Param("postId") int postId);

    @Delete("DELETE FROM comments WHERE id = #{id} AND user_id = #{userId}")
    int delete(@Param("id") int id, @Param("userId") int userId);
}