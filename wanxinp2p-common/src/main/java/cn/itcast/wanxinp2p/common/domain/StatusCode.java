package cn.itcast.wanxinp2p.common.domain;

import lombok.Getter;

@Getter
public enum StatusCode {

    /**
     * 处理中
     */
    STATUS_WORKING(3, "处理中/已同步"),
    /**
     * 发/同布失败
     */
    STATUS_FAIL(2, "发/同布失败"),
    /**
     * 已发/同布
     */
    STATUS_IN(1, "已发/同布"),
    /**
     * 未发/同布
     */
    STATUS_OUT(0,"未发/同布");

    private Integer code;
    private String desc;

    StatusCode(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
