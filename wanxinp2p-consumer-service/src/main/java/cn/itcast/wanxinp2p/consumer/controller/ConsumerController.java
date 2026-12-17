package cn.itcast.wanxinp2p.consumer.controller;

import cn.itcast.wanxinp2p.api.consumer.ConsumerApi;
import cn.itcast.wanxinp2p.api.consumer.model.*;
import cn.itcast.wanxinp2p.api.depository.model.BalanceDetailsDTO;
import cn.itcast.wanxinp2p.api.depository.model.GatewayRequest;
import cn.itcast.wanxinp2p.common.domain.RestResponse;
import cn.itcast.wanxinp2p.common.util.SecurityUtil;
import cn.itcast.wanxinp2p.consumer.service.BankCardService;
import cn.itcast.wanxinp2p.consumer.service.ConsumerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "用户服务的Controller", description = "用户服务API")
public class ConsumerController implements ConsumerApi {

    @Resource
    ConsumerService consumerService;

    @Autowired
    BankCardService bankCardService;

    @Override
    @Operation(description = "用户注册",
    parameters = {
            @Parameter(name = "consumerRegisterDTO", description = "注册信息", required = true, schema = @Schema(implementation = ConsumerRegisterDTO.class))
    })
    @PostMapping(value = "/consumers")
    public RestResponse register(@RequestBody ConsumerRegisterDTO consumerRegisterDTO) {
        consumerService.register(consumerRegisterDTO);
        return RestResponse.success();
    }

    @Override
    @Operation(description = "生成开户请求数据",
    parameters = {
            @Parameter(name = "consumerRequest", description = "开户信息", required = true, schema = @Schema(implementation = ConsumerRequest.class))
    })
    @PostMapping("/my/consumers")
    public RestResponse<GatewayRequest> createConsumer(@RequestBody ConsumerRequest consumerRequest) {
        return consumerService.createConsumer(consumerRequest);
    }

    @Override
    @Operation(description = "获取登录用户信息")
    @GetMapping("/my/consumers")
    public RestResponse<ConsumerDTO> getMyConsumer(@RequestHeader(name = "X-User-Mobile") String mobile) {
        ConsumerDTO consumerDTO = consumerService.getByMobile(mobile);
        return RestResponse.success(consumerDTO);
    }

    @Override
    @Operation(description = "获取当前登录用户信息")
    @GetMapping("/l/currConsumer")
    public RestResponse<ConsumerDTO> getCurrConsumer(@RequestParam("mobile") String mobile) {
        ConsumerDTO consumerDTO = consumerService.getByMobile(mobile);
        return RestResponse.success(consumerDTO);
    }

    @Override
    @Operation(description = "获取借款人用户信息", parameters = {
            @Parameter(name = "id", description = "用户标识", required = true)
    })
    @GetMapping("/my/borrowers/{id}")
    public RestResponse<BorrowerDTO> getBorrower(@PathVariable Long id) {
        return RestResponse.success(consumerService.getBorrower(id));
    }

    @Override
    @Operation(description = "获取当前登录用户的银行卡信息")
    @GetMapping("/my/bank-cards")
    public RestResponse<BankCardDTO> getConsumerBankCard() {
        String mobile = SecurityUtil.getCurrentMobile();
        BankCardDTO bankCardDTO = bankCardService.getByMobile(mobile);
        return RestResponse.success(bankCardDTO);
    }

    @Override
    @GetMapping("/my/balances")
    public RestResponse<BalanceDetailsDTO> getMyBalance() {
        ConsumerDTO consumerDTO = consumerService.getByMobile(SecurityUtil.getCurrentMobile());
        return consumerService.getMyBalance(consumerDTO.getUserNo());
    }

    @Override
    @Operation(summary = "获取借款人用户信息-供微服务访问", parameters = {
            @Parameter(name = "id", description = "用户标识", required = true)
    })
    @GetMapping("/l/borrowers/{id}")
    public RestResponse<BorrowerDTO> getBorrowerMobile(@PathVariable Long id) {
        return RestResponse.success(consumerService.getBorrower(id));
    }

}
