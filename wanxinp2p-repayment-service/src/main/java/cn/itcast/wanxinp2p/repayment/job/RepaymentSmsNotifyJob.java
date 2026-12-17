package cn.itcast.wanxinp2p.repayment.job;

import cn.itcast.wanxinp2p.repayment.service.RepaymentService;
import org.apache.shardingsphere.elasticjob.api.ShardingContext;
import org.apache.shardingsphere.elasticjob.simple.job.SimpleJob;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class RepaymentSmsNotifyJob implements SimpleJob {

    @Autowired
    private RepaymentService repaymentService;


    @Override
    public void execute(ShardingContext shardingContext) {
        //调用业务层执行还款任务
        repaymentService.executeRepayment(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                shardingContext.getShardingTotalCount(),
                shardingContext.getShardingItem());
        //调用业务层执行还款短信提醒任务(提前一天)
        repaymentService.sendRepaymentNotify(LocalDate.now().plusDays(1)
                .format(DateTimeFormatter.ISO_LOCAL_DATE));

    }
}
