package com.campus.book.entity;

import lombok.Data;
import java.util.Date;

/** 系统日志实体 */
@Data
public class SystemLog {
    private Long id;
    private Long userId;
    private String username;
    private String operation;
    private String method;
    private String params;
    private String ip;
    private Date createTime;
}
