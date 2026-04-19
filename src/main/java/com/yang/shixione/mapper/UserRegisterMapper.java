package com.yang.shixione.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yang.shixione.DTO.UserDTO;
import com.yang.shixione.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserRegisterMapper extends BaseMapper<User> {

}
