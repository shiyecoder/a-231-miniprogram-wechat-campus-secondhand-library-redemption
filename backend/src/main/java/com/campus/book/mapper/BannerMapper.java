package com.campus.book.mapper;

import com.campus.book.entity.Banner;
import org.apache.ibatis.annotations.*;
import java.util.List;

/** 轮播图Mapper */
@Mapper
public interface BannerMapper {
    @Select("SELECT * FROM banner ORDER BY sort_order")
    List<Banner> findAll();

    @Select("SELECT * FROM banner WHERE status = 1 ORDER BY sort_order")
    List<Banner> findActive();

    @Select("SELECT * FROM banner WHERE id = #{id}")
    Banner findById(@Param("id") Long id);

    @Insert("INSERT INTO banner(title, image_url, link_url, sort_order, status) VALUES(#{title}, #{imageUrl}, #{linkUrl}, #{sortOrder}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Banner banner);

    @Update("UPDATE banner SET title=#{title}, image_url=#{imageUrl}, link_url=#{linkUrl}, sort_order=#{sortOrder}, status=#{status} WHERE id=#{id}")
    int update(Banner banner);

    @Delete("DELETE FROM banner WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
