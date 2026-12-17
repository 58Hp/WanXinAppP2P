package cn.itcast.wanxinp2p.repayment.sms;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Slf4j
public class QCloudSmsServiceImpl implements SmsService{
    @Override
    public void sendRepaymentNotify(String mobile, String date, BigDecimal amount) {
        log.info("已经给{}发送消息，还款截止时间为：{}，应还金额为：{}", mobile, date, amount);
    }
}
