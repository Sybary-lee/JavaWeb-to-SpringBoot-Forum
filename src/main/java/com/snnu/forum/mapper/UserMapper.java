package com.snnu.forum.mapper;

import com.snnu.forum.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {

    @Select("SELECT * FROM users WHERE username = #{username} AND password = #{password}")
    User login(@Param("username") String username, @Param("password") String password);

    @Insert("INSERT INTO users (username, password, email) VALUES (#{username}, #{password}, #{email})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int register(User user);

    @Select("SELECT COUNT(*) FROM users WHERE username = #{username}")
    int countByUsername(@Param("username") String username);

    @Select("SELECT * FROM users WHERE email = #{email}")
    User findByEmail(@Param("email") String email);

    @Select("SELECT * FROM users WHERE id = #{id}")
    User findById(@Param("id") int id);

    @Update("UPDATE users SET reset_token = #{resetToken}, reset_token_expiry = #{resetTokenExpiry} WHERE email = #{email}")
    int updateResetToken(User user);

    @Select("SELECT * FROM users WHERE reset_token = #{token}")
    User findByResetToken(@Param("token") String token);

    @Update("UPDATE users SET password = #{password}, reset_token = NULL, reset_token_expiry = NULL WHERE id = #{id}")
    int updatePassword(User user);

    @Update("UPDATE users SET signature = #{signature}, bio = #{bio} WHERE id = #{id}")
    int updateProfile(User user);

    @Update("UPDATE users SET avatar = #{avatar} WHERE id = #{id}")
    int updateAvatar(@Param("id") int id, @Param("avatar") String avatar);
}
/*
package com.snnu.forum.mapper;

import com.snnu.forum.entity.User;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper {

    @Select("SELECT * FROM users WHERE username = #{username} AND password = #{password}")
    User login(@Param("username") String username, @Param("password") String password);

    @Insert("INSERT INTO users (username, password, email) VALUES (#{username}, #{password}, #{email})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int register(User user);

    @Select("SELECT COUNT(*) FROM users WHERE username = #{username}")
    int countByUsername(@Param("username") String username);
}*/
