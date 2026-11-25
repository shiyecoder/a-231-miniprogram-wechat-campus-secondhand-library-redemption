package com.campus.book.controller;

import com.campus.book.entity.Notification;
import com.campus.book.mapper.NotificationMapper;
import com.campus.book.util.Result;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 消息通知控制器
 */
@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    @Autowired
    private NotificationMapper notificationMapper;

    /** 分页查询通知列表（后台） */
    @GetMapping("/list")
    public Result<PageInfo<Notification>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer type) {
        PageHelper.startPage(pageNum, pageSize);
        return Result.success(new PageInfo<>(notificationMapper.findList(userId, type)));
    }

    /** 我的消息列表（小程序） */
    @GetMapping("/my")
    public Result<PageInfo<Notification>> myNotifications(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer type) {
        PageHelper.startPage(pageNum, pageSize);
        return Result.success(new PageInfo<>(notificationMapper.findByUserId(userId, type)));
    }

    /** 标记已读 */
    @PutMapping("/read/{id}")
    public Result<?> markRead(@PathVariable Long id) {
        notificationMapper.markRead(id);
        return Result.success("已标记为已读");
    }

    /** 全部标记已读 */
    @PutMapping("/readAll")
    public Result<?> markAllRead(@RequestAttribute("userId") Long userId) {
        notificationMapper.markAllRead(userId);
        return Result.success("全部已读");
    }

    /** 获取未读消息数量 */
    @GetMapping("/unread")
    public Result<Map<String, Integer>> unreadCount(@RequestAttribute("userId") Long userId) {
        Map<String, Integer> data = new HashMap<>();
        data.put("count", notificationMapper.countUnread(userId));
        return Result.success(data);
    }

    /** 获取未读消息数量（别名） */
    @GetMapping("/unreadCount")
    public Result<Map<String, Integer>> unreadCount2(@RequestAttribute("userId") Long userId) {
        Map<String, Integer> data = new HashMap<>();
        data.put("count", notificationMapper.countUnread(userId));
        return Result.success(data);
    }

    /** 删除通知 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        notificationMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
