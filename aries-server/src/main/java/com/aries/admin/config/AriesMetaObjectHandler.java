package com.aries.admin.config;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 审计字段自动填充（规范 5.2：MetaObjectHandler 统一写 createTime/updateTime）
 *
 * <p>等价替代原 Flex EntityChangeListener：insert 填 createTime/updateTime/createBy/updateBy，
 * update 填 updateTime/updateBy；操作人取当前登录态（异步/系统线程无登录态时留空，不阻断业务）。</p>
 *
 * @author aries
 * @version 1.0
 * @since 2026-11-08
 */
@Slf4j
@Component
public class AriesMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        fillIfNull(metaObject, "createTime", now);
        fillIfNull(metaObject, "updateTime", now);
        fillIfNull(metaObject, "createBy", currentUserId());
        fillIfNull(metaObject, "updateBy", currentUserId());
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        fillIfNull(metaObject, "updateTime", LocalDateTime.now());
        fillIfNull(metaObject, "updateBy", currentUserId());
    }

    /**
     * 字段存在且未赋值时才填充（不覆盖业务显式赋值）
     */
    private void fillIfNull(MetaObject metaObject, String field, Object value) {
        if (metaObject.hasSetter(field) && metaObject.getValue(field) == null) {
            metaObject.setValue(field, value);
        }
    }

    /**
     * 当前登录用户 ID；无登录态（异步任务/系统调用）返回 null
     */
    private Long currentUserId() {
        try {
            Object loginId = StpUtil.getLoginIdDefaultNull();
            return loginId == null ? null : Long.valueOf(loginId.toString());
        } catch (Exception e) {
            // 无登录态上下文（定时任务/异步线程）静默跳过
            return null;
        }
    }
}
