package com.aries.admin.common.json;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;

import java.io.IOException;

/**
 * 数据脱敏序列化器：通过 {@link ContextualSerializer} 从字段的 {@link DataMasking} 注解读取脱敏类型，
 * 序列化时按类型脱敏。未标注注解的字段走默认 String 序列化，行为不变。
 */
public class DataMaskingSerializer extends JsonSerializer<String> implements ContextualSerializer {

    private final DataMaskingType maskingType;

    public DataMaskingSerializer() {
        this(DataMaskingType.PHONE);
    }

    public DataMaskingSerializer(DataMaskingType maskingType) {
        this.maskingType = maskingType;
    }

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        gen.writeString(maskingType.mask(value));
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property)
            throws JsonMappingException {
        if (property == null) {
            return prov.findValueSerializer(String.class, null);
        }
        DataMasking annotation = property.getAnnotation(DataMasking.class);
        if (annotation == null) {
            return prov.findValueSerializer(String.class, property);
        }
        return new DataMaskingSerializer(annotation.value());
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof DataMaskingSerializer other && other.maskingType == this.maskingType;
    }

    @Override
    public int hashCode() {
        return maskingType == null ? 0 : maskingType.hashCode();
    }
}
