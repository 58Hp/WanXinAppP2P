package cn.itcast.wanxinp2p.repayment.msg;

import cn.itcast.wanxinp2p.api.repayment.model.ProjectWithTendersDTO;
import cn.itcast.wanxinp2p.repayment.service.RepaymentService;
import com.alibaba.fastjson2.JSONObject;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RocketMQMessageListener(topic = "TP_START_REPAYMENT", consumerGroup = "CID_START_REPAYMENT")
public class StartRepaymentMessageConsumer  implements RocketMQListener<String> {
    @Autowired
    private RepaymentService repaymentService;

    @Override
    public void onMessage(String projectStr) {
        System.out.println("消费消息：" + projectStr);
        //1.解析消息
        ProjectWithTendersDTO projectWithTendersDTO = JSONObject.parseObject(projectStr, ProjectWithTendersDTO.class);
        //2.调用业务层，执行本地事务
        repaymentService.startRepayment(projectWithTendersDTO);
    }
}
