package cn.itcast.wanxinp2p.depository.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 本类用于获取配置文件中的配置, 封装成service方便调用
 */
@Data
@Component
public class ConfigService {

    /**
     * 银行存管系统服务地址
     */
    @Value("${depository.url:}")
    private String depositoryUrl;

    /**
     * 银行存管系统公钥
     */
    @Value("${depository.publicKey:}")
    private String depositoryPublicKey;

    /**
     * 万信P2P系统公钥
     */
    @Value("${p2p.publicKey:}")
    private String p2pPublicKey;

    /**
     * 万信P2P系统 标识
     */
    @Value("${p2p.code:}")
    private String p2pCode;

    /**
     * 万信P2P系统私钥
     */
    @Value("${p2p.privateKey:}")
    private String p2pPrivateKey;

}
