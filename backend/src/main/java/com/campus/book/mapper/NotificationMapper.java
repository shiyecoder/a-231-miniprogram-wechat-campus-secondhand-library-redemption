package com.campus.book.mapper;

import com.campus.book.entity.Notification;
import org.apache.ibatis.annotations.*;
import java.util.List;

/** 消息通知Mapper */
@Mapper
public interface NotificationMapper {
    @Select("<script>SELECT * FROM notification WHERE user_id = #{userId} <if test='type != null'> AND type = #{type}</if> ORDER BY create_time DESC</script>")
    List<Notification> findByUserId(@Param("userId") Long userId, @Param("type") Integer type);

    /** 查询所有通知（后台管理） */
    @Select("<script>SELECT * FROM notification <where><if test='userId != null'> AND user_id = #{userId}</if><if test='type != null'> AND type = #{type}</if></where> ORDER BY create_time DESC</script>")
    List<Notification> findList(@Param("userId") Long userId, @Param("type") Integer type);

    @Insert("INSERT INTO notification(user_id, title, content, type) VALUES(#{userId}, #{title}, #{content}, #{type})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Notification notification);

    @Update("UPDATE notification SET is_read = 1 WHERE id = #{id}")
    int markRead(@Param("id") Long id);

    @Update("UPDATE notification SET is_read = 1 WHERE user_id = #{userId}")
    int markAllRead(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM notification WHERE user_id = #{userId} AND is_read = 0")
    int countUnread(@Param("userId") Long userId);

    @Delete("DELETE FROM notification WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
