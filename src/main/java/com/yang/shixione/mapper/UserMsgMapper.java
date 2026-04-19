package com.yang.shixione.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yang.shixione.entity.UserMsg;
import org.apache.ibatis.annotations.Mapper;

@Mapper
//消息主题表实例
public interface UserMsgMapper extends BaseMapper<UserMsg> {
}
