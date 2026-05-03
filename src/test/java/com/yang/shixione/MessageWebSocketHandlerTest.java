package com.yang.shixione.config;

import com.yang.shixione.util.JwtUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;

import java.lang.reflect.Field;
import java.net.URI;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageWebSocketHandlerTest {

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private MessageWebSocketHandler handler;

    private Map<Long, WebSocketSession> onlineUsers;

    @BeforeEach
    void setUp() throws Exception {
        Field field = MessageWebSocketHandler.class.getDeclaredField("onlineUsers");
        field.setAccessible(true);
        onlineUsers = (Map<Long, WebSocketSession>) field.get(null);
        onlineUsers.clear();
    }

    @AfterEach
    void tearDown() {
        if (onlineUsers != null) {
            onlineUsers.clear();
        }
    }

    @Test
    void testAddOnlineUser() throws Exception {
        WebSocketSession mockSession = mock(WebSocketSession.class);
        URI mockUri = URI.create("ws://localhost:8080/ws?token=validToken");
        when(mockSession.getUri()).thenReturn(mockUri);
        when(mockSession.getId()).thenReturn("session123");
        when(jwtUtil.getUserIdFromToken("validToken")).thenReturn(1001L);

        handler.afterConnectionEstablished(mockSession);

        assertEquals(1, onlineUsers.size());
        assertTrue(onlineUsers.containsKey(1001L));
    }

    @Test
    void testRemoveOnlineUser() throws Exception {
        WebSocketSession mockSession = mock(WebSocketSession.class);

        // 手动添加到Map（绕过JWT认证）
        onlineUsers.put(1001L, mockSession);

        // 只mock断开连接时需要的方法
        when(mockSession.getId()).thenReturn("session123");

        handler.afterConnectionClosed(mockSession, CloseStatus.NORMAL);

        assertEquals(0, onlineUsers.size());
    }

    @Test
    void testGetOnlineCount() throws Exception {
        WebSocketSession session1 = mock(WebSocketSession.class);
        WebSocketSession session2 = mock(WebSocketSession.class);
        onlineUsers.put(1001L, session1);
        onlineUsers.put(1002L, session2);

        int count = MessageWebSocketHandler.getOnlineCount();
        assertEquals(2, count);
    }
}