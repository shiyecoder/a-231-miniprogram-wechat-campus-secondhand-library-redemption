package com.campus.book.mapper;

import com.campus.book.entity.SystemLog;
import org.apache.ibatis.annotations.*;
import java.util.List;

/** 系统日志Mapper */
@Mapper
public interface SystemLogMapper {
    @Select("<script>SELECT * FROM system_log <where><if test='username != null and username != \"\"'> AND username LIKE CONCAT('%',#{username},'%')</if><if test='operation != null and operation != \"\"'> AND operation LIKE CONCAT('%',#{operation},'%')</if></where> ORDER BY create_time DESC</script>")
    List<SystemLog> findList(@Param("username") String username, @Param("operation") String operation);

    @Insert("INSERT INTO system_log(user_id, username, operation, method, params, ip) VALUES(#{userId}, #{username}, #{operation}, #{method}, #{params}, #{ip})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SystemLog log);
}
