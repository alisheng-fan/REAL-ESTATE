package com.realestate.system.service;

import com.realestate.system.domain.dto.MenuDTO;
import com.realestate.system.domain.vo.MenuVO;
import java.util.List;

public interface IMenuService {
    List<MenuVO> getMenuTree();
    MenuVO getMenuById(Long id);
    void addMenu(MenuDTO dto);
    void updateMenu(MenuDTO dto);
    void deleteMenu(Long id);
}