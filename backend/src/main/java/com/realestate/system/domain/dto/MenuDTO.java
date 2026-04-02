package com.realestate.system.domain.dto;

import lombok.Data;

@Data
public class MenuDTO {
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
}