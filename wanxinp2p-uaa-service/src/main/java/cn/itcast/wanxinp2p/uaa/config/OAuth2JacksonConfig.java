package cn.itcast.wanxinp2p.uaa.config;

import cn.itcast.wanxinp2p.uaa.domain.UnifiedUserDetails;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 让自定义的 {@link UnifiedUserDetails} 能被 Spring Security 的 Jackson 反序列化（加入 allowlist）。
 * <p>
 * 刷新 token 时，JdbcOAuth2AuthorizationService 需要把存进 oauth2_authorization 表的 principal 反序列化回来，
 * 默认 allowlist 只认 Spring Security 内置类型，自定义类型必须通过 Mixin 显式放行。
 */
@Configuration
public class OAuth2JacksonConfig {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer authorizationServerJacksonCustomizer() {
        return builder -> builder.mixIn(UnifiedUserDetails.class, UnifiedUserDetailsMixin.class);
    }

    @JsonTypeInfo(use = JsonTypeInfo.Id.CLASS, include = JsonTypeInfo.As.PROPERTY, property = "@class")
    private abstract static class UnifiedUserDetailsMixin {
    }

}
