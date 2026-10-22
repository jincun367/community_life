package org.test.test1.mapper;

import org.apache.ibatis.annotations.*;
import org.test.test1.entity.Vote;

@Mapper
public interface VoteMapper {

    @Insert("INSERT INTO vote (dispute_id, user_id, choice) VALUES (#{disputeId}, #{userId}, #{choice})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Vote vote);

    @Select("SELECT COUNT(*) FROM vote WHERE dispute_id = #{disputeId} AND choice = #{choice}")
    int countByDisputeIdAndChoice(@Param("disputeId") Integer disputeId, @Param("choice") String choice);

    @Select("SELECT id, dispute_id, user_id, choice, created_at FROM vote WHERE dispute_id = #{disputeId} AND user_id = #{userId}")
    Vote findByDisputeIdAndUserId(@Param("disputeId") Integer disputeId, @Param("userId") Integer userId);

    @Select("SELECT COUNT(*) FROM vote WHERE dispute_id = #{disputeId}")
    int countByDisputeId(@Param("disputeId") Integer disputeId);
}