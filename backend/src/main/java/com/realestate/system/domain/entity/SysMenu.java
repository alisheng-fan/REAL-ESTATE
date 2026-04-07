package com.realestate.system.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.realestate.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("system.sys_menu")
public class SysMenu extends BaseEntity {
    private Long parentId;
    private String name;
    private String path;
    private String component;
    private Integer type;        // 1=目录, 2=菜单, 3=按钮
    private String perms;        // 权限标识
    private String icon;
    private Integer sort;
    private Integer status;      // 0=禁用, 1=正常
}