package cn.itcast.wanxinp2p.transaction.mq;

import cn.itcast.wanxinp2p.api.repayment.model.ProjectWithTendersDTO;
import cn.itcast.wanxinp2p.common.topic.MqTopic;
import cn.itcast.wanxinp2p.transaction.entity.Project;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class P2pTransactionProducer {

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    public void updateProjectStatusAndStartRepayment(Project project, ProjectWithTendersDTO projectWithTendersDTO) {
        // 1.构造消息
        Message<String> msg =  MessageBuilder.withPayload(JSON.toJSONString(projectWithTendersDTO))
                .setHeader("projectId", project.getId()).build();

        // 2.发送消息
        rocketMQTemplate.sendMessageInTransaction(MqTopic.TP_START_REPAYMENT.toString(), msg, project);
    }
}
