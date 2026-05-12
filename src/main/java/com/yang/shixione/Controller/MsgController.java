package com.yang.shixione.Controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yang.shixione.DTO.MsgDTO;
import com.yang.shixione.Service.MsgUnreadCountService;
import com.yang.shixione.Service.UserMsgService;
import com.yang.shixione.Service.UserRegisterService;
import com.yang.shixione.common.Result.ReturnResult;
import com.yang.shixione.entity.User;
import com.yang.shixione.entity.UserMsg;
import com.yang.shixione.mq.producer.MsgProducer;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    @Autowired
    private UserRegisterService userRegisterService;

    // 1. 模拟发送消息
    @PostMapping("/send")
    public ReturnResult<Void> sendMsg(@RequestBody MsgDTO msgDTO, HttpServletRequest request) {
        // 从Token获取当前登录用户ID（拦截器已解析并存入request）
        Long loginUserId = (Long) request.getAttribute("userId");

        // 如果前端没传接收人ID就报错
        if (msgDTO.getUserId() == null) {
            return ReturnResult.fail("发送失败,没有指定接收人ID");
        }else if(msgDTO.getUserId().equals(loginUserId)){
            return ReturnResult.fail("发送失败不能给自己发消息");
        }
        msgDTO.setSenduserId(loginUserId);
        msgProducer.sendMsg(msgDTO);
        log.info("消息发送成功，接收人ID：{}，消息类型：{}", msgDTO.getUserId(), msgDTO.getMsgType());
        return ReturnResult.success();
    }

    // 2. 发送给所有用户
    @PostMapping("/send/all")
    public ReturnResult<String> sendMsgToAll(@RequestBody MsgDTO msgDTO, HttpServletRequest request) {
        Long loginUserId = (Long) request.getAttribute("userId");
        
        // 获取所有其他用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .ne(User::getId, loginUserId);
        List<User> userList = userRegisterService.list(wrapper);
        
        if (userList.isEmpty()) {
            return ReturnResult.fail("没有其他用户可以发送");
        }
        
        // 遍历发送给每个用户
        for (User user : userList) {
            MsgDTO dto = new MsgDTO();
            dto.setUserId(user.getId());
            dto.setMsgTitle(msgDTO.getMsgTitle());
            dto.setMsgContent(msgDTO.getMsgContent());
            dto.setMsgType(msgDTO.getMsgType());
            dto.setSenduserId(loginUserId);
            msgProducer.sendMsg(dto);
        }
        
        log.info("群发消息成功，共发送给{}个用户", userList.size());
        return ReturnResult.success("群发成功，共发送给" + userList.size() + "个用户");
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
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        // 从Token解析用户ID
        Long userId = (Long) request.getAttribute("userId");
        log.info("查询消息列表 - 用户ID: {}, pageNum: {}, pageSize: {}", userId, pageNum, pageSize);
        
        IPage<UserMsg> msgList = userMsgService.getMsgList(userId, pageNum, pageSize);
        log.info("查询结果 - 总条数: {}, 当前页条数: {}, 记录: {}", 
            msgList.getTotal(), msgList.getRecords().size(), msgList.getRecords());
        return ReturnResult.success(msgList);
    }

    // 4. 单条消息标为已读
    @PostMapping("/read/{msgId}")
    public ReturnResult<Void> readMsg(@PathVariable Long msgId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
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
