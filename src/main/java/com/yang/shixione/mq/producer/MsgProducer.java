package com.yang.shixione.mq.producer;


import com.yang.shixione.DTO.MsgDTO;
import com.yang.shixione.common.exception.MsgBusinessException;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

//MQ生产者
@Slf4j
@Component
public class MsgProducer {

    @Autowired
    private RocketMQTemplate rocketMQTemplate;
    public void sendMsg(MsgDTO msgDTO) {
        try{
            //topic:tag格式，topic=msg_topic,tag=msg_tag
            rocketMQTemplate.convertAndSend("msg_topic:msg_tag", msgDTO);
            log.info("MQ消息发送成功，接收人ID:{} 发送人ID:{}",msgDTO.getUserId(), msgDTO.getSenduserId());
        } catch (Exception e){
            log.error("MQ消息发送失败",e);
            throw new MsgBusinessException("消息发送失败："+e.getMessage());
        }
    }
}
