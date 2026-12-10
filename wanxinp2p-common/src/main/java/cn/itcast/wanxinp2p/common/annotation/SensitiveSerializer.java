package cn.itcast.wanxinp2p.common.annotation;

import cn.itcast.wanxinp2p.common.constant.SensitiveType;
import cn.itcast.wanxinp2p.common.util.DesensitizeUtil;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;

import java.io.IOException;

/**
 * 敏感信息脱敏序列化器。
 * <p>
 * 实现 {@link ContextualSerializer}，从字段上的 {@link Sensitive} 注解读取脱敏类型，
 * 不同字段可以有不同的脱敏规则。
 */
public class SensitiveSerializer extends JsonSerializer<String> implements ContextualSerializer {

    private final SensitiveType type;

    public SensitiveSerializer() {
        this.type = null;
    }

    private SensitiveSerializer(SensitiveType type) {
        this.type = type;
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property)
            throws JsonMappingException {
        if (property != null) {
            Sensitive sensitive = property.getAnnotation(Sensitive.class);
            if (sensitive != null) {
                return new SensitiveSerializer(sensitive.value());
            }
        }
        return this;
    }

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null || type == null) {
            gen.writeNull();
            return;
        }
        switch (type) {
            case ID_CARD:
                gen.writeString(DesensitizeUtil.maskIdCard(value));
                break;
            case MOBILE:
                gen.writeString(DesensitizeUtil.maskMobile(value));
                break;
            case NAME:
                gen.writeString(DesensitizeUtil.maskName(value));
                break;
            default:
                gen.writeString(value);
        }
    }
}
