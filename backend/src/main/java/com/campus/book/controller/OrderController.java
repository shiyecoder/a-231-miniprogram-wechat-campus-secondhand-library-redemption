package com.campus.book.controller;

import com.campus.book.entity.ExchangeOrder;
import com.campus.book.entity.OrderLog;
import com.campus.book.service.OrderService;
import com.campus.book.util.Result;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 订单管理控制器
 */
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /** 分页查询订单列表（后台） */
    @GetMapping("/list")
    public Result<PageInfo<ExchangeOrder>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long requesterId,
            @RequestParam(required = false) Long publisherId) {
        return Result.success(orderService.findList(pageNum, pageSize, orderNo, status, requesterId, publisherId));
    }

    /** 获取订单详情 */
    @GetMapping("/{id}")
    public Result<ExchangeOrder> detail(@PathVariable Long id) {
        return Result.success(orderService.findById(id));
    }

    /** 获取订单操作日志 */
    @GetMapping("/logs/{orderId}")
    public Result<List<OrderLog>> getLogs(@PathVariable Long orderId) {
        return Result.success(orderService.getOrderLogs(orderId));
    }

    /** 创建兑换订单（小程序端） */
    @PostMapping("/create")
    public Result<?> create(@RequestAttribute("userId") Long userId, @RequestBody Map<String, Long> params) {
        return orderService.createOrder(userId, params.get("bookId"));
    }

    /** 同意兑换申请 */
    @PutMapping("/approve/{id}")
    public Result<?> approve(@PathVariable Long id, @RequestAttribute("userId") Long userId) {
        return orderService.approve(id, userId);
    }

    /** 拒绝兑换申请 */
    @PutMapping("/reject/{id}")
    public Result<?> reject(@PathVariable Long id, @RequestAttribute("userId") Long userId,
                            @RequestBody Map<String, String> params) {
        return orderService.reject(id, userId, params.get("reason"));
    }

    /** 确认完成 */
    @PutMapping("/complete/{id}")
    public Result<?> complete(@PathVariable Long id, @RequestAttribute("userId") Long userId) {
        return orderService.complete(id, userId);
    }

    /** 取消订单 */
    @PutMapping("/cancel/{id}")
    public Result<?> cancel(@PathVariable Long id, @RequestAttribute("userId") Long userId,
                           @RequestBody Map<String, String> params) {
        return orderService.cancel(id, userId, params.get("reason"));
    }

    /** 查询我的订单（小程序端） */
    @GetMapping("/my")
    public Result<PageInfo<ExchangeOrder>> myOrders(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer status) {
        return Result.success(orderService.findByUserId(pageNum, pageSize, userId, status));
    }

    /** 管理员强制取消订单 */
    @PutMapping("/forceCancel/{id}")
    public Result<?> forceCancel(@PathVariable Long id, @RequestBody Map<String, String> params) {
        return orderService.forceCancel(id, params.get("reason"));
    }

    /** 管理员强制完成订单 */
    @PutMapping("/forceComplete/{id}")
    public Result<?> forceComplete(@PathVariable Long id) {
        return orderService.forceComplete(id);
    }
}
