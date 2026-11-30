package cn.itcast.wanxinp2p.uaa.agent;

import cn.itcast.wanxinp2p.api.consumer.model.ConsumerRegisterDTO;
import cn.itcast.wanxinp2p.common.domain.RestResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(value = "consumer-service", path = "/consumer")
public interface ConsumerApiAgent {

    /**
     * 用户注册
     * @param consumerRegisterDTO
     * @return
     */
    @PostMapping(value = "/consumers")
    RestResponse register(ConsumerRegisterDTO consumerRegisterDTO);
}
