package com.campus.book.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 菜单实体类
 */
@Data
public class SysMenu {
    private Long id;
    private Long parentId;
    private String menuName;
    private String path;
    private String component;
    private String icon;
    private Integer sortOrder;
    private Integer menuType;   // 0目录 1菜单 2按钮
    private Integer visible;    // 0隐藏 1显示
    private Integer status;
    private Date createTime;

    /** 子菜单列表（非数据库字段，用于构建树形结构） */
    private List<SysMenu> children;
}
