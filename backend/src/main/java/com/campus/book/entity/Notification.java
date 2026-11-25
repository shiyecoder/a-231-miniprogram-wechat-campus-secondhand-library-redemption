package com.campus.book.entity;

import lombok.Data;
import java.util.Date;

/** 消息通知实体 */
@Data
public class Notification {
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private Integer type;     // 0系统 1审核 2订单 3积分
    private Integer isRead;   // 0未读 1已读
    private Date createTime;
}
