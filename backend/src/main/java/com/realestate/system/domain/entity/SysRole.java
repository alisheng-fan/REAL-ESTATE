package com.realestate.system.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.realestate.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("system.sys_role")
public class SysRole extends BaseEntity {
    private String name;
    private String code;
    private Integer sort;
    private String remark;
    private Integer status;
}