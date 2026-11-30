package cn.itcast.wanxinp2p.api.depository.model;

import lombok.Data;

/**
 * 存管系统开户回调结果
 */
@Data
public class DepositoryConsumerResponse {

    /**
     * 请求流水号
     */
    private String requestNo;

    /**
     * 状态
     */
    private Integer status;
}
