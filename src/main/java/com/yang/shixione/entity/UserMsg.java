package com.yang.shixione.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
//消息主表体
@TableName("user_msg") // 对应消息主表
public class UserMsg {
    private Long id;
    private Long userId; // 对应user_id
    private String msgTitle; // 对应msg_title
    private String msgContent; // 对应msg_content
    private Integer msgType; // 对应msg_type
    private Integer isRead; // 对应is_read
    private Date createTime; // 对应create_time
    private Date readTime; // 对应read_time
    private String businessId; // 对应business_id
    @TableLogic
    private Integer delFlag; // 逻辑删除标记
    private Long senduserId;//发送者id
}
