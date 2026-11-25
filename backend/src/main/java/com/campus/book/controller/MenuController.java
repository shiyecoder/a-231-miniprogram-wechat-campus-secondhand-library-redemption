package com.campus.book.controller;

import com.campus.book.entity.SysMenu;
import com.campus.book.service.MenuService;
import com.campus.book.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 菜单管理控制器
 */
@RestController
@RequestMapping("/api/menu")
public class MenuController {

    @Autowired
    private MenuService menuService;

    /** 获取所有菜单树 */
    @GetMapping("/tree")
    public Result<List<SysMenu>> getMenuTree() {
        return Result.success(menuService.getMenuTree());
    }

    /** 获取当前用户的动态菜单 */
    @GetMapping("/user")
    public Result<List<SysMenu>> getUserMenus(@RequestAttribute("userId") Long userId) {
        return Result.success(menuService.getUserMenuTree(userId));
    }

    /** 获取当前用户的动态菜单（别名） */
    @GetMapping("/userTree")
    public Result<List<SysMenu>> getUserMenuTree(@RequestAttribute("userId") Long userId) {
        return Result.success(menuService.getUserMenuTree(userId));
    }

    /** 获取角色的菜单ID列表 */
    @GetMapping("/role/{roleId}")
    public Result<List<Long>> getRoleMenuIds(@PathVariable Long roleId) {
        return Result.success(menuService.getRoleMenuIds(roleId));
    }

    /** 获取角色的菜单ID列表（别名） */
    @GetMapping("/roleMenuIds/{roleId}")
    public Result<List<Long>> getRoleMenuIds2(@PathVariable Long roleId) {
        return Result.success(menuService.getRoleMenuIds(roleId));
    }

    /** 为角色分配菜单 */
    @PostMapping("/assign")
    public Result<?> assignMenus(@RequestBody Map<String, Object> params) {
        Long roleId = Long.valueOf(params.get("roleId").toString());
        @SuppressWarnings("unchecked")
        List<Integer> menuIdInts = (List<Integer>) params.get("menuIds");
        List<Long> menuIds = new java.util.ArrayList<>();
        if (menuIdInts != null) {
            menuIdInts.forEach(id -> menuIds.add(id.longValue()));
        }
        return menuService.assignMenus(roleId, menuIds);
    }

    /** 新增菜单 */
    @PostMapping("/add")
    public Result<?> add(@RequestBody SysMenu menu) {
        return menuService.add(menu);
    }

    /** 更新菜单 */
    @PutMapping("/update")
    public Result<?> update(@RequestBody SysMenu menu) {
        return menuService.update(menu);
    }

    /** 删除菜单 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        return menuService.delete(id);
    }

    /** 获取分配菜单用的菜单树（排除菜单管理） */
    @GetMapping("/assignTree")
    public Result<List<SysMenu>> getAssignMenuTree() {
        return Result.success(menuService.getAssignMenuTree());
    }
}
