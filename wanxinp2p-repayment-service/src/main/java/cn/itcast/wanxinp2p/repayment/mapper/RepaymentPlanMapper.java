package cn.itcast.wanxinp2p.repayment.mapper;

import cn.itcast.wanxinp2p.repayment.entity.RepaymentPlan;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface RepaymentPlanMapper extends BaseMapper<RepaymentPlan> {

    List<RepaymentPlan> selectDueRepayment(String date);

    List<RepaymentPlan> selectDueRepaymentWithSharding(@Param("date") String date, @Param("shardingCount") int shardingCount,
                                           @Param("shardingItem") int shardingItem);

}
