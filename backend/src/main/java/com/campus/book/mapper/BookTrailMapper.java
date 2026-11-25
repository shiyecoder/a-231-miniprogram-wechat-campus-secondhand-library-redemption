package com.campus.book.mapper;

import com.campus.book.entity.BookTrail;
import org.apache.ibatis.annotations.*;
import java.util.List;

/** 图书漂流轨迹Mapper */
@Mapper
public interface BookTrailMapper {
    @Select("SELECT * FROM book_trail WHERE book_id = #{bookId} ORDER BY exchange_time")
    List<BookTrail> findByBookId(@Param("bookId") Long bookId);

    @Insert("INSERT INTO book_trail(book_id, from_user_id, from_username, to_user_id, to_username, order_id, exchange_time) VALUES(#{bookId}, #{fromUserId}, #{fromUsername}, #{toUserId}, #{toUsername}, #{orderId}, #{exchangeTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(BookTrail trail);

    @Select("SELECT bt.*, b.title as book_title, b.images as book_images FROM book_trail bt LEFT JOIN book b ON bt.book_id = b.id WHERE bt.from_user_id = #{userId} OR bt.to_user_id = #{userId} ORDER BY bt.exchange_time DESC")
    List<BookTrail> findByUserId(@Param("userId") Long userId);

    @Select("SELECT bt.*, b.title as book_title, b.images as book_images FROM book_trail bt LEFT JOIN book b ON bt.book_id = b.id WHERE bt.to_user_id = #{userId} ORDER BY bt.exchange_time DESC")
    List<BookTrail> findReceivedByUserId(@Param("userId") Long userId);
}
