package com.aries.admin.common.datatracer.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 数据变动字段标注（借鉴 SmartAdmin DataTracerFieldLabel）：只有标注了本注解的字段
 * 才参与字段级 diff 与留痕记录。value 为字段的中文展示名。
 *
 * @author aries
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DataTracerFieldLabel {

    /** 字段中文展示名 */
    String value();
}
