package com.aries.admin.common.repeatsubmit;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 防重复提交注解：标注在 Controller 方法上，指定时间窗内同一用户相同参数的请求只放行一次。
 * 借鉴 SmartAdmin 同名设计。
 *
 * @author aries
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RepeatSubmit {

    /**
     * 防重间隔（毫秒）：>0 表示时间窗内只允许一次提交；=0 表示上一次请求执行完成前不允许再次提交
     */
    long interval() default 2000;

    /**
     * 重复提交时的提示文案
     */
    String message() default "操作过于频繁，请稍后再试";
}
