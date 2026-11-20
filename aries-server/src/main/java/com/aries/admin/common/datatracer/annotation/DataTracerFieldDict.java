package com.aries.admin.common.datatracer.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 字典字段标注：diff 时把字典值翻译为字典标签展示（如 0/1 → 正常/停用）。
 *
 * @author aries
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DataTracerFieldDict {

    /** 字典类型键 */
    String dictType();
}
