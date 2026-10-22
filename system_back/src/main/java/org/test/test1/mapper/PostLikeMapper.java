package org.test.test1.mapper;

import org.apache.ibatis.annotations.*;
import org.test.test1.entity.PostLike;

@Mapper
public interface PostLikeMapper {

    @Insert("INSERT INTO post_like (post_id, user_id) VALUES (#{postId}, #{userId})")
    int insert(@Param("postId") Integer postId, @Param("userId") Integer userId);

    @Delete("DELETE FROM post_like WHERE post_id = #{postId} AND user_id = #{userId}")
    int delete(@Param("postId") Integer postId, @Param("userId") Integer userId);

    @Select("SELECT COUNT(*) FROM post_like WHERE post_id = #{postId} AND user_id = #{userId}")
    int existsByPostIdAndUserId(@Param("postId") Integer postId, @Param("userId") Integer userId);

    @Select("SELECT COUNT(*) FROM post_like WHERE post_id = #{postId}")
    int countByPostId(@Param("postId") Integer postId);
}