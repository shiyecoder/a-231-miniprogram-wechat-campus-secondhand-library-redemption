package com.campus.book.mapper;

import com.campus.book.entity.ExchangeOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 订单Mapper接口
 */
@Mapper
public interface OrderMapper {
    /** 条件查询订单列表 */
    List<ExchangeOrder> findList(@Param("orderNo") String orderNo, @Param("status") Integer status,
                                @Param("requesterId") Long requesterId, @Param("publisherId") Long publisherId);
    /** 根据ID查询订单 */
    ExchangeOrder findById(@Param("id") Long id);
    /** 根据订单号查询 */
    ExchangeOrder findByOrderNo(@Param("orderNo") String orderNo);
    /** 新增订单 */
    int insert(ExchangeOrder order);
    /** 更新订单 */
    int update(ExchangeOrder order);
    /** 统计订单总数 */
    int countTotal();
    /** 统计各状态订单数量 */
    List<Map<String, Object>> countByStatus();
    /** 按月统计订单数量 */
    List<Map<String, Object>> countByMonth();
    /** 查询用户相关订单（作为申请者或发布者） */
    List<ExchangeOrder> findByUserId(@Param("userId") Long userId, @Param("status") Integer status);
    /** 查询超时的申请中订单（超过指定天数） */
    List<ExchangeOrder> findExpiredPending(@Param("days") int days);
    /** 查询超时的待自提订单（超过指定天数） */
    List<ExchangeOrder> findExpiredPickup(@Param("days") int days);
}
