package cn.itcast.wanxinp2p.repayment.mapper;

import cn.itcast.wanxinp2p.repayment.entity.RepaymentPlan;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

public interface RepaymentPlanMapper extends BaseMapper<RepaymentPlan> {

    List<RepaymentPlan> selectDueRepayment(String date);

}
