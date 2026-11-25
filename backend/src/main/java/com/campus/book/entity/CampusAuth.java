package com.campus.book.entity;

import lombok.Data;
import java.util.Date;

/**
 * 校园认证实体类
 */
@Data
public class CampusAuth {
    private Long id;
    private Long userId;
    private String realName;
    private String studentId;
    private String college;
    private String school;          // 学校名称（大学）
    private String cardImage;
    private Integer status;       // 0待审核 1已通过 2未通过
    private String rejectReason;
    private Long reviewerId;
    private Date reviewTime;
    private Date createTime;

    /** 关联字段（非数据库字段） */
    private String username;
    private String nickname;
    private String reviewerName;
}
