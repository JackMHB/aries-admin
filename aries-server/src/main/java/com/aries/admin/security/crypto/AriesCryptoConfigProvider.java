package com.aries.admin.security.crypto;

import org.springframework.stereotype.Component;

/**
 * 加密配置提供者（规范 10.4.2）
 *
 * <p>当前采用<b>注解模式</b>（仅 {@link EncryptResponse} 标注方法加密响应）；
 * 如需全局加密，将此实现改为读取 sys_config 开关并返回 true——
 * 全局模式下 EXCLUDE_PATHS 白名单生效。</p>
 *
 * @author aries
 * @version 1.0
 * @since 2026-11-08
 */
@Component
public class AriesCryptoConfigProvider implements CryptoConfigProvider {

    @Override
    public boolean isGlobalEncrypt() {
        // 默认注解模式；全局加密为可选增强（配合 sys_config 开关启用）
        return false;
    }
}
