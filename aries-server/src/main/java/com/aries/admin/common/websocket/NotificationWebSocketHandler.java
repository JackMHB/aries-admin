package com.aries.admin.common.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 通用 WebSocket 通知处理器（基础设施保留，规范 0.5）
 *
 * <p>原 chat 业务耦合已裁剪：本处理器只做<b>连接管理 + 消息下发</b>，
 * 供「系统公告 + 站内通知」（Roadmap）与运维推送复用；业务语义由消息体 JSON 携带。</p>
 *
 * <p>握手时由 {@link WebSocketAuthInterceptor} 解析登录态并以
 * attribute key {@code loginId} 写入 session。</p>
 *
 * @author aries
 * @version 1.0
 * @since 2026-11-08
 */
@Slf4j
@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    /** 登录态 Attribute Key */
    public static final String ATTR_LOGIN_ID = "loginId";

    /** 在线会话表：loginId → 会话集合（同账号多端） */
    private static final Map<Object, Set<WebSocketSession>> USER_SESSIONS = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Object loginId = session.getAttributes().get(ATTR_LOGIN_ID);
        if (loginId != null) {
            USER_SESSIONS.computeIfAbsent(loginId, k -> ConcurrentHashMap.newKeySet()).add(session);
            log.info("WebSocket 连接建立: loginId={}, 在线用户数={}", loginId, USER_SESSIONS.size());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Object loginId = session.getAttributes().get(ATTR_LOGIN_ID);
        if (loginId != null) {
            Set<WebSocketSession> sessions = USER_SESSIONS.get(loginId);
            if (sessions != null) {
                sessions.remove(session);
                if (sessions.isEmpty()) {
                    USER_SESSIONS.remove(loginId);
                }
            }
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        // 心跳：客户端发 ping，回 pong
        if ("ping".equals(message.getPayload())) {
            try {
                session.sendMessage(new TextMessage("pong"));
            } catch (IOException e) {
                log.debug("心跳回写失败: {}", e.getMessage());
            }
        }
    }

    /**
     * 向指定用户的所有在线端推送消息（JSON 字符串）
     *
     * @param loginId 登录用户 ID
     * @param message JSON 消息体
     * @return 是否至少推送到一个端
     */
    public boolean sendToUser(Object loginId, String message) {
        Set<WebSocketSession> sessions = USER_SESSIONS.get(loginId);
        if (sessions == null || sessions.isEmpty()) {
            return false;
        }
        boolean sent = false;
        for (WebSocketSession session : sessions) {
            try {
                if (session.isOpen()) {
                    synchronized (session) {
                        session.sendMessage(new TextMessage(message));
                    }
                    sent = true;
                }
            } catch (IOException e) {
                log.warn("WebSocket 推送失败: loginId={}, 原因={}", loginId, e.getMessage());
            }
        }
        return sent;
    }

    /**
     * 广播给全部在线用户
     *
     * @param message JSON 消息体
     */
    public void broadcast(String message) {
        USER_SESSIONS.keySet().forEach(loginId -> sendToUser(loginId, message));
    }

    /**
     * 在线用户数
     *
     * @return 数量
     */
    public int getOnlineUserCount() {
        return USER_SESSIONS.size();
    }

    /**
     * 用户是否在线
     *
     * @param loginId 登录用户 ID
     * @return 是否在线
     */
    public boolean isUserOnline(Object loginId) {
        Set<WebSocketSession> sessions = USER_SESSIONS.get(loginId);
        return sessions != null && !sessions.isEmpty();
    }
}
