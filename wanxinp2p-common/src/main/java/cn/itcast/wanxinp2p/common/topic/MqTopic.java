package cn.itcast.wanxinp2p.common.topic;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum MqTopic {
    TP_GATEWAY_NOTIFY_AGENT_WITH_PERSIONAL_REGISTER("TP_GATEWAY_NOTIFY_AGENT", "PERSONAL_REGISTER");

    String topic;
    String tag;
}
