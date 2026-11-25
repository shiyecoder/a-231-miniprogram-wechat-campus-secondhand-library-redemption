package com.campus.book.service;

import com.campus.book.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 仪表盘服务 - 首页数据统计
 */
@Service
public class DashboardService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private BookMapper bookMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private PointsRecordMapper pointsRecordMapper;
    @Autowired
    private CampusAuthMapper campusAuthMapper;

    /**
     * 获取首页统计数据
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // 1. 概览数据
        stats.put("totalUsers", userMapper.countTotal());
        stats.put("authUsers", userMapper.countAuthenticated());
        stats.put("totalBooks", bookMapper.countTotal());
        stats.put("totalOrders", orderMapper.countTotal());

        // 2. 用户增长趋势（按月）
        stats.put("userTrend", userMapper.countByMonth());

        // 3. 图书分类分布（饼图）
        stats.put("bookCategory", bookMapper.countByCategory());

        // 4. 订单状态分布
        stats.put("orderStatus", orderMapper.countByStatus());

        // 5. 积分发放与消耗趋势
        stats.put("pointsTrend", pointsRecordMapper.countByMonth());

        // 6. 图书增长趋势（按月）
        stats.put("bookTrend", bookMapper.countByMonth());

        // 7. 热门图书排行
        stats.put("hotBooks", bookMapper.hotBooks(10));

        // 8. 认证统计
        stats.put("authStats", campusAuthMapper.countStats());

        // 9. 订单趋势
        stats.put("orderTrend", orderMapper.countByMonth());

        return stats;
    }
}
