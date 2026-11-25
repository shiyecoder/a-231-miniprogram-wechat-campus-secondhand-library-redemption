package com.campus.book.entity;

import lombok.Data;
import java.util.Date;

/** 公告实体 */
@Data
public class Announcement {
    private Long id;
    private String title;
    private String content;
    private Integer status;     // 0下架 1发布
    private Long publisherId;
    private Date createTime;
    /** 关联字段 */
    private String publisherName;
}
