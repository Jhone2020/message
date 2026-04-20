package com.yang.shixione.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    private final com.yang.shixione.websocket.MessageWebSocketHandler messageWebSocketHandler;

    public WebSocketConfig(com.yang.shixione.websocket.MessageWebSocketHandler messageWebSocketHandler) {
        this.messageWebSocketHandler = messageWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 注册 WebSocket 端点，客户端通过 ws://localhost:8080/shixione/ws 连接
        registry.addHandler(messageWebSocketHandler, "/ws")
                .setAllowedOrigins("*");  // 允许跨域
    }
}
