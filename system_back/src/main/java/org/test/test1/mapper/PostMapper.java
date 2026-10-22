package org.test.test1.mapper;

import org.apache.ibatis.annotations.*;
import org.test.test1.entity.Post;

import java.util.List;

@Mapper
public interface PostMapper {

    @Insert("INSERT INTO post (title, content, category, author_id, status) " +
            "VALUES (#{title}, #{content}, #{category}, #{authorId}, '正常')")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Post post);

    @Select("SELECT p.id, p.title, p.content, p.category, p.author_id, p.like_count, p.comment_count, p.status, p.created_at, " +
            "u.username AS author_name, u.avatar AS author_avatar " +
            "FROM post p LEFT JOIN user u ON p.author_id = u.id " +
            "WHERE p.status = '正常' ORDER BY p.created_at DESC")
    List<Post> findAll();

    @Select("SELECT p.id, p.title, p.content, p.category, p.author_id, p.like_count, p.comment_count, p.status, p.created_at, " +
            "u.username AS author_name, u.avatar AS author_avatar " +
            "FROM post p LEFT JOIN user u ON p.author_id = u.id " +
            "WHERE p.status = '正常' AND p.category = #{category} ORDER BY p.created_at DESC")
    List<Post> findByCategory(@Param("category") String category);

    @Select("SELECT p.id, p.title, p.content, p.category, p.author_id, p.like_count, p.comment_count, p.status, p.created_at, " +
            "u.username AS author_name, u.avatar AS author_avatar " +
            "FROM post p LEFT JOIN user u ON p.author_id = u.id " +
            "WHERE p.id = #{id}")
    Post findById(@Param("id") Integer id);

    @Select("SELECT p.id, p.title, p.content, p.category, p.author_id, p.like_count, p.comment_count, p.status, p.created_at, " +
            "u.username AS author_name, u.avatar AS author_avatar " +
            "FROM post p LEFT JOIN user u ON p.author_id = u.id " +
            "WHERE p.author_id = #{authorId} ORDER BY p.created_at DESC")
    List<Post> findByAuthorId(@Param("authorId") Integer authorId);

    @Update("UPDATE post SET like_count = like_count + 1 WHERE id = #{id}")
    int incrementLikeCount(@Param("id") Integer id);

    @Update("UPDATE post SET like_count = GREATEST(like_count - 1, 0) WHERE id = #{id}")
    int decrementLikeCount(@Param("id") Integer id);

    @Update("UPDATE post SET comment_count = comment_count + 1 WHERE id = #{id}")
    int incrementCommentCount(@Param("id") Integer id);

    @Update("UPDATE post SET comment_count = GREATEST(comment_count - 1, 0) WHERE id = #{id}")
    int decrementCommentCount(@Param("id") Integer id);

    @Update("UPDATE post SET status = '已删除' WHERE id = #{id}")
    int deleteById(@Param("id") Integer id);
}