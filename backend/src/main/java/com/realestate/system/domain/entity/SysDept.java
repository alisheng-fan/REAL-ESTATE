package com.realestate.system.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.realestate.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("system.sys_dept")
public class SysDept extends BaseEntity {
    private Long parentId;
    private String name;
    private String leader;
    private String phone;
    private String email;
    private Integer sort;
    private Integer status;
    private String district;
    private String address;
    private String departmentCode;
    private String orgType;
    private String remarks;
}