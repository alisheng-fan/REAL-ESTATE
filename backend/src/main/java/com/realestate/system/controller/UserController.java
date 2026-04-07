package com.realestate.system.controller;

import com.realestate.common.GlobalResult;
import jakarta.validation.Valid;
import com.realestate.system.domain.dto.UserDTO;
import com.realestate.system.domain.vo.UserVO;
import com.realestate.system.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/system/user")
@RequiredArgsConstructor
public class UserController {

    private final IUserService userService;

    @GetMapping("/list")
    public GlobalResult<List<UserVO>> listUsers(@ModelAttribute UserDTO dto) {
        return GlobalResult.success(userService.listUsers(dto));
    }

    @GetMapping("/{id}")
    public GlobalResult<UserVO> getUserById(@PathVariable Long id) {
        return GlobalResult.success(userService.getUserInfo(id));
    }

    @PostMapping
    public GlobalResult<Void> addUser(@Valid @RequestBody UserDTO dto) {
        userService.addUser(dto);
        return GlobalResult.success();
    }

    @PutMapping("/{id}")
    public GlobalResult<Void> updateUser(@PathVariable Long id, @Valid @RequestBody UserDTO dto) {
        dto.setId(id);
        userService.updateUser(dto);
        return GlobalResult.success();
    }

    @DeleteMapping("/{id}")
    public GlobalResult<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return GlobalResult.success();
    }

    @PutMapping("/{id}/reset-pwd")
    public GlobalResult<Void> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return GlobalResult.success();
    }

    @PutMapping("/{id}/roles")
    public GlobalResult<Void> assignRoles(@PathVariable Long id, @RequestBody List<Long> roleIds) {
        userService.assignRoles(id, roleIds);
        return GlobalResult.success();
    }

    @GetMapping("/{id}/roles")
    public GlobalResult<List<Long>> getUserRoles(@PathVariable Long id) {
        return GlobalResult.success(userService.getRoleIdsByUserId(id));
    }
}