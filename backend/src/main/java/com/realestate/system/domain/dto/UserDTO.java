package com.realestate.system.domain.dto;

import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    private Long deptId;
    private String username;
    private String nickname;
    private String email;
    private String phone;
    private Integer status;
}