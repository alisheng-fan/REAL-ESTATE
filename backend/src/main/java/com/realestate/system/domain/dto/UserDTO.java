package com.realestate.system.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    private Long deptId;

    @NotBlank(message = "Username cannot be blank")
    private String username;

    private String nickname;

    private String email;

    private String phone;
    private Integer status;
}