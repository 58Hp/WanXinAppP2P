package cn.itcast.wanxinp2p.repayment.job;

import cn.itcast.wanxinp2p.repayment.service.RepaymentService;
import lombok.extern.slf4j.Slf4j;
import org.apache.shardingsphere.elasticjob.api.ShardingContext;
import org.apache.shardingsphere.elasticjob.simple.job.SimpleJob;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 演示任务：验证 ElasticJob + ZooKeeper 接入是否正常。
 * <p>
 * 后续真实定时任务（如满标检查、到期投标处理）可参照本类实现，通过 ShardingContext 做分片。
 */
@Slf4j
@Component
public class RepaymentJob implements SimpleJob {

    @Autowired
    private RepaymentService repaymentService;

    @Override
    public void execute(ShardingContext shardingContext) {
        log.info("ElasticJob 触发：jobName={}, shardingItem={}, shardingTotal={}",
                shardingContext.getJobName(),
                shardingContext.getShardingItem(),
                shardingContext.getShardingTotalCount());
        repaymentService.executeRepayment(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                shardingContext.getShardingTotalCount(),
                shardingContext.getShardingItem());

    }
}
