package com.campus.book.entity;

import lombok.Data;
import java.util.Date;

/** 积分活动实体 */
@Data
public class PointsActivity {
    private Long id;
    private String title;
    private String description;
    private Double multiplier;
    private Date startTime;
    private Date endTime;
    private Integer rewardPoints; // 参与活动奖励积分
    private Integer status;  // 0禁用 1启用
    private Date createTime;
}
