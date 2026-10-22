package org.test.test1.mapper;

import org.apache.ibatis.annotations.*;
import org.test.test1.entity.User;

@Mapper
public interface UserMapper {

    @Select("SELECT id, username, email, password, avatar, phone, bio, create_time, role FROM user WHERE email = #{email}")
    @Results({
        @Result(property = "createTime", column = "create_time")
    })
    User findByEmail(@Param("email") String email);

    @Select("SELECT id, username, email, password, avatar, phone, bio, create_time, role FROM user WHERE id = #{id}")
    @Results({
        @Result(property = "createTime", column = "create_time")
    })
    User findById(@Param("id") Integer id);

    @Insert("INSERT INTO user (username, email, password, create_time) VALUES (#{username}, #{email}, #{password}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Update("UPDATE user SET username = #{username}, phone = #{phone}, bio = #{bio}, avatar = #{avatar} WHERE id = #{id}")
    int update(User user);

    @Update("UPDATE user SET password = #{newPassword} WHERE id = #{id}")
    int updatePassword(@Param("id") Integer id, @Param("newPassword") String newPassword);
}