package com.campus.book.mapper;

import com.campus.book.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper {
    /** 根据用户名查询用户 */
    SysUser findByUsername(@Param("username") String username);
    /** 根据ID查询用户 */
    SysUser findById(@Param("id") Long id);
    /** 条件查询用户列表 */
    List<SysUser> findList(@Param("username") String username, @Param("nickname") String nickname,
                           @Param("authStatus") Integer authStatus, @Param("status") Integer status,
                           @Param("userType") Integer userType);
    /** 新增用户 */
    int insert(SysUser user);
    /** 更新用户信息 */
    int update(SysUser user);
    /** 更新用户积分 */
    int updatePoints(@Param("id") Long id, @Param("points") Integer points);
    /** 统计用户总数 */
    int countTotal();
    /** 统计已认证用户数 */
    int countAuthenticated();
    /** 按月统计新增用户数 */
    List<java.util.Map<String, Object>> countByMonth();
}
