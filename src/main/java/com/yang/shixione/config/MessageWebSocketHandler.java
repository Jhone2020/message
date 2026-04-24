package com.yang.shixione.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yang.shixione.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MessageWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(MessageWebSocketHandler.class);

    // 存储在线用户：userId -> WebSocketSession
    private static final Map<Long, WebSocketSession> onlineUsers = new ConcurrentHashMap<>();

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 连接建立后，保存用户会话（Token 认证）
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("WebSocket 连接建立，sessionId: {}", session.getId());

        Long userId = null;
        String query = session.getUri().getQuery();

        if (query != null) {
            // 方式1：从 token 参数获取（推荐）
            if (query.contains("token=")) {
                String token = query.split("token=")[1].split("&")[0];
                try {
                    userId = jwtUtil.getUserIdFromToken(token);
                    log.info("用户 {} 通过 Token 认证成功", userId);
                } catch (Exception e) {
                    log.error("Token 无效: {}", e.getMessage());
                    session.close(CloseStatus.POLICY_VIOLATION);
                    return;
                }
            }
            // 方式2：兼容旧的 userId 方式（测试用，可以保留）
            else if (query.contains("userId=")) {
                String userIdStr = query.split("userId=")[1].split("&")[0];
                userId = Long.parseLong(userIdStr);
                log.warn("使用 userId 连接（不安全的测试方式）: {}", userId);
            }
        }

        if (userId == null) {
            log.error("连接失败：未提供有效的 token 或 userId");
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }

        onlineUsers.put(userId, session);
        log.info("用户 {} 上线，当前在线人数: {}", userId, onlineUsers.size());
    }

    /**
     * 处理收到的消息（客户端发来的消息）
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        log.info("收到消息: {}", payload);

        // 心跳检测
        if ("ping".equals(payload)) {
            session.sendMessage(new TextMessage("pong"));
        }
    }

    /**
     * 连接关闭时，移除用户会话
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        log.info("WebSocket 连接关闭，sessionId: {}", session.getId());

        // 移除断开连接的用户
        onlineUsers.entrySet().removeIf(entry -> entry.getValue().equals(session));
        log.info("当前在线人数: {}", onlineUsers.size());
    }

    /**
     * 发送消息给指定用户（供其他 Service 调用）
     */
    public static void sendToUser(Long userId, String message) {
        WebSocketSession session = onlineUsers.get(userId);
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(message));
                log.info("消息已推送给用户 {}", userId);
            } catch (Exception e) {
                log.error("推送消息给用户 {} 失败: {}", userId, e.getMessage());
            }
        } else {
            log.info("用户 {} 不在线，消息暂存", userId);
        }
    }

    /**
     * 获取在线人数
     */
    public static int getOnlineCount() {
        return onlineUsers.size();
    }
}