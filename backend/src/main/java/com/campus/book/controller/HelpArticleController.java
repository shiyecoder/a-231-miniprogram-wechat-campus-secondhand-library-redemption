package com.campus.book.controller;

import com.campus.book.entity.HelpArticle;
import com.campus.book.mapper.HelpArticleMapper;
import com.campus.book.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 帮助中心控制器 */
@RestController
@RequestMapping("/api/help")
public class HelpArticleController {
    @Autowired
    private HelpArticleMapper helpArticleMapper;

    @GetMapping("/list")
    public Result<List<HelpArticle>> list() { return Result.success(helpArticleMapper.findAll()); }

    @PostMapping("/add")
    public Result<?> add(@RequestBody HelpArticle article) {
        helpArticleMapper.insert(article);
        return Result.success("添加成功");
    }

    @PutMapping("/update")
    public Result<?> update(@RequestBody HelpArticle article) {
        helpArticleMapper.update(article);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        helpArticleMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> delete2(@PathVariable Long id) {
        helpArticleMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
