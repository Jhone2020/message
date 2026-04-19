package com.yang.shixione.Service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yang.shixione.mapper.MsgUnreadCountMapper;
import com.yang.shixione.Service.MsgUnreadCountService;
import com.yang.shixione.common.exception.MsgBusinessException;
import com.yang.shixione.entity.MsgUnreadCount;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class MsgUnreadCountServiceImpl extends ServiceImpl<MsgUnreadCountMapper,MsgUnreadCount> implements MsgUnreadCountService {

    private static final String REDIS_UNREAD_KEY = "msg:unread:";
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private MsgUnreadCountMapper unreadCountMapper;

    //查询用户未读消息
    @Override
    public Integer getUnread(Long userId) {
        if(userId==null) {
            throw new MsgBusinessException(400, "用户id不能为空");
        }
            String redisKey=REDIS_UNREAD_KEY+userId;
            //步骤1查redis(性能高)
            String redisCountStr=stringRedisTemplate.opsForValue().get(redisKey);
            if(redisCountStr!=null){
                return Integer.parseInt(redisCountStr);
            }

            //步骤2：redis没有就查数据库，同步到redis
            MsgUnreadCount countEntity=this.getById(userId);
            Integer dbCount=countEntity==null? 0:countEntity.getUnreadNum();
            stringRedisTemplate.opsForValue().set(redisKey,dbCount.toString(),24,TimeUnit.HOURS);
            log.info("用户{}未读数（从数据库同步到redis）",userId,dbCount);
            return dbCount;
    }

    //用户未读消息数减一
    @Override
    public void decrUnread(Long userId) {
        if (userId == null) {
            throw new MsgBusinessException(400, "用户ID不能为空");
        }
        String redisKey = REDIS_UNREAD_KEY + userId;

        // 步骤1：Redis计数-1（先查当前值，防止负数）
        String currentCountStr = stringRedisTemplate.opsForValue().get(redisKey);
        if (currentCountStr == null || Integer.parseInt(currentCountStr) <= 0) {
            stringRedisTemplate.opsForValue().set(redisKey, "0");
            log.info("用户{}未读数已为0，无需减1", userId);
            return;
        }
        Long redisCount = stringRedisTemplate.opsForValue().decrement(redisKey);
        log.info("用户{}未读数-1，Redis当前计数：{}", userId, redisCount);

        // 步骤2：数据库兜底更新
        MsgUnreadCount countEntity = this.getById(userId);
        if (countEntity != null && countEntity.getUnreadNum() > 0) {
            countEntity.setUnreadNum(countEntity.getUnreadNum() - 1);
            unreadCountMapper.updateById(countEntity);
        }

    }

    // 4. 清空未读数（全部标为已读时调用）
    @Override
    public void clearUnread(Long userId) {
        if(userId==null) {
            throw new MsgBusinessException(400,"用户id不能为空");
        }
        String redisKey = REDIS_UNREAD_KEY + userId;
        // 步骤1：Redis置0
        stringRedisTemplate.opsForValue().set(redisKey,"0");
        log.info("用户{}未读数已清空（Redis置0）", userId);
        // 步骤2：数据库置0
        MsgUnreadCount countEntity=this.getById(userId);
        if(countEntity!=null) {
            countEntity.setUnreadNum(0);
            unreadCountMapper.updateById(countEntity);
        }

    }
    //未读消息+1，优先redis，数据库兜底
    @Override
    public void incrUnread(Long userId) {
        if(userId==null) {
            throw new MsgBusinessException(400,"用户id不能为空");
        }
        String RedisKey=REDIS_UNREAD_KEY+userId;

        //1.redis计数+1，原子操作避免发生问题
        Long redisCount=stringRedisTemplate.opsForValue().increment(RedisKey,1);
        //第一次计数时，设置过期时间（24小时，防止redis冗余数据）
        if(redisCount!=null && redisCount==1){
            stringRedisTemplate.expire(RedisKey,24,TimeUnit.HOURS);

        }
        log.info("用户{}未读消息数+1,Redis当前计数：{}",userId,redisCount);

        //2.数据库兜底更新,保证redis宕机时数据不丢失
        MsgUnreadCount countEntity=this.getById(userId);
        if(countEntity==null) {
            //无记录则新增
            countEntity = new MsgUnreadCount();
            countEntity.setUserId(userId);
            countEntity.setUnreadNum(1);
            unreadCountMapper.insert(countEntity);
        }else{
            //有记录则更新
            countEntity.setUnreadNum(countEntity.getUnreadNum()+1);
            unreadCountMapper.updateById(countEntity);
        }

    }
}
