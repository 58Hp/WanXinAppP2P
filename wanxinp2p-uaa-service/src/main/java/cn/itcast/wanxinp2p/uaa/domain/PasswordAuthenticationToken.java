package cn.itcast.wanxinp2p.uaa.domain;

import lombok.Getter;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationGrantAuthenticationToken;

import java.util.Map;
import java.util.Set;

/**
 * 密码模式扩展授权（grant_type=password）认证令牌，仅供管理端（B 端）临时使用
 */
@Getter
public class PasswordAuthenticationToken extends OAuth2AuthorizationGrantAuthenticationToken {

    /**
     * 密码模式授权类型
     */
    public static final AuthorizationGrantType PASSWORD_GRANT_TYPE =
            new AuthorizationGrantType("password");

    private final String username;
    private final String password;
    private final String domain;
    private final Set<String> scopes;

    public PasswordAuthenticationToken(String username,
                                       String password,
                                       String domain,
                                       Authentication clientPrincipal,
                                       Set<String> scopes,
                                       Map<String, Object> additionalParameters) {
        super(PASSWORD_GRANT_TYPE, clientPrincipal, additionalParameters);
        this.username = username;
        this.password = password;
        this.domain = domain;
        this.scopes = scopes;
    }

}
