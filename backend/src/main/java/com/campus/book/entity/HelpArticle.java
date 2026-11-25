package com.campus.book.entity;

import lombok.Data;
import java.util.Date;

/** 帮助中心文章实体 */
@Data
public class HelpArticle {
    private Long id;
    private String title;
    private String content;
    private Integer sortOrder;
    private Integer status;
    private Date createTime;
}
