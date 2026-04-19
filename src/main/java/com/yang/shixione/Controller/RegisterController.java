package com.yang.shixione.Controller;

import com.yang.shixione.DTO.UserDTO;
import com.yang.shixione.Service.UserRegisterService;
import com.yang.shixione.common.Result.ReturnResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/user")
public class RegisterController {

    @Autowired
    UserRegisterService userRegisterService;

    @PostMapping("/register")
    public ReturnResult<String> register(@RequestBody UserDTO userDTO){

        try {
            if(userRegisterService.isUsernameExist(userDTO.getUsername())){

                return ReturnResult.fail(400, "用户名已存在");
            }

            userRegisterService.register(userDTO);
            return ReturnResult.success("注册成功");
        }
        catch (Exception e){

            return ReturnResult.fail(400, e.getMessage());


        }




    }
}
