package com.yang.shixione.DTO;

import lombok.Data;

@Data
public class LoginVO {
    private Long userId;//用户ID
    private String token;//生成的Jwt Token
    private String username;//用户名

}
