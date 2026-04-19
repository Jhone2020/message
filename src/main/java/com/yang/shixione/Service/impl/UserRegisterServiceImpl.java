package com.yang.shixione.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yang.shixione.DTO.UserDTO;
import com.yang.shixione.Service.UserRegisterService;
import com.yang.shixione.entity.User;
import com.yang.shixione.mapper.UserRegisterMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;


@Service
@Slf4j
public class UserRegisterServiceImpl extends ServiceImpl<UserRegisterMapper, User> implements UserRegisterService {
    @Override
    public boolean isUsernameExist(String username) {
        LambdaQueryWrapper<User> queryWrapper = new QueryWrapper<User>().lambda();
        queryWrapper.eq(User::getUsername, username);

        return this.count(queryWrapper)> 0;
    }

    @Override
    public void register(UserDTO userDTO) {

        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setPassword(userDTO.getPassword());
        user.setNickname(userDTO.getNickname());
        user.setCreateTime(LocalDateTime.now());

        this.save(user);


    }

    @Override
    public boolean isExistsUser(String username, String password) {
        LambdaQueryWrapper<User> queryWrapper = new QueryWrapper<User>().lambda();
        queryWrapper.eq(User::getUsername, username)
                    .eq(User::getPassword, password);
        return this.count(queryWrapper)>0;
    }

    @Override
    public Long getuserId(String username) {
        LambdaQueryWrapper<User> queryWrapper = new QueryWrapper<User>().lambda();
        queryWrapper.eq(User::getUsername, username);

        return this.getOne(queryWrapper).getId();
    }


}
