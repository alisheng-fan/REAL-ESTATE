package com.realestate.system.service;

import com.realestate.system.domain.dto.RoleDTO;
import com.realestate.system.domain.vo.RoleVO;
import java.util.List;

public interface IRoleService {
    List<RoleVO> listRoles();
    RoleVO getRoleById(Long id);
    void addRole(RoleDTO dto);
    void updateRole(RoleDTO dto);
    void deleteRole(Long id);
    void assignMenus(Long roleId, List<Long> menuIds);
    List<Long> getMenuIdsByRoleId(Long roleId);
}