package com.aries.admin.config;

import com.aries.admin.common.websocket.NotificationWebSocketHandler;
import com.aries.admin.common.websocket.WebSocketAuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * WebSocket 配置（基础设施，规范 0.5 保留项）
 *
 * <p>端点 {@code /ws/notify}：握手鉴权 + 通知推送（供「系统公告 + 站内通知」Roadmap 复用）。
 * 跨域白名单经环境变量 {@code WS_ALLOWED_ORIGINS} 注入，默认放行（开发期），生产必须收敛。</p>
 *
 * @author aries
 * @version 1.0
 * @since 2026-11-08
 */
@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {

    private final NotificationWebSocketHandler notificationWebSocketHandler;

    private final WebSocketAuthInterceptor webSocketAuthInterceptor;

    @Value("${ws.allowed-origins:*}")
    private String allowedOrigins;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(notificationWebSocketHandler, "/ws/notify")
                .addInterceptors(webSocketAuthInterceptor)
                .setAllowedOrigins(allowedOrigins.split(","));
    }
}
