package com.campus.book.mapper;

import com.campus.book.entity.HelpArticle;
import org.apache.ibatis.annotations.*;
import java.util.List;

/** 帮助中心Mapper */
@Mapper
public interface HelpArticleMapper {
    @Select("SELECT * FROM help_article ORDER BY sort_order")
    List<HelpArticle> findAll();

    @Select("SELECT * FROM help_article WHERE status = 1 ORDER BY sort_order")
    List<HelpArticle> findActive();

    @Select("SELECT * FROM help_article WHERE id = #{id}")
    HelpArticle findById(@Param("id") Long id);

    @Insert("INSERT INTO help_article(title, content, sort_order, status) VALUES(#{title}, #{content}, #{sortOrder}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(HelpArticle article);

    @Update("UPDATE help_article SET title=#{title}, content=#{content}, sort_order=#{sortOrder}, status=#{status} WHERE id=#{id}")
    int update(HelpArticle article);

    @Delete("DELETE FROM help_article WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
