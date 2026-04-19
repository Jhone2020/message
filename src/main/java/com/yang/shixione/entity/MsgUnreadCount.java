package com.yang.shixione.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("msg_unread_count")
public class MsgUnreadCount {
    // 主键是用户ID，不是自增，所以用INPUT
    @TableId(type = com.baomidou.mybatisplus.annotation.IdType.INPUT)
    private Long userId;          // 用户ID
    private Integer unreadNum;    // 未读消息数
    private Date updateTime;      // 更新时间（数据库自动更新）
}