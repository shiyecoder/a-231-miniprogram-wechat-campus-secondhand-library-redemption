package com.campus.book.controller;

import com.campus.book.entity.BookCategory;
import com.campus.book.mapper.BookCategoryMapper;
import com.campus.book.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 图书分类控制器
 */
@RestController
@RequestMapping("/api/bookCategory")
public class BookCategoryController {

    @Autowired
    private BookCategoryMapper bookCategoryMapper;

    /** 获取所有分类 */
    @GetMapping("/list")
    public Result<List<BookCategory>> list() {
        return Result.success(bookCategoryMapper.findAll());
    }

    /** 获取所有分类（别名） */
    @GetMapping("/all")
    public Result<List<BookCategory>> all() {
        return Result.success(bookCategoryMapper.findAll());
    }

    /** 新增分类 */
    @PostMapping("/add")
    public Result<?> add(@RequestBody BookCategory category) {
        bookCategoryMapper.insert(category);
        return Result.success("添加成功");
    }

    /** 更新分类 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody BookCategory category) {
        bookCategoryMapper.update(category);
        return Result.success("更新成功");
    }

    /** 删除分类 */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        bookCategoryMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
