package cn.itcast.wanxinp2p.common.util;

import com.alibaba.fastjson.JSON;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class SecurityUtil {

	/**
	 * 获取当前登录用户
	 */
    public static String getCurrentMobile() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) return null;
        String auth = attrs.getRequest().getHeader("Authorization");  // "Bearer xxx"
        if (auth != null && auth.startsWith("Bearer ")) {
            String payload = auth.substring(7).split("\\.")[1];       // JWT 中间那段是 payload
            String json = new String(Base64.getUrlDecoder().decode(payload), StandardCharsets.UTF_8);
            return JSON.parseObject(json).getString("mobile");        // 取 mobile claim
        }
        return null;
    }

}
