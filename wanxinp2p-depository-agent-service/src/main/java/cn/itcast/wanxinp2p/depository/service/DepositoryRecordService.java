package cn.itcast.wanxinp2p.depository.service;

import cn.itcast.wanxinp2p.api.consumer.model.ConsumerRequest;
import cn.itcast.wanxinp2p.api.depository.model.*;
import cn.itcast.wanxinp2p.api.repayment.model.RepaymentRequest;
import cn.itcast.wanxinp2p.api.transaction.model.ProjectDTO;
import cn.itcast.wanxinp2p.depository.entity.DepositoryRecord;
import com.baomidou.mybatisplus.extension.service.IService;

public interface DepositoryRecordService extends IService<DepositoryRecord> {
    /**
     * 开通存管账户
     * @param consumerRequest 开户信息
     * @return
     */
    GatewayRequest createConsumer(ConsumerRequest consumerRequest);

    /**
     * 根据请求流水号更新请求状态
    * @param requestNo
    * @param requestsStatus
    * @return
        */
    Boolean modifyRequestStatus(String requestNo, Integer requestsStatus);

    /**
     * 保存标的
     * @param projectDTO
     * @return
     */
    DepositoryResponseDTO<? extends DepositoryBaseResponse> createProject(ProjectDTO projectDTO);

    /**
     * 远程调用存管系统获取用户余额信息
     * @param userNo 用户编码
     * @return
     */
    BalanceDetailsDTO getBalanceFromDepository(String userNo);

    /**
     * 投标预处理
     * @param userAutoPreTransactionRequest
     * @return
     */
    DepositoryResponseDTO<? extends DepositoryBaseResponse> userAutoPreTransaction(UserAutoPreTransactionRequest userAutoPreTransactionRequest);

    /**
     * 审核满标放款
     * @param loanRequest
     * @return
     */
    DepositoryResponseDTO<? extends DepositoryBaseResponse> confirmLoan(LoanRequest loanRequest);

    /**
     * 修改标的状态
     * @param modifyProjectStatusDTO
     * @return
     */
    DepositoryResponseDTO<? extends DepositoryBaseResponse> modifyProjectStatus(ModifyProjectStatusDTO modifyProjectStatusDTO);

    /**
     * 还款确认
     * @param repaymentRequest
     * @return
     */
    DepositoryResponseDTO<? extends DepositoryBaseResponse> confirmRepayment(RepaymentRequest repaymentRequest);
}
