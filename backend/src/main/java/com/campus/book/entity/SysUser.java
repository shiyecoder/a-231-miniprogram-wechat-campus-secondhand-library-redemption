package com.campus.book.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 用户实体类
 */
@Data
public class SysUser {
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String avatar;
    private String phone;
    private String email;
    private Integer gender;        // 0未知 1男 2女
    private String studentId;
    private String college;
    private String school;          // 学校名称（大学）
    private Integer creditLevel;   // 信用等级 0-100
    private Integer points;        // 积分余额
    private Integer status;        // 0禁用 1启用
    private Integer userType;      // 0管理端 1用户端
    private Integer authStatus;    // 0未认证 1待审核 2已通过 3未通过
    private Date createTime;
    private Date updateTime;

    /** 关联字段：角色名称（非数据库字段） */
    private String roleName;
    /** 关联字段：角色ID（非数据库字段） */
    private Long roleId;
    /** 关联字段：角色列表（非数据库字段） */
    private List<SysRole> roles;
}
