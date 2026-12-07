package cn.itcast.wanxinp2p.search.controller;

import cn.itcast.wanxinp2p.api.search.ContentSearchApi;
import cn.itcast.wanxinp2p.api.search.model.ProjectQueryParamsDTO;
import cn.itcast.wanxinp2p.api.transaction.model.ProjectDTO;
import cn.itcast.wanxinp2p.common.domain.PageVO;
import cn.itcast.wanxinp2p.common.domain.RestResponse;
import cn.itcast.wanxinp2p.search.service.ProjectIndexService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@Tag(name = "检索服务", description = "检索服务API")
public class ContentSearchController implements ContentSearchApi {

    @Autowired
    private ProjectIndexService projectIndexService;

    @Operation(description = "检索标的", parameters = {
            @Parameter(name = "projectQueryParamsDTO", description = "标的检索参数", required = true),
            @Parameter(name = "pageNo", description = "页码", required = true),
            @Parameter(name = "pageSize", description = "每页记录数"),
            @Parameter(name = "sortBy", description = "排序字段"),
            @Parameter(name = "order", description = "顺序")
    })
    @PostMapping(value = "/l/projects/indexes/q")
    public RestResponse<PageVO<ProjectDTO>> queryProjectIndex(@RequestBody ProjectQueryParamsDTO projectQueryParamsDTO,
                                                              @RequestParam Integer pageNo, @RequestParam Integer pageSize,
                                                              @RequestParam(required = false) String sortBy,
                                                              @RequestParam(required = false) String order) {
        PageVO<ProjectDTO> projects = projectIndexService.queryProjectIndex(projectQueryParamsDTO, pageNo, pageSize, sortBy, order);
        return RestResponse.success(projects);
    }
}
