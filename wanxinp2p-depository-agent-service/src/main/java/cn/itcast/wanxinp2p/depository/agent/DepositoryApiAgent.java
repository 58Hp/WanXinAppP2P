package cn.itcast.wanxinp2p.depository.agent;

import cn.itcast.wanxinp2p.api.depository.model.BalanceDetailsDTO;
import cn.itcast.wanxinp2p.api.depository.model.DepositoryBaseResponse;
import cn.itcast.wanxinp2p.api.depository.model.DepositoryResponseDTO;
import cn.itcast.wanxinp2p.api.depository.model.UserAutoPreTransactionResponse;
import cn.itcast.wanxinp2p.depository.agent.model.ConfirmRepaymentResponse;
import cn.itcast.wanxinp2p.depository.agent.model.DepositoryModifyProjectResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 调用银行存管系统feign
 */
@FeignClient(value = "wanxindepository", path = "/wanxindepository")
public interface DepositoryApiAgent {

    @GetMapping(value = "/service", params = "serviceName=CREATE_PROJECT")
    DepositoryResponseDTO<DepositoryBaseResponse> createProject(@RequestParam String serviceName, @RequestParam String platformNo,
                                                                @RequestParam String signature, @RequestParam String reqData);

    /**
     * 预授权处理
     * @param serviceName
     * @param platformNo
     * @param signature
     * @param reqData
     * @return
     */
    @GetMapping(value = "/service", params = "serviceName=USER_AUTO_PRE_TRANSACTION")
    DepositoryResponseDTO<UserAutoPreTransactionResponse> authorizeAutoPreTransaction(
            @RequestParam String serviceName, @RequestParam String platformNo, @RequestParam String signature,
            @RequestParam String reqData);

    @GetMapping(value = "/balance-details/{userNo}")
    BalanceDetailsDTO getBalanceFromDepository(@PathVariable String userNo);

    @GetMapping(value = "/service", params = "serviceName=CONFIRM_LOAN")
    DepositoryResponseDTO<DepositoryBaseResponse> confirmLoan(@RequestParam String serviceName, @RequestParam String platformNo,
                                                        @RequestParam String signature, @RequestParam String reqData);

    @GetMapping(value = "/service", params = "serviceName=MODIFY_PROJECT")
    DepositoryResponseDTO<DepositoryModifyProjectResponse> modifyProject(@RequestParam String serviceName, @RequestParam String platformNo,
                                                                         @RequestParam String signature, @RequestParam String reqData);

    /**
     * 将还款预处理冻结的资金划转至投资人账户
     * @param serviceName
     * @param platformNo
     * @param signature
     * @param reqData
     * @return
     */
    @GetMapping(value = "/service", params = "serviceName=CONFIRM_REPAYMENT")
    DepositoryResponseDTO<ConfirmRepaymentResponse> confirmRepayment(@RequestParam String serviceName, @RequestParam String platformNo,
                                                                     @RequestParam String signature, @RequestParam String reqData);
}
