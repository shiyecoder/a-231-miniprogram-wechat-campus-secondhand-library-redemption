package com.campus.book.mapper;

import com.campus.book.entity.PointsRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

/** 积分记录Mapper */
@Mapper
public interface PointsRecordMapper {
    /** 查询积分记录列表 */
    List<PointsRecord> findList(@Param("userId") Long userId, @Param("type") Integer type);
    /** 新增积分记录 */
    int insert(PointsRecord record);
    /** 按月统计积分发放与消耗 */
    List<Map<String, Object>> countByMonth();
    /** 统计用户当日获取积分 */
    int countTodayPoints(@Param("userId") Long userId, @Param("type") Integer type);

    /** 检查用户是否已参与某活动 */
    @Select("SELECT COUNT(*) FROM points_record WHERE user_id = #{userId} AND type = 2 AND source = #{source}")
    int countByUserAndSource(@Param("userId") Long userId, @Param("source") String source);
}
