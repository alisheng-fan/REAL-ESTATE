package com.realestate.system.controller;

import com.realestate.common.GlobalResult;
import com.realestate.system.domain.dto.RoleDTO;
import com.realestate.system.domain.vo.RoleVO;
import com.realestate.system.service.IRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/system/role")
@RequiredArgsConstructor
public class RoleController {

    private final IRoleService roleService;

    @GetMapping("/list")
    public GlobalResult<List<RoleVO>> listRoles() {
        return GlobalResult.success(roleService.listRoles());
    }

    @GetMapping("/{id}")
    public GlobalResult<RoleVO> getRoleById(@PathVariable Long id) {
        return GlobalResult.success(roleService.getRoleById(id));
    }

    @PostMapping
    public GlobalResult<Void> addRole(@RequestBody RoleDTO dto) {
        roleService.addRole(dto);
        return GlobalResult.success();
    }

    @PutMapping("/{id}")
    public GlobalResult<Void> updateRole(@PathVariable Long id, @RequestBody RoleDTO dto) {
        dto.setId(id);
        roleService.updateRole(dto);
        return GlobalResult.success();
    }

    @DeleteMapping("/{id}")
    public GlobalResult<Void> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return GlobalResult.success();
    }

    @PutMapping("/{id}/menus")
    public GlobalResult<Void> assignMenus(@PathVariable Long id, @RequestBody List<Long> menuIds) {
        roleService.assignMenus(id, menuIds);
        return GlobalResult.success();
    }

    @GetMapping("/{id}/menus")
    public GlobalResult<List<Long>> getRoleMenus(@PathVariable Long id) {
        return GlobalResult.success(roleService.getMenuIdsByRoleId(id));
    }
}