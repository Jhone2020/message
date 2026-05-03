package com.yang.shixione;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class IdempotentTest {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Test
    public void testSetNxSuccess() {
        String msgId = UUID.randomUUID().toString();
        String key = "msg_id:" + msgId;

        // 第一次SETNX应该返回true
        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent(key, "1", 300, TimeUnit.SECONDS);

        assertTrue(success);

        // 清理测试数据
        redisTemplate.delete(key);
    }

    @Test
    public void testSetNxDuplicate() {
        String msgId = UUID.randomUUID().toString();
        String key = "msg_id:" + msgId;

        // 第一次SETNX成功
        redisTemplate.opsForValue().setIfAbsent(key, "1", 300, TimeUnit.SECONDS);

        // 第二次SETNX应该失败
        Boolean second = redisTemplate.opsForValue()
                .setIfAbsent(key, "1", 300, TimeUnit.SECONDS);

        assertFalse(second);

        // 清理测试数据
        redisTemplate.delete(key);
    }
}