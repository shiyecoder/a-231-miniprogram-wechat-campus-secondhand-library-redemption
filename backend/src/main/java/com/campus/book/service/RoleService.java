package com.campus.book.service;

import com.campus.book.entity.SysRole;
import com.campus.book.mapper.RoleMapper;
import com.campus.book.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色服务
 */
@Service
public class RoleService {

    @Autowired
    private RoleMapper roleMapper;

    /** 获取所有角色 */
    public List<SysRole> findAll() {
        return roleMapper.findAll();
    }

    /** 新增角色 */
    public Result<?> add(SysRole role) {
        roleMapper.insert(role);
        return Result.success("添加成功");
    }

    /** 更新角色 */
    public Result<?> update(SysRole role) {
        roleMapper.update(role);
        return Result.success("更新成功");
    }

    /** 删除角色 */
    public Result<?> delete(Long id) {
        roleMapper.deleteById(id);
        return Result.success("删除成功");
    }

    /** 为用户分配角色 */
    @Transactional
    public Result<?> assignRole(Long userId, Long roleId) {
        roleMapper.removeUserRoles(userId);
        if (roleId != null) {
            roleMapper.assignRoleToUser(userId, roleId);
        }
        return Result.success("角色分配成功");
    }

    /** 查询用户角色 */
    public List<SysRole> findByUserId(Long userId) {
        return roleMapper.findByUserId(userId);
    }
}
