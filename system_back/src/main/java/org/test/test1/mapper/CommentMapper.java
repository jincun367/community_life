package org.test.test1.mapper;

import org.apache.ibatis.annotations.*;
import org.test.test1.entity.Comment;

import java.util.List;

@Mapper
public interface CommentMapper {

    @Insert("INSERT INTO comment (post_id, user_id, content) VALUES (#{postId}, #{userId}, #{content})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Comment comment);

    @Select("SELECT c.id, c.post_id, c.user_id, c.content, c.created_at, " +
            "u.username, u.avatar " +
            "FROM comment c LEFT JOIN user u ON c.user_id = u.id " +
            "WHERE c.post_id = #{postId} ORDER BY c.created_at DESC")
    List<Comment> findByPostId(@Param("postId") Integer postId);

    @Select("SELECT c.id, c.post_id, c.user_id, c.content, c.created_at, " +
            "u.username, u.avatar " +
            "FROM comment c LEFT JOIN user u ON c.user_id = u.id " +
            "WHERE c.id = #{id}")
    Comment findById(@Param("id") Integer id);

    @Delete("DELETE FROM comment WHERE id = #{id}")
    int deleteById(@Param("id") Integer id);

    @Select("SELECT COUNT(*) FROM comment WHERE post_id = #{postId}")
    int countByPostId(@Param("postId") Integer postId);
}