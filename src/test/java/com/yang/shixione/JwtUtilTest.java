package com.yang.shixione;

import com.yang.shixione.ShixioneApplication;
import com.yang.shixione.util.JwtUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = ShixioneApplication.class)
public class JwtUtilTest {

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    public void testGenerateAndParse() {
        // 1. 生成token
        Long userId = 1001L;
        String token = jwtUtil.generateToken(userId);

        // 2. 断言token不为空
        Assertions.assertNotNull(token);

        // 3. 从token中解析userId
        Long parsedUserId = jwtUtil.getUserIdFromToken(token);

        // 4. 断言解析出的userId正确
        Assertions.assertEquals(userId, parsedUserId);
    }

    @Test
    public void testGetUserIdFromToken() {
        Long userId = 1002L;
        String token = jwtUtil.generateToken(userId);
        Long result = jwtUtil.getUserIdFromToken(token);
        Assertions.assertEquals(userId, result);
    }

    @Test
    public void testValidateToken() {
        Long userId = 1003L;
        String token = jwtUtil.generateToken(userId);
        Boolean isValid = jwtUtil.validateToken(token);
        Assertions.assertTrue(isValid);
    }
}