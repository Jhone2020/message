package com.yang.shixione.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user")  // 指定数据库表名
public class User {

    @TableId(type = IdType.AUTO)  // 主键，自动递增
    private Long id;

    private String username;   // 账号

    private String password;   // 密码（加密后）

    private String nickname;   // 昵称


    @TableField(fill = FieldFill.INSERT)  // 插入时自动填充
    private LocalDateTime createTime;      // 注册时间
}