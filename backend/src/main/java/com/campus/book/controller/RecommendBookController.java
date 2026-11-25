package com.campus.book.controller;

import com.campus.book.entity.RecommendBook;
import com.campus.book.mapper.RecommendBookMapper;
import com.campus.book.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 推荐图书控制器 */
@RestController
@RequestMapping("/api/recommendBook")
public class RecommendBookController {
    @Autowired
    private RecommendBookMapper recommendBookMapper;

    @GetMapping("/list")
    public Result<List<RecommendBook>> list() { return Result.success(recommendBookMapper.findAll()); }

    @PostMapping("/add")
    public Result<?> add(@RequestBody RecommendBook rb) {
        recommendBookMapper.insert(rb);
        return Result.success("添加成功");
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody RecommendBook rb) {
        recommendBookMapper.update(rb);
        return Result.success("更新成功");
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        recommendBookMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
