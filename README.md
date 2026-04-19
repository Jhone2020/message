# 消息推送系统

一个简单的消息推送后端服务，基于 Spring Boot 实现。

## 功能

- 用户登录（JWT 认证）
- 发送/接收消息
- 未读消息计数
- 删除消息
- 将消息标为已读

## 技术栈

- Spring Boot
- MyBatis-Plus
- MySQL
- Redis（存未读计数）
- RocketMQ（异步处理消息）

## 快速启动

1. 修改 `application.yml` 中的数据库和 Redis 配置
2. 启动 RocketMQ（NameServer + Broker）
3. 启动 Redis
4. 运行 `ShixioneApplication.java`

## 接口示例

| 接口 | 说明 |
|------|------|
| POST /login | 登录，返回 token |
| POST /msg/send | 发送消息 |
| GET  /msg/unread|获取未读消息数|
| GET  /msg/list | 获取消息列表 |

## 项目结构

```
src/main/java/com/yang/shixione/
├── Controller/     # 接口层，处理HTTP请求
├── Service/        # 业务逻辑层
├── mapper/         # 数据访问层（MyBatis）
├── entity/         # 数据库实体类
├── DTO/            # 数据传输对象
├── config/         # 配置类（JWT、Redis、RocketMQ）
├── common/         # 公共组件（结果返回、异常处理）
└── mq/             # 消息队列（生产者、消费者）
```




