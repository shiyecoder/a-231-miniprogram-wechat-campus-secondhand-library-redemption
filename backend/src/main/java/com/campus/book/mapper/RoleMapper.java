package com.campus.book.mapper;

import com.campus.book.entity.SysRole;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 角色Mapper接口
 */
@Mapper
public interface RoleMapper {
    /** 查询所有角色 */
    @Select("SELECT * FROM sys_role ORDER BY id")
    List<SysRole> findAll();

    /** 根据ID查询角色 */
    @Select("SELECT * FROM sys_role WHERE id = #{id}")
    SysRole findById(@Param("id") Long id);

    /** 新增角色 */
    @Insert("INSERT INTO sys_role(role_name, role_key, description, status) VALUES(#{roleName}, #{roleKey}, #{description}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysRole role);

    /** 更新角色 */
    @Update("UPDATE sys_role SET role_name=#{roleName}, role_key=#{roleKey}, description=#{description}, status=#{status} WHERE id=#{id}")
    int update(SysRole role);

    /** 删除角色 */
    @Delete("DELETE FROM sys_role WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /** 查询用户的角色列表 */
    @Select("SELECT r.* FROM sys_role r INNER JOIN sys_user_role ur ON r.id = ur.role_id WHERE ur.user_id = #{userId}")
    List<SysRole> findByUserId(@Param("userId") Long userId);

    /** 分配角色给用户 */
    @Insert("INSERT INTO sys_user_role(user_id, role_id) VALUES(#{userId}, #{roleId})")
    int assignRoleToUser(@Param("userId") Long userId, @Param("roleId") Long roleId);

    /** 移除用户的所有角色 */
    @Delete("DELETE FROM sys_user_role WHERE user_id = #{userId}")
    int removeUserRoles(@Param("userId") Long userId);
}
