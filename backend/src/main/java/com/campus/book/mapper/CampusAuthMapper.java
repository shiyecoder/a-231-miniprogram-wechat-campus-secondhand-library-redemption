package com.campus.book.mapper;

import com.campus.book.entity.CampusAuth;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 校园认证Mapper接口
 */
@Mapper
public interface CampusAuthMapper {
    /** 查询认证列表 */
    List<CampusAuth> findList(@Param("status") Integer status, @Param("college") String college,
                              @Param("realName") String realName);
    /** 根据ID查询 */
    CampusAuth findById(@Param("id") Long id);
    /** 根据用户ID查询最新认证 */
    CampusAuth findByUserId(@Param("userId") Long userId);
    /** 新增认证申请 */
    int insert(CampusAuth auth);
    /** 更新认证状态 */
    int update(CampusAuth auth);
    /** 统计认证数据 */
    Map<String, Object> countStats();
}
