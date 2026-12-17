package cn.itcast.wanxinp2p.repayment.config;

import cn.itcast.wanxinp2p.repayment.job.RepaymentJob;
import org.apache.shardingsphere.elasticjob.api.JobConfiguration;
import org.apache.shardingsphere.elasticjob.lite.api.bootstrap.impl.ScheduleJobBootstrap;
import org.apache.shardingsphere.elasticjob.reg.zookeeper.ZookeeperRegistryCenter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ElasticJobConfig {
    @Autowired
    RepaymentJob repaymentJob;

    @Autowired
    ZookeeperRegistryCenter registryCenter;

    @Value("${p2p.job.count}")
    private int shardingCount;

    @Value("${p2p.job.cron}")
    private String cron;

    /**
     * 注册演示任务。
     * initMethod = "schedule"：应用启动时自动开始调度。
     */
    @Bean(initMethod = "schedule", destroyMethod = "shutdown")
    public ScheduleJobBootstrap transactionDemoJobBootstrap(ZookeeperRegistryCenter registryCenter, RepaymentJob demoJob) {
        JobConfiguration config = JobConfiguration.newBuilder("RepaymentJob", shardingCount)
                .cron(cron)
                .overwrite(true)
                .build();
        return new ScheduleJobBootstrap(registryCenter, demoJob, config);
    }
}
