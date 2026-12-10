package cn.itcast.wanxinp2p.search.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Getter
public class EsProperties {
    // 商品详情的索引名
    @Value("${wanxinp2p.es.index}")
    private String wanxinp2pIndex;

}