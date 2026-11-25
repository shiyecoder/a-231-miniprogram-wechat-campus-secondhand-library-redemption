package com.campus.book.mapper;

import com.campus.book.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 图书Mapper接口
 */
@Mapper
public interface BookMapper {
    /** 条件查询图书列表 */
    List<Book> findList(@Param("title") String title, @Param("author") String author,
                        @Param("categoryId") Long categoryId, @Param("status") Integer status,
                        @Param("publisherId") Long publisherId, @Param("isbn") String isbn,
                        @Param("college") String college, @Param("school") String school);
    /** 根据ID查询图书详情 */
    Book findById(@Param("id") Long id);
    /** 新增图书 */
    int insert(Book book);
    /** 更新图书 */
    int update(Book book);
    /** 统计图书总数 */
    int countTotal();
    /** 统计各状态图书数量 */
    List<Map<String, Object>> countByStatus();
    /** 统计各分类图书数量 */
    List<Map<String, Object>> countByCategory();
    /** 热门图书排行（按兑换次数） */
    List<Map<String, Object>> hotBooks(@Param("limit") int limit);
    /** 按月统计新增图书数 */
    List<Map<String, Object>> countByMonth();
}
