package com.yang.shixione.Controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yang.shixione.Service.UserRegisterService;
import com.yang.shixione.common.Result.ReturnResult;
import com.yang.shixione.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserRegisterService userRegisterService;

    @GetMapping("/list")
    public ReturnResult<List<User>> getUserList(HttpServletRequest request) {
        Long loginUserId = (Long) request.getAttribute("userId");
        log.info("当前登录用户ID: {}", loginUserId);
        
        List<User> allUsers = userRegisterService.list();
        log.info("数据库中所有用户数量: {}", allUsers.size());
        allUsers.forEach(user -> log.info("数据库用户: id={}, username={}", user.getId(), user.getUsername()));
        
        log.info("直接返回所有用户（不排除当前用户）");
        return ReturnResult.success(allUsers);
    }
}
