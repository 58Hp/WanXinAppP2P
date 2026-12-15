package cn.itcast.wanxinp2p.transaction.mq;

import cn.itcast.wanxinp2p.common.domain.ProjectCode;
import cn.itcast.wanxinp2p.transaction.entity.Project;
import cn.itcast.wanxinp2p.transaction.mapper.ProjectMapper;
import cn.itcast.wanxinp2p.transaction.service.ProjectService;
import org.apache.rocketmq.spring.annotation.RocketMQTransactionListener;
import org.apache.rocketmq.spring.core.RocketMQLocalTransactionListener;
import org.apache.rocketmq.spring.core.RocketMQLocalTransactionState;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

@Component
@RocketMQTransactionListener
public class P2pTransactionListener implements RocketMQLocalTransactionListener {

    @Autowired
    private ProjectService projectService;
    
    @Autowired
    private ProjectMapper projectMapper;

    @Override
    public RocketMQLocalTransactionState executeLocalTransaction(Message message, Object arg) {
        //1. 解析消息
        Project project = (Project) arg;
        //2. 执行本地事务
        Boolean result = projectService.updateProjectStatusAndStartRepayment(project);
        //3. 返回执行结果
        if (result) {
            return RocketMQLocalTransactionState.COMMIT;
        } else {
            return RocketMQLocalTransactionState.ROLLBACK;
        }
    }

    /**
     * 执行事务回查
     **/
    @Override
    public RocketMQLocalTransactionState checkLocalTransaction(Message msg) {
        System.out.println("事务回查");
        //1. 解析消息
        String projectId = msg.getHeaders().get("projectId").toString();
        //2. 查询标的状态
        Project pro = projectMapper.selectById(projectId);
        //3. 返回结果
        if (pro.getProjectStatus().equals(ProjectCode.REPAYING.getCode())) {
            return RocketMQLocalTransactionState.COMMIT;
        } else {
            return RocketMQLocalTransactionState.ROLLBACK;
        }
    }

}
