package com.aries.admin.common.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

/**
 * traceId 过滤器（规范 10.6：MDC 全链路追踪）
 *
 * <p>优先复用请求头 {@code X-Trace-Id}（网关/上游透传），否则生成 UUID；
 * 写入 MDC 供日志模板 {@code %X{traceId}} 使用，并回写响应头；请求结束清理防泄漏。</p>
 *
 * @author aries
 * @version 1.0
 * @since 2026-11-08
 */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@Component
public class TraceIdFilter implements Filter {

    /** MDC key（与 logging.pattern 的 %X{traceId} 对应） */
    public static final String TRACE_ID_KEY = "traceId";

    /** 请求/响应透传头 */
    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            String traceId = MDC.get(TRACE_ID_KEY);
            if (traceId == null || traceId.isBlank()) {
                traceId = UUID.randomUUID().toString().replace("-", "");
            }
            MDC.put(TRACE_ID_KEY, traceId);
            jakarta.servlet.http.HttpServletResponse resp = (jakarta.servlet.http.HttpServletResponse) response;
            resp.setHeader(TRACE_ID_HEADER, traceId);
            chain.doFilter(request, response);
        } finally {
            // 【强制】 ThreadLocal/MDC 必须清理（规范 6.2）
            MDC.remove(TRACE_ID_KEY);
        }
    }
}
