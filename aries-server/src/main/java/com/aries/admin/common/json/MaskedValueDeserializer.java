package com.aries.admin.common.json;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

/**
 * 已脱敏值反序列化保护：前端回传的脱敏值（含连续 2 个及以上星号，如 138****5678、张**、a***@qq.com）
 * 一律转为 null，MyBatis-Plus updateById 自动忽略 null 字段，确保库中真实值不被脱敏值覆盖。
 * 用户手输的真实值不含星号，正常反序列化入库。
 */
public class MaskedValueDeserializer extends JsonDeserializer<String> {

    @Override
    public String deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String value = p.getValueAsString();
        if (DataMaskingType.isMasked(value)) {
            return null;
        }
        return value;
    }
}
