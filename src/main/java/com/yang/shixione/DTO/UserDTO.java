package com.yang.shixione.DTO;

import lombok.Data;
import net.sf.jsqlparser.expression.DateTimeLiteralExpression;

@Data
public class UserDTO {

    private String username;
    private String password;
    private String nickname;

}
