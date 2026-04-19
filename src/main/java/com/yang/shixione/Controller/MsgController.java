package com.yang.shixione.Controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yang.shixione.DTO.MsgDTO; // 包名小写
import com.yang.shixione.Service.MsgUnreadCountService; // 包名小写
import com.yang.shixione.Service.UserMsgService; // 包名小写
import com.yang.shixione.common.Result.ReturnResult; // 路径修正（按之前的包结构）
import com.yang.shixione.entity.UserMsg;
import com.yang.shixione.mq.producer.MsgProducer;
import jakarta.servlet.http.HttpServletRequest; // Spring Boot 3.x用jakarta，不是javax
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 消息接口Controller（适配JWT鉴权，从Token获取用户ID）
 */
@RestController
@Slf4j
@RequestMapping("/msg")
public class MsgController {
    @Autowired
    private MsgProducer msgProducer;
    @Autowired
    private UserMsgService userMsgService;
    @Autowired
    private MsgUnreadCountService msgUnreadCountService;

    // 1. 模拟发送消息（适配JWT，支持给他人发/给自己发）
    @PostMapping("/send")
    public ReturnResult<Void> sendMsg(@RequestBody MsgDTO msgDTO, HttpServletRequest request) {
        // 从Token获取当前登录用户ID（拦截器已解析并存入request）
        Long loginUserId = (Long) request.getAttribute("userId");

        System.out.println("master的修改");
        // 如果前端没传接收人ID，默认发给登录用户自己
        if (msgDTO.getUserId() == null) {
            msgDTO.setUserId(loginUserId);
            log.info("未指定接收人，默认发送给当前登录用户：{}", loginUserId);
        }

        msgProducer.sendMsg(msgDTO);
        log.info("消息发送成功，接收人ID：{}，消息类型：{}", msgDTO.getUserId(), msgDTO.getMsgType());
        return ReturnResult.success();
    }

    // 2. 获取用户未读消息数（从Token取userId，不用传参）
    @GetMapping("/unread")
    public ReturnResult<Integer> unreadMsg(HttpServletRequest request) {
        // 从Token解析用户ID，无需前端传参
        Long userId = (Long) request.getAttribute("userId");
        Integer unreadNum = msgUnreadCountService.getUnread(userId);
        log.info("用户{}未读消息数：{}", userId, unreadNum);
        return ReturnResult.success(unreadNum);
    }

    // 3. 获取用户消息列表(分页)（从Token取userId，规范参数名）
    @GetMapping("/list")
    public ReturnResult<IPage<UserMsg>> getMsgList(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer pageNum, // 规范命名：pageNum（不是pagenum）
            @RequestParam(defaultValue = "10") Integer pageSize // 规范命名：pageSize（不是pagesize）
    ) {
        // 从Token解析用户ID
        Long userId = (Long) request.getAttribute("userId");
        IPage<UserMsg> msgList = userMsgService.getMsgList(userId, pageNum, pageSize);
        log.info("用户{}消息列表查询成功，总条数：{}", userId, msgList.getTotal());
        return ReturnResult.success(msgList);
    }

    // 4. 单条消息标为已读（从Token取userId，修复拼写错误）
    @PostMapping("/read/{msgId}")
    public ReturnResult<Void> readMsg(@PathVariable Long msgId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        System.out.println("为什么我一修改代码推送就失败");
        try {
            userMsgService.readMsg(msgId, userId);
            log.info("用户{}消息{}标为已读成功", userId, msgId);
            return ReturnResult.success();
        } catch (Exception e) {
            log.error("用户{}消息{}标为已读失败", userId, msgId, e);
            return ReturnResult.fail(e.getMessage());
        }

    }

    // 5. 全部消息标为已读（从Token取userId）
    @PostMapping("/read/all")
    public ReturnResult<Void> readAllMsg(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        try {
            userMsgService.readAllMsg(userId);
            log.info("用户{}所有消息标为已读成功", userId);
            return ReturnResult.success();
        } catch (Exception e) {
            log.error("用户{}所有消息标为已读失败", userId, e);
            return ReturnResult.fail(e.getMessage());
        }
    }

    // 6. 删除消息（从Token取userId，增加日志+异常处理）
    @PostMapping("/delete/{msgId}")
    public ReturnResult<Void> deleteMsg(@PathVariable Long msgId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        try {
            userMsgService.delete(userId, msgId);
            log.info("用户{}消息{}删除成功", userId, msgId);
            return ReturnResult.success();
        } catch (Exception e) {
            log.error("用户{}消息{}删除失败", userId, msgId, e);
            return ReturnResult.fail(e.getMessage());
        }
    }
}
