package cn.itcast.wanxinp2p.repayment.config;

import org.apache.shardingsphere.elasticjob.reg.zookeeper.ZookeeperConfiguration;
import org.apache.shardingsphere.elasticjob.reg.zookeeper.ZookeeperRegistryCenter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ZooKeeper 配置。
 * <p>
 */
@Configuration
public class ZKRegistryCenterConfig {

    @Value("${zookeeper.connect-string:127.0.0.1:2181}")
    private String connectString;

    @Value("${zookeeper.namespace:wanxinp2p-transaction}")
    private String namespace;

    /**
     * ZooKeeper 注册中心（ElasticJob 的协调底座）。
     * initMethod = "init"：启动时连接 ZooKeeper；destroyMethod = "close"：关闭时释放连接。
     */
    @Bean(initMethod = "init", destroyMethod = "close")
    public ZookeeperRegistryCenter registryCenter() {
        ZookeeperConfiguration zkConfig = new ZookeeperConfiguration(connectString, namespace);
        zkConfig.setSessionTimeoutMilliseconds(30000);
        zkConfig.setConnectionTimeoutMilliseconds(15000);
        return new ZookeeperRegistryCenter(zkConfig);
    }
}
