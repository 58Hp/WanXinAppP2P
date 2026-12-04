package cn.itcast.wanxinp2p.transaction.agent;

import cn.itcast.wanxinp2p.api.transaction.model.ProjectDTO;
import cn.itcast.wanxinp2p.common.domain.RestResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(value = "depository-agent-service", path = "/depository-agent")
public interface DepositoryAgentApiAgent {

    @PostMapping(value = "/l/createProject")
    RestResponse<String> createProject(ProjectDTO projectDTO);

}
