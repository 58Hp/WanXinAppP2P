package cn.itcast.wanxinp2p.common.util;

/**
 * 敏感信息脱敏工具类
 */
public class DesensitizeUtil {

    /**
     * 身份证号脱敏：保留前 6 位、后 4 位，中间打码。
     * 例：110101199001011234 -> 110101********1234
     */
    public static String maskIdCard(String idCard) {
        if (idCard == null || idCard.length() < 8) {
            return idCard;
        }
        return idCard.replaceAll("(\\d{6})\\d+(\\d{4})", "$1********$2");
    }

    /**
     * 手机号脱敏：保留前 3 位、后 4 位，中间打码。
     * 例：13812345678 -> 138****5678
     */
    public static String maskMobile(String mobile) {
        if (mobile == null || mobile.length() < 7) {
            return mobile;
        }
        return mobile.replaceAll("(\\d{3})\\d+(\\d{4})", "$1****$2");
    }

    /**
     * 姓名脱敏：保留姓，其余打码。
     * 例：张三 -> 张**
     */
    public static String maskName(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        return name.charAt(0) + "**";
    }
}
