package org.test.test1.mapper;

import org.apache.ibatis.annotations.*;
import org.test.test1.entity.Dispute;

import java.util.List;

@Mapper
public interface DisputeMapper {

    @Insert("INSERT INTO dispute (title, description, option_a, option_b, creator_id, status, vote_deadline) " +
            "VALUES (#{title}, #{description}, #{optionA}, #{optionB}, #{creatorId}, #{status}, #{voteDeadline})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Dispute dispute);

    @Select("SELECT id, title, description, option_a, option_b, creator_id, status, vote_deadline, result, created_at " +
            "FROM dispute WHERE id = #{id}")
    Dispute findById(@Param("id") Integer id);

    @Select("SELECT id, title, description, option_a, option_b, creator_id, status, vote_deadline, result, created_at " +
            "FROM dispute ORDER BY created_at DESC")
    List<Dispute> findAll();

    @Select("SELECT id, title, description, option_a, option_b, creator_id, status, vote_deadline, result, created_at " +
            "FROM dispute WHERE creator_id = #{creatorId} ORDER BY created_at DESC")
    List<Dispute> findByCreatorId(@Param("creatorId") Integer creatorId);

    @Update("UPDATE dispute SET status = #{status}, result = #{result} WHERE id = #{id}")
    int updateResult(@Param("id") Integer id, @Param("status") String status, @Param("result") String result);

    @Update("UPDATE dispute SET status = '已删除' WHERE id = #{id}")
    int deleteById(@Param("id") Integer id);
}