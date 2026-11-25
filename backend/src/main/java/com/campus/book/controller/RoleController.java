package com.campus.book.controller;

import com.campus.book.entity.SysRole;
import com.campus.book.service.RoleService;
import com.campus.book.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/api/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    /** 获取所有角色 */
    @GetMapping("/list")
    public Result<List<SysRole>> list() {
        return Result.success(roleService.findAll());
    }

    /** 获取所有角色（别名） */
    @GetMapping("/all")
    public Result<List<SysRole>> all() {
        return Result.success(roleService.findAll());
    }

    /** 新增角色 */
    @PostMapping("/add")
    public Result<?> add(@RequestBody SysRole role) {
        return roleService.add(role);
    }

    /** 更新角色 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody SysRole role) {
        return roleService.update(role);
    }

    /** 删除角色 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        return roleService.delete(id);
    }

    /** 删除角色（别名） */
    @DeleteMapping("/delete/{id}")
    public Result<?> delete2(@PathVariable Long id) {
        return roleService.delete(id);
    }

    /** 分配角色 */
    @PostMapping("/assign")
    public Result<?> assign(@RequestBody Map<String, Long> params) {
        return roleService.assignRole(params.get("userId"), params.get("roleId"));
    }
}
