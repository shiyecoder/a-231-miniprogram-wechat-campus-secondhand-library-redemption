package com.campus.book.mapper;

import com.campus.book.entity.Announcement;
import org.apache.ibatis.annotations.*;
import java.util.List;

/** 公告Mapper */
@Mapper
public interface AnnouncementMapper {
    @Select("<script>SELECT a.*, u.nickname as publisher_name FROM announcement a LEFT JOIN sys_user u ON a.publisher_id = u.id <where><if test='title != null and title != \"\"'> AND a.title LIKE CONCAT('%',#{title},'%')</if><if test='status != null'> AND a.status = #{status}</if></where> ORDER BY a.create_time DESC</script>")
    List<Announcement> findList(@Param("title") String title, @Param("status") Integer status);

    @Select("SELECT a.*, u.nickname as publisher_name FROM announcement a LEFT JOIN sys_user u ON a.publisher_id = u.id WHERE a.id = #{id}")
    Announcement findById(@Param("id") Long id);

    @Insert("INSERT INTO announcement(title, content, status, publisher_id) VALUES(#{title}, #{content}, #{status}, #{publisherId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Announcement announcement);

    @Update("UPDATE announcement SET title=#{title}, content=#{content}, status=#{status} WHERE id=#{id}")
    int update(Announcement announcement);

    @Delete("DELETE FROM announcement WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
