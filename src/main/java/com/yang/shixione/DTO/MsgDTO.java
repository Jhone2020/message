package com.yang.shixione.DTO;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

//MQ消息体
@Data
public class MsgDTO implements Serializable {

    private Long userId; // 接受者id
    private String msgTitle; // 对应msg_title
    private String msgContent; // 对应msg_content
    private Integer msgType; // 对应msg_type

    private String businessId; // 对应business_id
    private Long senduserId;//发送者id
}
