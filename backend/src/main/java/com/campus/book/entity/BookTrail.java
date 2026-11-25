package com.campus.book.entity;

import lombok.Data;
import java.util.Date;

/** 图书漂流轨迹实体 */
@Data
public class BookTrail {
    private Long id;
    private Long bookId;
    private Long fromUserId;
    private String fromUsername;
    private Long toUserId;
    private String toUsername;
    private Long orderId;
    private Date exchangeTime;
    private Date createTime;
    /** 关联字段 */
    private String bookTitle;
    private String bookImages;
}
