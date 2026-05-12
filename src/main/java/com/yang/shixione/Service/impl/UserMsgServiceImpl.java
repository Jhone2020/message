package com.yang.shixione.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yang.shixione.common.exception.MsgBusinessException;
import com.yang.shixione.mapper.UserMsgMapper;
import com.yang.shixione.Service.MsgUnreadCountService;
import com.yang.shixione.Service.UserMsgService;
import com.yang.shixione.entity.UserMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Slf4j
@Service
public class UserMsgServiceImpl extends ServiceImpl<UserMsgMapper, UserMsg> implements UserMsgService {
    @Autowired
    private MsgUnreadCountService msgUnreadCountService;
    //获取用户列表
    @Override
    public IPage<UserMsg> getMsgList(Long userId, Integer pagenum, Integer pagesize) {
        log.info("getMsgList - userId: {}, pagenum: {}, pagesize: {}", userId, pagenum, pagesize);
        
        IPage<UserMsg> page =new Page<>(pagenum,pagesize);
        LambdaQueryWrapper<UserMsg> queryWrapper = new LambdaQueryWrapper<UserMsg>()
                .eq(UserMsg::getUserId,userId)
                .eq(UserMsg::getDelFlag,0)
                .orderByDesc(UserMsg::getCreateTime);

        IPage<UserMsg> result = this.page(page,queryWrapper);
        log.info("分页结果 - total: {}, records size: {}, current: {}, size: {}", 
            result.getTotal(), result.getRecords().size(), result.getCurrent(), result.getSize());
        
        return result;
    }

    //单条消息标为已读
    @Override
    public void readMsg(Long msgId, Long userId) {
        //查询该用户存在不存在，同时检查是否已删除
        LambdaQueryWrapper<UserMsg> wrapper = new LambdaQueryWrapper<UserMsg>()
                .eq(UserMsg::getId, msgId)
                .eq(UserMsg::getUserId, userId)
                .eq(UserMsg::getDelFlag, 0);
        UserMsg userMsg = this.getOne(wrapper);
        
        if(userMsg==null){
            throw new RuntimeException("消息不存在或者无权限");
        }
        //如果已读，直接返回
        if(userMsg.getIsRead()==1){
            return;
        }
        //更新为已读
        userMsg.setIsRead(1);
        userMsg.setReadTime(new Date());
        this.updateById(userMsg);
        //未读数减一
        msgUnreadCountService.decrUnread(userId);
    }

    //全部消息标为已读
    @Override
    public void readAllMsg(Long userId) {

        //编辑查询未读消息的语句
        LambdaQueryWrapper<UserMsg> wrapper=new LambdaQueryWrapper<UserMsg>()
                .eq(UserMsg::getUserId,userId)
                .eq(UserMsg::getIsRead,0)
                //没被逻辑删除的消息
                .eq(UserMsg::getDelFlag,0);
        UserMsg updateUserMsg=new UserMsg();
        updateUserMsg.setIsRead(1);
        updateUserMsg.setReadTime(new Date());
        this.update(updateUserMsg,wrapper);
        //清空未读数
        msgUnreadCountService.clearUnread(userId);

    }

    //根据id删除消息（逻辑删除）
    @Override
    public void delete(Long userId, Long msgId) {
        UserMsg msg = this.getById(msgId);
        // 1. 消息不存在
        if (msg == null) {
            throw new MsgBusinessException(400, "消息不存在");
        }
        // 2. 不是你的消息 → 才报错无权删除
        if (!msg.getUserId().equals(userId)) {
            throw new MsgBusinessException(400, "无权删除");
        }
        // 3. 使用MyBatis Plus的逻辑删除
        this.removeById(msgId);
    }


}
