package com.realestate.system.service;

import com.realestate.system.domain.dto.LoginDTO;
import com.realestate.system.domain.dto.UserDTO;
import com.realestate.system.domain.vo.UserVO;
import java.util.List;

public interface IUserService {
    String login(LoginDTO dto);
    UserVO getUserInfo(Long userId);
    List<UserVO> listUsers(UserDTO dto);
    void addUser(UserDTO dto);
    void updateUser(UserDTO dto);
    void deleteUser(Long id);
    void resetPassword(Long id);
    void assignRoles(Long userId, List<Long> roleIds);
    List<Long> getRoleIdsByUserId(Long userId);
}