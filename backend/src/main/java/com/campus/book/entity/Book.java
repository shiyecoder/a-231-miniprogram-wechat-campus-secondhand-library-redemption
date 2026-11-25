package com.campus.book.entity;

import lombok.Data;
import java.util.Date;

/**
 * 图书实体类
 */
@Data
public class Book {
    private Long id;
    private String title;
    private String author;
    private String isbn;
    private String description;
    private String conditionDesc;
    private String images;          // JSON数组格式存储图片路径
    private Long categoryId;
    private Long publisherId;
    private Integer status;         // 0待审核 1已上架 2已下架 3已兑换 4审核拒绝
    private Integer canPickup;      // 是否可线下自提
    private String rejectReason;
    private Long reviewerId;
    private Date reviewTime;
    private Integer pointsValue;    // 兑换所需积分
    private Integer exchangeCount;  // 被兑换次数
    private Long originalBookId;    // 漂流续传：原始图书ID
    private Date createTime;
    private Date updateTime;

    /** 关联字段（非数据库字段） */
    private String categoryName;
    private String publisherName;
    private String publisherCollege;
    private String publisherSchool;
    private String reviewerName;
}
