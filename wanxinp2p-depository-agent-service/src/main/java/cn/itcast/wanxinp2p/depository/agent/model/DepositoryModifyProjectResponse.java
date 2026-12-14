package cn.itcast.wanxinp2p.depository.agent.model;

import cn.itcast.wanxinp2p.api.depository.model.DepositoryBaseResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class DepositoryModifyProjectResponse extends DepositoryBaseResponse {

    @Schema(description = "标的状态")
    private String projectStatus;

}
