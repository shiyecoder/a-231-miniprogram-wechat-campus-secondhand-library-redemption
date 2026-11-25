package com.campus.book.entity;

import lombok.Data;
import java.util.Date;

/** 积分记录实体 */
@Data
public class PointsRecord {
    private Long id;
    private Long userId;
    private Integer points;
    private Integer type;       // 0捐赠获取 1兑换消耗 2活动获取 3认证奖励 4完善资料 5新手任务 6分享获取 7退回 8管理员调整
    private String source;
    private String description;
    private Date createTime;

    /** 关联字段 */
    private String username;
    private String nickname;
}
