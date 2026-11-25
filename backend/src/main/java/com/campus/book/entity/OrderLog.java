package com.campus.book.entity;

import lombok.Data;
import java.util.Date;

/** 订单操作日志实体 */
@Data
public class OrderLog {
    private Long id;
    private Long orderId;
    private Long operatorId;
    private String operatorName;
    private String operation;
    private String detail;
    private Date createTime;
}
