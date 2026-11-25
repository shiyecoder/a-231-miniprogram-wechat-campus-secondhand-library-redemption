package com.campus.book.mapper;

import com.campus.book.entity.PointsActivity;
import org.apache.ibatis.annotations.*;
import java.util.List;

/** 积分活动Mapper */
@Mapper
public interface PointsActivityMapper {
    @Select("SELECT * FROM points_activity ORDER BY create_time DESC")
    List<PointsActivity> findAll();

    @Select("SELECT * FROM points_activity WHERE status = 1 AND start_time <= NOW() AND end_time >= NOW()")
    List<PointsActivity> findActive();

    @Select("SELECT * FROM points_activity WHERE id = #{id}")
    PointsActivity findById(@Param("id") Long id);

    @Insert("INSERT INTO points_activity(title, description, multiplier, start_time, end_time, status) VALUES(#{title}, #{description}, #{multiplier}, #{startTime}, #{endTime}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PointsActivity activity);

    @Update("UPDATE points_activity SET title=#{title}, description=#{description}, multiplier=#{multiplier}, start_time=#{startTime}, end_time=#{endTime}, status=#{status} WHERE id=#{id}")
    int update(PointsActivity activity);

    @Delete("DELETE FROM points_activity WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
