package com.aries.admin.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 显式声明接口权限码（方法级）
 *
 * <p>优先于权限切面的方法名推导：
 * 方法标注本注解时，切面直接校验 {@code module:value} 权限，跳过方法名映射；
 * 未标注时沿用既有方法名 → 权限后缀推导（兜底，默认拒绝）。</p>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPermission {

    /**
     * 权限后缀（相对 @PermissionModule 前缀），如 "list"、"add"、"export"
     */
    String value();
}
