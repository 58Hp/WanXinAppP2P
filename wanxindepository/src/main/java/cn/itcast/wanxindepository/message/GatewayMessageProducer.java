package cn.itcast.wanxindepository.message;

import cn.itcast.wanxindepository.model.PersonalRegisterResponse;
import cn.itcast.wanxindepository.model.RechargeResponse;
import cn.itcast.wanxindepository.model.WithdrawResponse;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.message.MessageConst;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * <P>
 * 网关接口请求回调通知消息生产者
 * </p>
 *
 * @author zhupeiyuan@itcast.cn
 * @since 2019-05-29
 */
@Slf4j
@Component
public class GatewayMessageProducer {

	@Resource
	private RocketMQTemplate rocketMQTemplate;

	public void personalRegister(String appCode, PersonalRegisterResponse response) {
		rocketMQTemplate.convertAndSend("TP_GATEWAY_NOTIFY:PERSONAL_REGISTER", response, Map.of(MessageConst.PROPERTY_KEYS, appCode));
	}

	public void recharge(String appCode, RechargeResponse response) {
        rocketMQTemplate.convertAndSend("TP_GATEWAY_NOTIFY:PERSONAL_REGISTER", response, Map.of(MessageConst.PROPERTY_KEYS, appCode));
	}

	public void withdraw(String appCode, WithdrawResponse response) {
        rocketMQTemplate.convertAndSend("TP_GATEWAY_NOTIFY:PERSONAL_REGISTER", response, Map.of(MessageConst.PROPERTY_KEYS, appCode));
	}

}
