package cn.itcast.wanxinp2p.depository.controller;

import cn.itcast.wanxinp2p.api.consumer.model.ConsumerRequest;
import cn.itcast.wanxinp2p.api.depository.DepositoryAgentApi;
import cn.itcast.wanxinp2p.api.depository.model.*;
import cn.itcast.wanxinp2p.api.repayment.model.RepaymentRequest;
import cn.itcast.wanxinp2p.api.transaction.model.ProjectDTO;
import cn.itcast.wanxinp2p.common.domain.RestResponse;
import cn.itcast.wanxinp2p.depository.service.DepositoryRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 存管代理服务
 */
@Tag(name = "存管代理服务")
@RestController
public class DepositoryAgentController implements DepositoryAgentApi {

    @Autowired
    private DepositoryRecordService depositoryRecordService;

    @Override
    @Operation(summary = "生成开户请求数据", parameters = {
            @Parameter(name = "consumerRequest", description = "开户信息", required = true, schema = @Schema(implementation = ConsumerRequest.class))
    })
    @PostMapping("/l/consumers")
    public RestResponse<GatewayRequest> createConsumer(@RequestBody ConsumerRequest consumerRequest) {
        return RestResponse.success(depositoryRecordService.createConsumer(consumerRequest));
    }

    @Override
    @Operation(summary = "向银行存管系统发送标的信息", parameters = {
            @Parameter(name = "projectDTO", description = "向银行存管系统发送标的信息", required = true, schema = @Schema(implementation = ProjectDTO.class))
    })
    @PostMapping("/l/createProject")
    public RestResponse<String> createProject(@RequestBody ProjectDTO projectDTO) {
        DepositoryResponseDTO<? extends DepositoryBaseResponse> depositoryResponse =
                depositoryRecordService.createProject(projectDTO);
        RestResponse<String> restResponse = new RestResponse<String>();
        restResponse.setResult(depositoryResponse.getRespData().getRespCode());
        restResponse.setMsg(depositoryResponse.getRespData().getRespMsg());
        return restResponse;
    }

    @Override
    @Operation(summary = "预授权处理", parameters = {
            @Parameter(name = "userAutoPreTransactionRequest", description = "平台向存管系统发送标的信息", required = true, schema = @Schema(implementation = UserAutoPreTransactionRequest.class))
    })
    @PostMapping("/l/user-auto-pre-transaction")
    public RestResponse<String> userAutoPreTransaction(@RequestBody UserAutoPreTransactionRequest userAutoPreTransactionRequest) {
        DepositoryResponseDTO<? extends DepositoryBaseResponse> depositoryResponse = depositoryRecordService.userAutoPreTransaction(userAutoPreTransactionRequest);
        return getRestResponse(depositoryResponse);
    }

    @Override
    @Operation(description ="获取用户可用余额", parameters = {
            @Parameter(name = "userNo", description = "用户编码", required = true)
    })
    @GetMapping("/l/balances/{userNo}")
    public RestResponse<BalanceDetailsDTO> getBalance(@PathVariable String userNo) {
        BalanceDetailsDTO balanceFromDepository = depositoryRecordService.getBalanceFromDepository(userNo);
        return RestResponse.success(balanceFromDepository);
    }

    /**
     * 统一处理响应信息
     *
     * @param depositoryResponse
     * @return
     */
    private RestResponse<String> getRestResponse(DepositoryResponseDTO<? extends DepositoryBaseResponse> depositoryResponse) {
        final RestResponse<String> restResponse = new RestResponse<>();
        restResponse.setResult(depositoryResponse.getRespData().getRespCode());
        restResponse.setMsg(depositoryResponse.getRespData().getRespMsg());
        return restResponse;
    }

    @Override
    @Operation(description = "审核标的满标放款", parameters = {
            @Parameter(name = "loanRequest", description = "标的满标放款信息", required = true)
    })
    @PostMapping("l/confirm-loan")
    public RestResponse<String> confirmLoan(@RequestBody LoanRequest loanRequest) {
        DepositoryResponseDTO<? extends DepositoryBaseResponse> depositoryResponse = depositoryRecordService.confirmLoan(loanRequest);
        return getRestResponse(depositoryResponse);
    }


    @Override
    @Operation(description = "修改标的状态", parameters = {
            @Parameter(name = "modifyProjectStatusDTO", description = "修改标的状态DTO", required = true, schema = @Schema(implementation = ModifyProjectStatusDTO.class))
    })
    @PostMapping("l/modify-project-status")
    public RestResponse<String> modifyProjectStatus(@RequestBody ModifyProjectStatusDTO modifyProjectStatusDTO) {
        DepositoryResponseDTO<? extends DepositoryBaseResponse> depositoryResponse = depositoryRecordService.modifyProjectStatus(modifyProjectStatusDTO);
        return getRestResponse(depositoryResponse);
    }

    @Override
    @Operation(description = "确认还款", parameters = {
            @Parameter(name = "repaymentRequest", description = "还款信息", required = true)
    })
    @PostMapping("l/confirm-repayment")
    public RestResponse<String> confirmRepayment(@RequestBody RepaymentRequest repaymentRequest) {
        DepositoryResponseDTO<? extends DepositoryBaseResponse> depositoryResponse =
                depositoryRecordService.confirmRepayment(repaymentRequest);
        return getRestResponse(depositoryResponse);
    }

}
