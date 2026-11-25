package com.campus.book.controller;

import com.campus.book.entity.PointsRecord;
import com.campus.book.mapper.PointsRecordMapper;
import com.campus.book.util.Result;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 积分管理控制器
 */
@RestController
@RequestMapping("/api/points")
public class PointsController {

    @Autowired
    private PointsRecordMapper pointsRecordMapper;

    /** 分页查询积分记录 */
    @GetMapping("/records")
    public Result<PageInfo<PointsRecord>> records(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer type) {
        PageHelper.startPage(pageNum, pageSize);
        return Result.success(new PageInfo<>(pointsRecordMapper.findList(userId, type)));
    }

    /** 分页查询积分记录（别名） */
    @GetMapping("/list")
    public Result<PageInfo<PointsRecord>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer type) {
        PageHelper.startPage(pageNum, pageSize);
        return Result.success(new PageInfo<>(pointsRecordMapper.findList(userId, type)));
    }

    /** 查询我的积分记录（小程序） */
    @GetMapping("/my")
    public Result<PageInfo<PointsRecord>> myRecords(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer type) {
        PageHelper.startPage(pageNum, pageSize);
        return Result.success(new PageInfo<>(pointsRecordMapper.findList(userId, type)));
    }
}
