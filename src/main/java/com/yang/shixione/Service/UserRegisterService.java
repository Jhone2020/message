package com.yang.shixione.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yang.shixione.DTO.UserDTO;
import com.yang.shixione.entity.User;

public interface UserRegisterService extends IService<User> {
    boolean isUsernameExist(String username);

    void register(UserDTO userDTO);

    boolean isExistsUser(String username, String password);


    Long getuserId(String username);
}
