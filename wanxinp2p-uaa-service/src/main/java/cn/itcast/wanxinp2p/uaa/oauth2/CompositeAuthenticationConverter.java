package cn.itcast.wanxinp2p.uaa.oauth2;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationConverter;

import java.util.List;

/**
 * 组合认证转换器：依次尝试多个转换器，返回第一个非空结果。
 * <p>
 * 用于 token 端点同时支持 refresh_token、短信验证码、密码等多种 grant_type。
 */
public class CompositeAuthenticationConverter implements AuthenticationConverter {

    private final List<AuthenticationConverter> converters;

    public CompositeAuthenticationConverter(List<AuthenticationConverter> converters) {
        this.converters = converters;
    }

    @Override
    public Authentication convert(HttpServletRequest request) {
        for (AuthenticationConverter converter : converters) {
            Authentication authentication = converter.convert(request);
            if (authentication != null) {
                return authentication;
            }
        }
        return null;
    }
}
