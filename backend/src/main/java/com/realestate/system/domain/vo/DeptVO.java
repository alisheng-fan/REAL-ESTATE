package com.realestate.system.domain.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class DeptVO {
    private Long id;
    private Long parentId;
    private String name;
    private String leader;
    private String phone;
    private String email;
    private Integer sort;
    private Integer status;
    private LocalDateTime createTime;
    private List<DeptVO> children;
    private String district;
    private String address;
    private String departmentCode;
    private String orgType;
    private String remarks;
}