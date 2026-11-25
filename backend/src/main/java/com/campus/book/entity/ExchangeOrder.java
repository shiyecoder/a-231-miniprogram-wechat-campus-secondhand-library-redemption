package com.campus.book.entity;

import lombok.Data;
import java.util.Date;

/**
 * 兑换订单实体类
 */
@Data
public class ExchangeOrder {
    private Long id;
    private String orderNo;
    private Long bookId;
    private Long requesterId;
    private Long publisherId;
    private Integer pointsCost;
    private Integer status;         // 0申请中 1待自提 2已完成 3已取消 4已拒绝
    private String cancelReason;
    private String rejectReason;
    private Date createTime;
    private Date updateTime;
    private Date completeTime;

    /** 关联字段（非数据库字段） */
    private String bookTitle;
    private String bookImages;
    private String requesterName;
    private String publisherName;
    private String requesterPhone;
    private String publisherPhone;
}
