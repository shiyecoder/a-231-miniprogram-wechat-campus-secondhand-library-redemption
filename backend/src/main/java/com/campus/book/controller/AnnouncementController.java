package com.campus.book.controller;

import com.campus.book.entity.Announcement;
import com.campus.book.mapper.AnnouncementMapper;
import com.campus.book.util.Result;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 公告管理控制器
 */
@RestController
@RequestMapping("/api/announcement")
public class AnnouncementController {

    @Autowired
    private AnnouncementMapper announcementMapper;

    /** 分页查询公告 */
    @GetMapping("/list")
    public Result<PageInfo<Announcement>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        return Result.success(new PageInfo<>(announcementMapper.findList(title, status)));
    }

    /** 获取公告详情 */
    @GetMapping("/{id}")
    public Result<Announcement> detail(@PathVariable Long id) {
        return Result.success(announcementMapper.findById(id));
    }

    /** 新增公告 */
    @PostMapping("/add")
    public Result<?> add(@RequestAttribute("userId") Long userId, @RequestBody Announcement announcement) {
        announcement.setPublisherId(userId);
        announcementMapper.insert(announcement);
        return Result.success("发布成功");
    }

    /** 更新公告 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Announcement announcement) {
        announcementMapper.update(announcement);
        return Result.success("更新成功");
    }

    /** 删除公告 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        announcementMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @DeleteMapping("/delete/{id}")
    public Result<?> delete2(@PathVariable Long id) {
        announcementMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
