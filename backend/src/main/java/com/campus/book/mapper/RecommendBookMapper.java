package com.campus.book.mapper;

import com.campus.book.entity.RecommendBook;
import org.apache.ibatis.annotations.*;
import java.util.List;

/** 推荐图书Mapper */
@Mapper
public interface RecommendBookMapper {
    @Select("SELECT rb.*, b.title as book_title, b.author as book_author, b.images as book_images, b.status as book_status FROM recommend_book rb LEFT JOIN book b ON rb.book_id = b.id ORDER BY rb.is_top DESC, rb.sort_order")
    List<RecommendBook> findAll();

    @Select("SELECT rb.*, b.title as book_title, b.author as book_author, b.images as book_images, b.status as book_status FROM recommend_book rb LEFT JOIN book b ON rb.book_id = b.id WHERE b.status = 1 ORDER BY rb.is_top DESC, rb.sort_order")
    List<RecommendBook> findActive();

    @Insert("INSERT INTO recommend_book(book_id, sort_order, is_top) VALUES(#{bookId}, #{sortOrder}, #{isTop})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(RecommendBook recommendBook);

    @Update("UPDATE recommend_book SET book_id=#{bookId}, sort_order=#{sortOrder}, is_top=#{isTop} WHERE id=#{id}")
    int update(RecommendBook recommendBook);

    @Delete("DELETE FROM recommend_book WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
