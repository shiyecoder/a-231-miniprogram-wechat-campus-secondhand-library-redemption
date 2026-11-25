package com.campus.book.mapper;

import com.campus.book.entity.SysMenu;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 菜单Mapper接口
 */
@Mapper
public interface MenuMapper {
    /** 查询所有菜单 */
    @Select("SELECT * FROM sys_menu WHERE status = 1 ORDER BY sort_order")
    List<SysMenu> findAll();

    /** 根据ID查询菜单 */
    @Select("SELECT * FROM sys_menu WHERE id = #{id}")
    SysMenu findById(@Param("id") Long id);

    /** 新增菜单 */
    @Insert("INSERT INTO sys_menu(parent_id, menu_name, path, component, icon, sort_order, menu_type, visible, status) VALUES(#{parentId}, #{menuName}, #{path}, #{component}, #{icon}, #{sortOrder}, #{menuType}, #{visible}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysMenu menu);

    /** 更新菜单 */
    @Update("UPDATE sys_menu SET parent_id=#{parentId}, menu_name=#{menuName}, path=#{path}, component=#{component}, icon=#{icon}, sort_order=#{sortOrder}, menu_type=#{menuType}, visible=#{visible}, status=#{status} WHERE id=#{id}")
    int update(SysMenu menu);

    /** 删除菜单 */
    @Delete("DELETE FROM sys_menu WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /** 查询角色的菜单ID列表 */
    @Select("SELECT menu_id FROM sys_role_menu WHERE role_id = #{roleId}")
    List<Long> findMenuIdsByRoleId(@Param("roleId") Long roleId);

    /** 查询角色的菜单列表 */
    @Select("SELECT m.* FROM sys_menu m INNER JOIN sys_role_menu rm ON m.id = rm.menu_id WHERE rm.role_id = #{roleId} AND m.status = 1 ORDER BY m.sort_order")
    List<SysMenu> findMenusByRoleId(@Param("roleId") Long roleId);

    /** 删除角色的所有菜单关联 */
    @Delete("DELETE FROM sys_role_menu WHERE role_id = #{roleId}")
    int deleteRoleMenus(@Param("roleId") Long roleId);

    /** 新增角色菜单关联 */
    @Insert("INSERT INTO sys_role_menu(role_id, menu_id) VALUES(#{roleId}, #{menuId})")
    int insertRoleMenu(@Param("roleId") Long roleId, @Param("menuId") Long menuId);

    /** 查询子菜单数量 */
    @Select("SELECT COUNT(*) FROM sys_menu WHERE parent_id = #{parentId}")
    int countByParentId(@Param("parentId") Long parentId);
}
