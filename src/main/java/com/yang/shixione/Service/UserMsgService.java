package com.yang.shixione.Service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yang.shixione.entity.UserMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
public interface UserMsgService extends IService<UserMsg> {
    IPage<UserMsg> getMsgList(Long userId, Integer pagenum, Integer pagesize);

    void readMsg(Long msgId, Long userId);

    void readAllMsg(Long userId);


    void delete(Long userId, Long msgId);
}
