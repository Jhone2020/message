# 消息推送系统

一个基于 Spring Boot + WebSocket + RocketMQ 的实时消息推送系统，支持点对点消息发送、未读计数、实时推送等功能。

## ✨ 功能列表

- ✅ 用户登录（JWT 认证）
- ✅ 用户注册
- ✅ 发送/接收消息
- ✅ 未读消息计数（Redis 缓存）
- ✅ 消息列表查询（分页）
- ✅ WebSocket 实时消息推送
- ✅ 在线用户管理
- ✅ 消息异步处理（RocketMQ）
- ✅ 消息已读/未读状态
- ✅ 幂等性设计（防止重复消费）

## 🛠 技术栈

| 技术 | 用途 |
|------|------|
| Spring Boot 3.3.8 | 后端框架 |
| MyBatis-Plus 3.5.7 | ORM 框架 |
| MySQL | 消息持久化存储 |
| Redis | 未读计数缓存、幂等性去重 |
| RocketMQ | 消息异步处理，削峰填谷 |
| WebSocket | 实时消息推送 |
| JWT | 无状态用户认证 |
| Lombok | 简化代码 |

## 🚀 快速启动

### 环境要求
- JDK 17+
- MySQL 5.7+
- Redis
- RocketMQ

### 配置步骤

1. **创建数据库**
```sql
CREATE DATABASE shixione;
修改配置文件 application.yml

yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/shixione
    username: root
    password: 你的密码
  data:
    redis:
      host: localhost
      port: 6379
      password: 你的redis密码

rocketmq:
  name-server: localhost:9876
启动依赖服务

bash
# 启动 Redis
redis-server

# 启动 RocketMQ
start mqnamesrv.cmd
start mqbroker.cmd -n localhost:9876
运行项目

bash
mvn spring-boot:run
📡 接口文档
接口	方法	说明	需要Token
/user/register	POST	用户注册	❌
/user/login	POST	用户登录，返回JWT Token	❌
/msg/send	POST	发送消息	✅
/msg/list	GET	获取消息列表（分页）	✅
/msg/unread	GET	获取未读消息数	✅
/msg/read/{msgId}	PUT	标记消息为已读	✅
/ws/online-count	GET	获取当前在线人数	❌
🔌 WebSocket 使用
连接地址
text
ws://localhost:8080/shixione/ws?userId={用户ID}
测试页面
启动项目后访问：http://localhost:8080/shixione/ws-test.html

消息推送格式
json
{
    "type": "new_msg",
    "senderId": 1001,
    "title": "消息标题",
    "content": "消息内容",
    "timestamp": 1700000000000
}
📁 项目结构
text
src/main/java/com/yang/shixione/
├── Controller/         # 接口层
│   ├── LoginController    # 登录/注册
│   ├── MsgController      # 消息相关接口
│   └── WebSocketController # WebSocket 辅助接口
├── Service/            # 业务逻辑层
├── mapper/             # 数据访问层（MyBatis-Plus）
├── entity/             # 数据库实体类
├── DTO/                # 数据传输对象
├── config/             # 配置类
│   ├── JwtInterceptor     # JWT 拦截器
│   ├── WebSocketConfig    # WebSocket 配置
│   └── RedisConfig        # Redis 配置
├── websocket/          # WebSocket 处理器
│   └── MessageWebSocketHandler  # 实时消息推送
├── mq/                 # 消息队列
│   ├── producer/          # 消息生产者
│   └── consumer/          # 消息消费者
├── common/             # 公共组件
│   ├── Result/            # 统一返回结果
│   └── exception/         # 全局异常处理
└── util/               # 工具类
    ├── JwtUtil            # JWT 工具
    └── Md5Util            # MD5 加密
🔥 核心亮点
1. 实时消息推送
使用 WebSocket 实现消息实时推送

在线用户动态管理（ConcurrentHashMap）

用户离线时不影响消息存储，上线后可通过 HTTP 拉取

2. 异步消息处理
RocketMQ 削峰填谷，提高系统吞吐量

生产者-消费者模式，业务解耦

消息入库成功后触发 WebSocket 推送

3. 幂等性设计
Redis 唯一键防止消息重复消费

5分钟自动过期，避免内存堆积

4. 未读计数优化
Redis 缓存未读计数，减少数据库查询

读写分离设计，提升并发能力

📝 待办事项
消息撤回功能（延迟消息实现）

群聊支持

消息已读回执

图片/文件消息支持

📄 许可证
MIT License

🔗 项目地址
https://gitee.com/the-sad-odyssey/message.git