package com.campus.book.controller;

import com.campus.book.entity.*;
import com.campus.book.mapper.*;
import com.campus.book.util.Result;
import com.campus.book.service.FileService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 轮播图管理控制器
 */
@RestController
@RequestMapping("/api/banner")
public class BannerController {
    @Autowired
    private BannerMapper bannerMapper;

    @GetMapping("/list")
    public Result<List<Banner>> list() {
        return Result.success(bannerMapper.findAll());
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody Banner banner) {
        bannerMapper.insert(banner);
        return Result.success("添加成功");
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody Banner banner) {
        bannerMapper.update(banner);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        bannerMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> delete2(@PathVariable Long id) {
        bannerMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
