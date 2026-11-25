package com.campus.book.controller;

import com.campus.book.entity.SystemLog;
import com.campus.book.mapper.SystemLogMapper;
import com.campus.book.util.Result;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/** 系统日志控制器 */
@RestController
@RequestMapping("/api/systemLog")
public class SystemLogController {
    @Autowired
    private SystemLogMapper systemLogMapper;

    @GetMapping("/list")
    public Result<PageInfo<SystemLog>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String operation) {
        PageHelper.startPage(pageNum, pageSize);
        return Result.success(new PageInfo<>(systemLogMapper.findList(username, operation)));
    }
}
