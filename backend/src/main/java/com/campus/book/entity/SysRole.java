package com.campus.book.entity;

import lombok.Data;
import java.util.Date;

/**
 * 角色实体类
 */
@Data
public class SysRole {
    private Long id;
    private String roleName;
    private String roleKey;
    private String description;
    private Integer status;  // 0禁用 1启用
    private Date createTime;
}
