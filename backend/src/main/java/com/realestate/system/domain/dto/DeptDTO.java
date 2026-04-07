package com.realestate.system.domain.dto;

import lombok.Data;

@Data
public class DeptDTO {
    private Long id;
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