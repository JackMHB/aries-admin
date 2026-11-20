package com.aries.admin.common.json;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 数据脱敏注解（规范 10.2）：标注在实体 String 字段上即可——
 * <ul>
 *   <li>响应侧：API 输出 JSON 时按 {@link #value()} 类型脱敏（{@link DataMaskingSerializer}）</li>
 *   <li>写入侧：前端回传的已脱敏值（含连续星号）自动转 null（{@link MaskedValueDeserializer}），
 *       MyBatis-Plus updateById 忽略 null 字段，确保库中真实值不被脱敏值覆盖</li>
 * </ul>
 * 用法：{@code @DataMasking(DataMaskingType.PHONE)}
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@JacksonAnnotationsInside
@JsonSerialize(using = DataMaskingSerializer.class)
@JsonDeserialize(using = MaskedValueDeserializer.class)
public @interface DataMasking {

    /** 脱敏类型 */
    DataMaskingType value();
}
