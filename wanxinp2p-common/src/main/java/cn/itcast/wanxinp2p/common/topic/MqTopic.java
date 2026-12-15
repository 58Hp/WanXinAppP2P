package cn.itcast.wanxinp2p.common.topic;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum MqTopic {
    TP_GATEWAY_NOTIFY_AGENT_WITH_PERSIONAL_REGISTER("TP_GATEWAY_NOTIFY", "PERSONAL_REGISTER"),
    TP_START_REPAYMENT("TP_START_REPAYMENT", "*");

    String topic;
    String tag;

    @Override
    public String toString(){
        return String.join(":", this.topic, this.tag);
    }
}
