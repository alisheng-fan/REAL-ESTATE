package com.realestate.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.realestate.system.domain.dto.LoginDTO;
import com.realestate.system.domain.dto.UserDTO;
import com.realestate.system.domain.vo.UserVO;
import com.realestate.system.domain.entity.SysUser;
import com.realestate.system.domain.entity.SysUserRole;
import com.realestate.system.mapper.SysUserMapper;
import com.realestate.system.mapper.SysUserRoleMapper;
import com.realestate.system.service.IJwtService;
import com.realestate.system.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements IUserService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final IJwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public String login(LoginDTO dto) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (user.getStatus() != 1) {
            throw new RuntimeException("账号已被禁用");
        }
        return jwtService.generateAccessToken(user.getId(), user.getUsername());
        // TODO: In production, also generate and return a refresh token for session renewal
    }

    @Override
    public UserVO getUserInfo(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setDeptId(user.getDeptId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setAvatar(user.getAvatar());
        vo.setStatus(user.getStatus());
        vo.setRoleIds(getRoleIdsByUserId(userId));
        return vo;
    }

    @Override
    public List<UserVO> listUsers(UserDTO dto) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (dto.getDeptId() != null) wrapper.eq(SysUser::getDeptId, dto.getDeptId());
        if (dto.getUsername() != null) wrapper.like(SysUser::getUsername, dto.getUsername());
        if (dto.getStatus() != null) wrapper.eq(SysUser::getStatus, dto.getStatus());
        List<SysUser> users = userMapper.selectList(wrapper);
        List<UserVO> list = new ArrayList<>();
        for (SysUser user : users) {
            UserVO vo = new UserVO();
            vo.setId(user.getId());
            vo.setDeptId(user.getDeptId());
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
            vo.setEmail(user.getEmail());
            vo.setPhone(user.getPhone());
            vo.setStatus(user.getStatus());
            list.add(vo);
        }
        return list;
    }

    @Override
    @Transactional
    public void addUser(UserDTO dto) {
        SysUser user = new SysUser();
        user.setDeptId(dto.getDeptId());
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode("123456"));
        // TODO: Replace hardcoded default password with secure password generation mechanism
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        userMapper.insert(user);
    }

    @Override
    public void updateUser(UserDTO dto) {
        SysUser user = userMapper.selectById(dto.getId());
        if (user == null) throw new RuntimeException("用户不存在");
        user.setDeptId(dto.getDeptId());
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setStatus(dto.getStatus());
        userMapper.updateById(user);
    }

    @Override
    public void deleteUser(Long id) {
        userMapper.deleteById(id);
    }

    @Override
    public void resetPassword(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) throw new RuntimeException("用户不存在");
        user.setPassword(passwordEncoder.encode("123456"));
        // TODO: Replace hardcoded default password with secure password generation mechanism
        userMapper.updateById(user);
    }

    @Override
    @Transactional
    public void assignRoles(Long userId, List<Long> roleIds) {
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
        for (Long roleId : roleIds) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            userRoleMapper.insert(ur);
        }
    }

    @Override
    public List<Long> getRoleIdsByUserId(Long userId) {
        List<SysUserRole> userRoles = userRoleMapper.selectList(
            new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
        return userRoles.stream().map(SysUserRole::getRoleId).toList();
    }
}