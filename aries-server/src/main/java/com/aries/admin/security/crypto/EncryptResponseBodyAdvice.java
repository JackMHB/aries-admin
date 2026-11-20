package com.aries.admin.security.crypto;

import com.aries.admin.common.result.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.util.Arrays;
import java.util.List;

/**
 * 响应体加密处理器（AES-GCM，规范 10.4.2）
 *
 * <p>两模式：全局加密（configProvider.isGlobalEncrypt()）与注解模式（{@link EncryptResponse}）。
 * 加密范围：仅 Result.data；acked 通过 Result.encrypted=true 与响应头 X-Encrypted 标记。
 * 白名单（登录前/协商端点/文件流）不加密。</p>
 *
 * @author aries
 * @version 1.0
 * @since 2026-11-08
 */
@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class EncryptResponseBodyAdvice implements ResponseBodyAdvice<Object> {

    private final CryptoService cryptoService;
    private final ObjectMapper objectMapper;
    private final CryptoConfigProvider configProvider;

    /**
     * 不加密的公开/协商/流式路径（白名单显式列举，规范 10.4.1）
     */
    private static final List<String> EXCLUDE_PATHS = Arrays.asList(
            "/api/v1/auth/login",
            "/api/v1/auth/register",
            "/api/v1/auth/captcha",
            "/api/v1/auth/crypto-key",
            "/api/v1/system/settings/public",
            "/api/v1/files/",
            "/api/v1/routes",
            "/actuator",
            "/druid",
            "/sql-log",
            "/sqlLog"
    );

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        if (!cryptoService.isEnabled()) {
            return false;
        }
        return configProvider.isGlobalEncrypt() || returnType.hasMethodAnnotation(EncryptResponse.class);
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        try {
            if (body == null || body instanceof byte[]) {
                return body;
            }

            // 【强制】 白名单优先于任何加密模式（注解模式同样尊重 exclude）
            String path = request.getURI().getPath();
            for (String excludePath : EXCLUDE_PATHS) {
                if (path.contains(excludePath)) {
                    return body;
                }
            }

            String jsonData;
            if (body instanceof Result<?> result) {
                Object data = result.getData();
                if (data == null) {
                    return body;
                }
                jsonData = objectMapper.writeValueAsString(data);
            } else if (body instanceof String) {
                jsonData = (String) body;
            } else {
                jsonData = objectMapper.writeValueAsString(body);
            }

            String encryptedData = cryptoService.encryptResponse(jsonData);
            String header = "sm4".equalsIgnoreCase(cryptoService.getAlgorithm()) ? "SM4-ECB" : "AES-GCM";

            if (body instanceof Result<?> result) {
                Result<Object> encrypted = Result.success(result.getMsg(), encryptedData);
                encrypted.setEncrypted(true);
                response.getHeaders().add("X-Encrypted", header);
                return encrypted;
            }

            response.getHeaders().add("X-Encrypted", header);
            return Result.success(encryptedData);

        } catch (Exception e) {
            log.error("响应加密失败", e);
            return body;
        }
    }
}
