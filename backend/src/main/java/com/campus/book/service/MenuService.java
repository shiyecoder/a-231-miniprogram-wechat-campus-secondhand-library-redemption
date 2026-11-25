package com.campus.book.service;

import com.campus.book.entity.SysMenu;
import com.campus.book.entity.SysRole;
import com.campus.book.mapper.MenuMapper;
import com.campus.book.mapper.RoleMapper;
import com.campus.book.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单服务 - 菜单管理、角色菜单分配、动态菜单获取
 */
@Service
public class MenuService {

    @Autowired
    private MenuMapper menuMapper;
    @Autowired
    private RoleMapper roleMapper;

    /**
     * 获取所有菜单（树形结构）
     */
    public List<SysMenu> getMenuTree() {
        List<SysMenu> allMenus = menuMapper.findAll();
        return buildTree(allMenus, 0L);
    }

    /**
     * 根据用户ID获取菜单树（动态菜单）
     */
    public List<SysMenu> getUserMenuTree(Long userId) {
        // 查询用户角色
        List<SysRole> roles = roleMapper.findByUserId(userId);
        if (roles.isEmpty()) {
            return new ArrayList<>();
        }
        // 合并所有角色的菜单（去重）
        List<SysMenu> allMenus = new ArrayList<>();
        for (SysRole role : roles) {
            List<SysMenu> roleMenus = menuMapper.findMenusByRoleId(role.getId());
            for (SysMenu menu : roleMenus) {
                if (allMenus.stream().noneMatch(m -> m.getId().equals(menu.getId()))) {
                    allMenus.add(menu);
                }
            }
        }
        // 只返回可见的菜单
        allMenus = allMenus.stream().filter(m -> m.getVisible() == 1).collect(Collectors.toList());
        return buildTree(allMenus, 0L);
    }

    /**
     * 获取角色的菜单ID列表
     */
    public List<Long> getRoleMenuIds(Long roleId) {
        return menuMapper.findMenuIdsByRoleId(roleId);
    }

    /**
     * 为角色分配菜单
     */
    @Transactional
    public Result<?> assignMenus(Long roleId, List<Long> menuIds) {
        // 先删除原有关联
        menuMapper.deleteRoleMenus(roleId);
        // 重新分配
        if (menuIds != null) {
            for (Long menuId : menuIds) {
                menuMapper.insertRoleMenu(roleId, menuId);
            }
        }
        return Result.success("菜单分配成功");
    }

    /**
     * 新增菜单
     */
    public Result<?> add(SysMenu menu) {
        menuMapper.insert(menu);
        return Result.success("添加成功");
    }

    /**
     * 更新菜单
     */
    public Result<?> update(SysMenu menu) {
        menuMapper.update(menu);
        return Result.success("更新成功");
    }

    /**
     * 删除菜单
     */
    public Result<?> delete(Long id) {
        // 检查是否有子菜单
        if (menuMapper.countByParentId(id) > 0) {
            return Result.error("该菜单下有子菜单，无法删除");
        }
        menuMapper.deleteById(id);
        return Result.success("删除成功");
    }

    /**
     * 获取菜单树（用于角色分配，排除菜单管理自身）
     */
    public List<SysMenu> getAssignMenuTree() {
        List<SysMenu> allMenus = menuMapper.findAll();
        // 过滤掉菜单管理（ID=22）自身
        allMenus = allMenus.stream()
                .filter(m -> m.getId() != 22)
                .collect(Collectors.toList());
        return buildTree(allMenus, 0L);
    }

    /**
     * 构建树形结构
     */
    private List<SysMenu> buildTree(List<SysMenu> menus, Long parentId) {
        List<SysMenu> tree = new ArrayList<>();
        for (SysMenu menu : menus) {
            if (menu.getParentId().equals(parentId)) {
                menu.setChildren(buildTree(menus, menu.getId()));
                tree.add(menu);
            }
        }
        return tree;
    }
}
