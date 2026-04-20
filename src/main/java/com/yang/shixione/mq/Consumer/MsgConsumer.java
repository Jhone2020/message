package com.yang.shixione.mq.Consumer;

import com.yang.shixione.DTO.MsgDTO;
import com.yang.shixione.Service.MsgUnreadCountService;
import com.yang.shixione.Service.UserMsgService;
import com.yang.shixione.common.exception.MsgBusinessException;
import com.yang.shixione.entity.UserMsg;
import com.yang.shixione.util.Md5Util;
import com.yang.shixione.websocket.MessageWebSocketHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.concurrent.TimeUnit;

//MQ消费者
@Slf4j
@Component
@RocketMQMessageListener(
        consumerGroup = "msg-consumer-group",//消费者组
        topic = "msg_topic"
)
public class MsgConsumer implements RocketMQListener<MsgDTO> {

    //Redis幂等key前缀(防止重复消费)
    private static final String MQ_UNIQUE_KEY = "msg:mq:unique:";

    @Autowired
    private UserMsgService userMsgService;
    @Autowired
    private MsgUnreadCountService msgUnreadCountService;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 监听并消费MQ消息
     *
     * @param msgDTO
     */
    @Override
    public void onMessage(MsgDTO msgDTO) {
        log.info("开始消费MQ消息，发送者ID:{}, 接收人ID:{}, 消息类型：{}",
                msgDTO.getSenduserId(), msgDTO.getUserId(), msgDTO.getMsgType());

        //1.前置校验：必传参数非空
        if (msgDTO.getUserId() == null || msgDTO.getMsgTitle() == null) {
            log.error("MQ消息参数异常：用户Id消息标题为空，消息体：{}", msgDTO);
            throw new MsgBusinessException(400, "消息参数异常：用户标题不能为空");
        }

        Integer msgType = msgDTO.getMsgType();
        if (msgType == null) {
            msgType = 1;
            msgDTO.setMsgType(msgType);
        }

        //3.幂等性处理：防止重复消费(核心避免一次消息插入多次)
        String unique = this.generateUniqueKey(msgDTO);
        Boolean isFirstConsume = stringRedisTemplate.opsForValue().setIfAbsent(
                unique,
                "1",
                5,//过期时间5分钟（避免redis冗余数据）
                TimeUnit.MINUTES
        );
        //如果不是第一次消费，直接返回（跳过重复处理）
        if (Boolean.FALSE.equals(isFirstConsume)) {
            log.warn("MQ消息已消费，跳过重复处理，唯一标识：{}", unique);
            return;
        }

        try{
            //消息入库（核心业务）
            UserMsg userMsg = new UserMsg();
            userMsg.setUserId(msgDTO.getUserId());           // 接收者ID
            userMsg.setSenduserId(msgDTO.getSenduserId());   // 发送者ID
            userMsg.setMsgTitle(msgDTO.getMsgTitle());
            userMsg.setMsgContent(msgDTO.getMsgContent());

            // 【修复】使用有值的 msgType
            userMsg.setMsgType(msgType);

            userMsg.setBusinessId(msgDTO.getBusinessId());
            userMsg.setIsRead(0);//默认未读
            userMsg.setCreateTime(new Date());
            userMsg.setDelFlag(0);//未删除
            userMsgService.save(userMsg);
            log.info("MQ消息消费成功，消息ID:{}, 发送者:{}, 接收人:{}",
                    userMsg.getId(), msgDTO.getSenduserId(), msgDTO.getUserId());

            //未读消息加1
            msgUnreadCountService.incrUnread(msgDTO.getUserId());

            // ⭐⭐⭐ WebSocket 实时推送消息给接收者（新增）⭐⭐⭐
            sendWebSocketNotification(msgDTO);

        } catch (Exception e) {
            //消费失败，删除Redis幂等Key，允许重试
            stringRedisTemplate.delete(unique);
            log.error("MQ消息消费失败，接收人ID:{}", msgDTO.getUserId());
            throw new MsgBusinessException("消息消费失败："+e.getMessage());
        }
    }

    /**
     * WebSocket 实时推送消息给接收者
     */
    private void sendWebSocketNotification(MsgDTO msgDTO) {
        try {
            // 构建推送消息的 JSON 格式
            String wsMessage = String.format(
                    "{\"type\":\"new_msg\",\"senderId\":%d,\"senderName\":\"\",\"title\":\"%s\",\"content\":\"%s\",\"timestamp\":%d}",
                    msgDTO.getSenduserId(),
                    escapeJson(msgDTO.getMsgTitle()),
                    escapeJson(msgDTO.getMsgContent()),
                    System.currentTimeMillis()
            );

            // 推送给接收者
            MessageWebSocketHandler.sendToUser(msgDTO.getUserId(), wsMessage);
            log.info("WebSocket 消息已推送，接收者: {}", msgDTO.getUserId());
        } catch (Exception e) {
            // WebSocket 推送失败不影响消息存储，只记录日志
            log.error("WebSocket 推送失败，接收者: {}, 错误: {}", msgDTO.getUserId(), e.getMessage());
        }
    }

    /**
     * 转义 JSON 字符串中的特殊字符
     */
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    /**
     * 生成唯一标识（用于幂等性）
     * 规则：用户ID + 消息类型 + 消息内容MD5（避免内容相同的重复消息）
     */
    private String generateUniqueKey(MsgDTO msgDTO) {
        // 内容为空时，用空字符串替代，避免MD5报错
        String content = msgDTO.getMsgContent() == null ? "" : msgDTO.getMsgContent();
        // MD5加密内容
        String contentMd5 = Md5Util.md5(content);

        // ✅ 增加一个【随机UUID】，让每一条消息都唯一，允许发重复内容！
        String uniqueId = java.util.UUID.randomUUID().toString();

        // 拼接唯一Key
        return MQ_UNIQUE_KEY + msgDTO.getUserId() + ":" + msgDTO.getMsgType() + ":" + contentMd5 + ":" + uniqueId;
    }
}