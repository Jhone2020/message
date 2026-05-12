package com.yang.shixione.Controller;

import com.yang.shixione.DTO.LoginDTO;
import com.yang.shixione.DTO.LoginVO;
import com.yang.shixione.Service.UserRegisterService;
import com.yang.shixione.common.Result.ReturnResult;
import com.yang.shixione.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class LoginController {
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    UserRegisterService userRegisterService;



    @PostMapping("/login")
    public ReturnResult<LoginVO> login(@RequestBody LoginDTO loginDTO){


        if(userRegisterService.isExistsUser(loginDTO.getUsername(),loginDTO.getPassword())){


            //获取用户ID
            Long userId = userRegisterService.getuserId(loginDTO.getUsername());

            //生成JWt Token

            String token = jwtUtil.generateToken(userId);

            //组装返回结果
            LoginVO loginVO=new LoginVO();
            loginVO.setUserId(userId);
            loginVO.setToken(token);
            loginVO.setUsername(loginDTO.getUsername());

            return ReturnResult.success(loginVO);
        }else {
            return ReturnResult.fail(401,"用户名或密码错误");
        }



    }
}
