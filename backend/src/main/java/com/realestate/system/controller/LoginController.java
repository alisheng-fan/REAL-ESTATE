package com.realestate.system.controller;

import com.realestate.common.GlobalResult;
import com.realestate.system.domain.dto.LoginDTO;
import com.realestate.system.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/system")
@RequiredArgsConstructor
public class LoginController {

    private final IUserService userService;

    @PostMapping("/login")
    public GlobalResult<Map<String, String>> login(@RequestBody LoginDTO dto) {
        String token = userService.login(dto);
        return GlobalResult.success(Map.of("token", token));
    }

    @PostMapping("/logout")
    public GlobalResult<Void> logout() {
        return GlobalResult.success();
    }

    @GetMapping("/user/info")
    public GlobalResult<Object> getUserInfo(Authentication authentication) {
        if (authentication == null) {
            return GlobalResult.error(401, "unauthorized");
        }
        Long userId = (Long) authentication.getPrincipal();
        return GlobalResult.success(userService.getUserInfo(userId));
    }
}