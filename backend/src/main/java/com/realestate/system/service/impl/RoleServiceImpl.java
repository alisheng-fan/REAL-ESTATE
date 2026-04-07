package com.realestate.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.realestate.system.domain.dto.RoleDTO;
import com.realestate.system.domain.vo.RoleVO;
import com.realestate.system.domain.entity.SysRole;
import com.realestate.system.domain.entity.SysRoleMenu;
import com.realestate.system.mapper.SysRoleMapper;
import com.realestate.system.mapper.SysRoleMenuMapper;
import com.realestate.system.service.IRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements IRoleService {

    private final SysRoleMapper roleMapper;
    private final SysRoleMenuMapper roleMenuMapper;

    @Override
    public List<RoleVO> listRoles() {
        List<SysRole> roles = roleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                .orderByAsc(SysRole::getSort));
        List<RoleVO> list = new ArrayList<>();
        for (SysRole role : roles) {
            RoleVO vo = new RoleVO();
            vo.setId(role.getId());
            vo.setName(role.getName());
            vo.setCode(role.getCode());
            vo.setSort(role.getSort());
            vo.setRemark(role.getRemark());
            vo.setStatus(role.getStatus());
            vo.setCreateTime(role.getCreateTime());
            list.add(vo);
        }
        return list;
    }

    @Override
    public RoleVO getRoleById(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) throw new RuntimeException("角色不存在");
        RoleVO vo = new RoleVO();
        vo.setId(role.getId());
        vo.setName(role.getName());
        vo.setCode(role.getCode());
        vo.setSort(role.getSort());
        vo.setRemark(role.getRemark());
        vo.setStatus(role.getStatus());
        return vo;
    }

    @Override
    public void addRole(RoleDTO dto) {
        SysRole role = new SysRole();
        role.setName(dto.getName());
        role.setCode(dto.getCode());
        role.setSort(dto.getSort() != null ? dto.getSort() : 0);
        role.setRemark(dto.getRemark());
        role.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        roleMapper.insert(role);
    }

    @Override
    public void updateRole(RoleDTO dto) {
        SysRole role = roleMapper.selectById(dto.getId());
        if (role == null) throw new RuntimeException("角色不存在");
        role.setName(dto.getName());
        role.setCode(dto.getCode());
        role.setSort(dto.getSort());
        role.setRemark(dto.getRemark());
        role.setStatus(dto.getStatus());
        roleMapper.updateById(role);
    }

    @Override
    public void deleteRole(Long id) {
        roleMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                SysRoleMenu rm = new SysRoleMenu();
                rm.setRoleId(roleId);
                rm.setMenuId(menuId);
                roleMenuMapper.insert(rm);
            }
        }
    }

    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        List<SysRoleMenu> roleMenus = roleMenuMapper.selectList(
                new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));
        List<Long> menuIds = new ArrayList<>();
        for (SysRoleMenu rm : roleMenus) {
            menuIds.add(rm.getMenuId());
        }
        return menuIds;
    }
}