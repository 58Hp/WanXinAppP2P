package cn.itcast.wanxinp2p.uaa.domain;


import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.*;

@Data
@NoArgsConstructor
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS, include = JsonTypeInfo.As.PROPERTY, property = "@class")
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY, getterVisibility = JsonAutoDetect.Visibility.NONE, isGetterVisibility = JsonAutoDetect.Visibility.NONE)
public class UnifiedUserDetails implements UserDetails {

    private static final long serialVersionUID = 3957586021470480642L;

    /**
     * 用户的授权集合
     */
    protected List<GrantedAuthority> grantedAuthorities = new ArrayList<>();
    
    private String username;
    
    private String password;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 租户id
     */
    private String tenantId;

    /**
     * 部门id
     */
    private String departmentId;

    /**
     * 用户的角色权限集合，key为角色，value为角色下权限集合
     */
    private Map<String,List<String>> userAuthorities = new HashMap<>();

    /**
     * 用户附加信息,json字符串,统一认证透传
     */
    private Map<String, Object> payload = new HashMap<>();

    public UnifiedUserDetails(String username, String password ) {
        this.username = username;
        this.password = password;
    }
    
    public UnifiedUserDetails(String username, String password , List<GrantedAuthority> authorities) {
    	this.username = username;
    	this.password = password;
        grantedAuthorities.addAll(authorities);
    }

    @Override
    public Collection<GrantedAuthority> getAuthorities() {
        return this.grantedAuthorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    /* 账户是否未过期 */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /*账户是否未锁定 */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /* 密码是否未过期 */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /*账户是否启用,默认true (启用)*/
    @Override
    public boolean isEnabled() {
        return true;
    }

}