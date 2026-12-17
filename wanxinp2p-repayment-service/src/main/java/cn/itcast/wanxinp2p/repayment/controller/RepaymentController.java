package cn.itcast.wanxinp2p.repayment.controller;

import cn.itcast.wanxinp2p.api.repayment.RepaymentApi;
import cn.itcast.wanxinp2p.api.repayment.model.ProjectWithTendersDTO;
import cn.itcast.wanxinp2p.common.domain.RestResponse;
import cn.itcast.wanxinp2p.repayment.service.RepaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 还款微服务的Controller
 */
@RestController
public class RepaymentController implements RepaymentApi {

    @Autowired
    RepaymentService repaymentService;

    @Override
    @Operation(summary = "启动还款")
    @Parameter(name = "projectWithTendersDTO", description = "通过id获取标的信息", required = true)
    @PostMapping("/l/start-repayment")
    public RestResponse<String> startRepayment(@RequestBody ProjectWithTendersDTO projectWithTendersDTO) {
        String result = repaymentService.startRepayment(projectWithTendersDTO);
        return RestResponse.success(result);

    }

    @Operation(summary = "测试用户还款")
    @GetMapping("/execute-repayment/{date}")
    public void testExecuteRepayment(@PathVariable String date) {
        repaymentService.executeRepayment(date, 1, 1);
    }

    @Operation(summary = "测试还款短信提醒")
    @GetMapping("/repayment-notify/{date}")
    public void testRepaymentNotify(@PathVariable String date) {
        repaymentService.sendRepaymentNotify(date);
    }

}
