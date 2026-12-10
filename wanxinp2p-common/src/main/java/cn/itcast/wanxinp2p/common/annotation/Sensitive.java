package cn.itcast.wanxinp2p.common.annotation;

import cn.itcast.wanxinp2p.common.constant.SensitiveType;
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 敏感信息脱敏注解。
 * <p>
 * 标注在字段上，序列化为 JSON 时自动脱敏（走 {@link SensitiveSerializer}）。
 * 例如：{@code @Sensitive(SensitiveType.ID_CARD)}。
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotationsInside
@JsonSerialize(using = SensitiveSerializer.class)
public @interface Sensitive {

    /**
     * 脱敏类型
     */
    SensitiveType value();
}
