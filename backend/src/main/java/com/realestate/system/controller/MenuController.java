package com.realestate.system.controller;

import com.realestate.common.GlobalResult;
import com.realestate.system.domain.dto.MenuDTO;
import com.realestate.system.domain.vo.MenuVO;
import com.realestate.system.service.IMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/system/menu")
@RequiredArgsConstructor
public class MenuController {

    private final IMenuService menuService;

    @GetMapping("/list")
    public GlobalResult<List<MenuVO>> getMenuTree() {
        return GlobalResult.success(menuService.getMenuTree());
    }

    @GetMapping("/{id}")
    public GlobalResult<MenuVO> getMenuById(@PathVariable Long id) {
        return GlobalResult.success(menuService.getMenuById(id));
    }

    @PostMapping
    public GlobalResult<Void> addMenu(@RequestBody MenuDTO dto) {
        menuService.addMenu(dto);
        return GlobalResult.success();
    }

    @PutMapping("/{id}")
    public GlobalResult<Void> updateMenu(@PathVariable Long id, @RequestBody MenuDTO dto) {
        dto.setId(id);
        menuService.updateMenu(dto);
        return GlobalResult.success();
    }

    @DeleteMapping("/{id}")
    public GlobalResult<Void> deleteMenu(@PathVariable Long id) {
        menuService.deleteMenu(id);
        return GlobalResult.success();
    }
}