package com.aries.admin.common.websocket;

import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * WebSocket 握手鉴权拦截器（基础设施）
 *
 * <p>从 Authorization 头或 query 参数取 Sa-Token 并校验登录态，登录 ID 写入 session attribute；
 * 【强制】 未登录握手直接拒绝。token 走 query 仅作兜底（会被访问日志记录，优先用 header）。</p>
 *
 * @author aries
 * @version 1.0
 * @since 2026-11-08
 */
@Slf4j
@Component
public class WebSocketAuthInterceptor implements HandshakeInterceptor {

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        try {
            String token = request.getHeaders().getFirst("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            if (token == null && request instanceof ServletServerHttpRequest servletRequest) {
                token = servletRequest.getServletRequest().getParameter("token");
            }
            if (token == null || token.isBlank()) {
                log.warn("WebSocket 握手拒绝：缺少 token");
                return false;
            }
            Object loginId = StpUtil.getLoginIdByToken(token);
            if (loginId == null) {
                log.warn("WebSocket 握手拒绝：token 无效");
                return false;
            }
            attributes.put(NotificationWebSocketHandler.ATTR_LOGIN_ID, loginId);
            return true;
        } catch (Exception e) {
            log.warn("WebSocket 握手异常: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        // 无需处理
    }
}
