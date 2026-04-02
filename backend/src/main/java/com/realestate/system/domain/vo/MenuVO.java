package com.realestate.system.domain.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class MenuVO {
    private Long id;
    private Long parentId;
    private String name;
    private String path;
    private String component;
    private Integer type;
    private String perms;
    private String icon;
    private Integer sort;
    private Integer status;
    private LocalDateTime createTime;
    private List<MenuVO> children;
}