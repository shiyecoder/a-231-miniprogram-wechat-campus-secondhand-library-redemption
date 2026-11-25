package com.campus.book.mapper;

import com.campus.book.entity.BookCategory;
import org.apache.ibatis.annotations.*;
import java.util.List;

/** 图书分类Mapper */
@Mapper
public interface BookCategoryMapper {
    @Select("SELECT * FROM book_category ORDER BY sort_order")
    List<BookCategory> findAll();

    @Select("SELECT * FROM book_category WHERE id = #{id}")
    BookCategory findById(@Param("id") Long id);

    @Insert("INSERT INTO book_category(category_name, sort_order, status) VALUES(#{categoryName}, #{sortOrder}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(BookCategory category);

    @Update("UPDATE book_category SET category_name=#{categoryName}, sort_order=#{sortOrder}, status=#{status} WHERE id=#{id}")
    int update(BookCategory category);

    @Delete("DELETE FROM book_category WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
