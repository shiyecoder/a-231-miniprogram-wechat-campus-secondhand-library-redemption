package com.campus.book.entity;

import lombok.Data;
import java.util.Date;

/** 图书分类实体 */
@Data
public class BookCategory {
    private Long id;
    private String categoryName;
    private Integer sortOrder;
    private Integer status;
    private Date createTime;
}
