package com.campus.book.entity;

import lombok.Data;
import java.util.Date;

/** 推荐图书实体 */
@Data
public class RecommendBook {
    private Long id;
    private Long bookId;
    private Integer sortOrder;
    private Integer isTop;
    private Date createTime;
    /** 关联字段 */
    private String bookTitle;
    private String bookAuthor;
    private String bookImages;
    private Integer bookStatus;
}
