package com.realestate.system.domain.dto;

import lombok.Data;
import java.util.List;

@Data
public class RoleDTO {
    private Long id;
    private String name;
    private String code;
    private Integer sort;
    private String remark;
    private Integer status;
    private List<Long> menuIds;
}