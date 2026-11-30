package cn.itcast.wanxinp2p.api.depository.model;

import lombok.Data;

/**
 * 存管系统网关请求数据
 */
@Data
public class GatewayRequest {

    /**
     * 请求的存管接口名
     */
    private String serviceName;

    /**
     * 平台编号
     */
    private String platformNo;

    /**
     * 业务数据报文（base64）
     */
    private String reqData;

    /**
     * 签名
     */
    private String signature;

    /**
     * 存管系统服务地址
     */
    private String depositoryUrl;
}
