package cn.itcast.wanxinp2p.api.repayment;

import cn.itcast.wanxinp2p.api.repayment.model.ProjectWithTendersDTO;
import cn.itcast.wanxinp2p.common.domain.RestResponse;

/**
 * 还款服务 API
 */
public interface RepaymentApi {

    /**
     * 启动还款（生成还款计划）
     *
     * @param projectWithTendersDTO 标的信息 + 投标信息
     * @return
     */
    RestResponse<String> startRepayment(ProjectWithTendersDTO projectWithTendersDTO);
}
