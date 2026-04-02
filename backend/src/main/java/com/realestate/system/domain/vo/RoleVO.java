package com.realestate.system.domain.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class RoleVO {
    private Long id;
    private String name;
    private String code;
    private Integer sort;
    private String remark;
    private Integer status;
    private LocalDateTime createTime;
    private List<Long> menuIds;
}