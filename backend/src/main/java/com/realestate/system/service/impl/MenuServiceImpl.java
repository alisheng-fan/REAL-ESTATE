package com.realestate.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.realestate.system.domain.dto.MenuDTO;
import com.realestate.system.domain.vo.MenuVO;
import com.realestate.system.domain.entity.SysMenu;
import com.realestate.system.mapper.SysMenuMapper;
import com.realestate.system.service.IMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements IMenuService {

    private final SysMenuMapper menuMapper;

    @Override
    public List<MenuVO> getMenuTree() {
        List<SysMenu> allMenus = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getStatus, 1)
                .orderByAsc(SysMenu::getSort));
        return buildTree(allMenus);
    }

    private List<MenuVO> buildTree(List<SysMenu> menus) {
        Map<Long, List<SysMenu>> childrenMap = menus.stream()
                .filter(m -> m.getParentId() != null && m.getParentId() != 0)
                .collect(Collectors.groupingBy(SysMenu::getParentId));
        List<MenuVO> rootMenus = new ArrayList<>();
        for (SysMenu menu : menus) {
            if (menu.getParentId() == null || menu.getParentId() == 0) {
                MenuVO vo = convertToVO(menu);
                vo.setChildren(buildChildren(menu.getId(), childrenMap));
                rootMenus.add(vo);
            }
        }
        return rootMenus;
    }

    private List<MenuVO> buildChildren(Long parentId, Map<Long, List<SysMenu>> childrenMap) {
        List<MenuVO> children = new ArrayList<>();
        List<SysMenu> childMenus = childrenMap.get(parentId);
        if (childMenus != null) {
            for (SysMenu menu : childMenus) {
                MenuVO vo = convertToVO(menu);
                vo.setChildren(buildChildren(menu.getId(), childrenMap));
                children.add(vo);
            }
        }
        return children;
    }

    private MenuVO convertToVO(SysMenu menu) {
        MenuVO vo = new MenuVO();
        vo.setId(menu.getId());
        vo.setParentId(menu.getParentId());
        vo.setName(menu.getName());
        vo.setPath(menu.getPath());
        vo.setComponent(menu.getComponent());
        vo.setType(menu.getType());
        vo.setPerms(menu.getPerms());
        vo.setIcon(menu.getIcon());
        vo.setSort(menu.getSort());
        vo.setStatus(menu.getStatus());
        vo.setCreateTime(menu.getCreateTime());
        return vo;
    }

    @Override
    public MenuVO getMenuById(Long id) {
        SysMenu menu = menuMapper.selectById(id);
        if (menu == null) throw new RuntimeException("菜单不存在");
        return convertToVO(menu);
    }

    @Override
    public void addMenu(MenuDTO dto) {
        SysMenu menu = new SysMenu();
        menu.setParentId(dto.getParentId() != null ? dto.getParentId() : 0);
        menu.setName(dto.getName());
        menu.setPath(dto.getPath());
        menu.setComponent(dto.getComponent());
        menu.setType(dto.getType());
        menu.setPerms(dto.getPerms());
        menu.setIcon(dto.getIcon());
        menu.setSort(dto.getSort() != null ? dto.getSort() : 0);
        menu.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        menuMapper.insert(menu);
    }

    @Override
    public void updateMenu(MenuDTO dto) {
        SysMenu menu = menuMapper.selectById(dto.getId());
        if (menu == null) throw new RuntimeException("菜单不存在");
        menu.setName(dto.getName());
        menu.setPath(dto.getPath());
        menu.setComponent(dto.getComponent());
        menu.setType(dto.getType());
        menu.setPerms(dto.getPerms());
        menu.setIcon(dto.getIcon());
        menu.setSort(dto.getSort());
        menu.setStatus(dto.getStatus());
        menuMapper.updateById(menu);
    }

    @Override
    @Transactional
    public void deleteMenu(Long id) {
        menuMapper.delete(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getId, id)
                .or()
                .eq(SysMenu::getParentId, id));
    }
}