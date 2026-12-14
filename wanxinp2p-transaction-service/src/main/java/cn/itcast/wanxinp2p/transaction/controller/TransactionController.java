package cn.itcast.wanxinp2p.transaction.controller;

import cn.itcast.wanxinp2p.api.transaction.TransactionApi;
import cn.itcast.wanxinp2p.api.transaction.model.*;
import cn.itcast.wanxinp2p.common.domain.PageVO;
import cn.itcast.wanxinp2p.common.domain.RestResponse;
import cn.itcast.wanxinp2p.transaction.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TransactionController implements TransactionApi {

    @Autowired
    ProjectService projectService;

    @Operation(description = "借款人发标", parameters = {
            @Parameter(name = "project", description = "标的信息", required = true, schema = @Schema(implementation = ProjectDTO.class))
    })
    @PostMapping("/my/projects")
    public RestResponse<ProjectDTO> createProject(@RequestBody ProjectDTO projectDTO) {
        return RestResponse.success(projectService.createProject(projectDTO));
    }

    @Operation(description = "检索标的信息", parameters = {
            @Parameter(name = "projectQueryDTO", description = "标的信息查询对象", required = true, schema = @Schema(implementation = ProjectQueryDTO.class)),
            @Parameter(name = "order", description = "顺序", required = false),
            @Parameter(name = "pageNo", description = "页码", required = true),
            @Parameter(name = "pageSize", description = "每页记录数", required = true),
            @Parameter(name = "sortBy", description = "排序字段", required = false)
    })
    @PostMapping("/projects/q")
    public RestResponse<PageVO<ProjectDTO>> queryProjects(@RequestBody ProjectQueryDTO projectQueryDTO,
                                                          @RequestParam(required = false) String order,
                                                          @RequestParam Integer pageNo,
                                                          @RequestParam Integer pageSize,
                                                          @RequestParam(required = false) String sortBy) {
        PageVO<ProjectDTO> projects = projectService.queryProjectsByQueryDTO(projectQueryDTO, order, pageNo, pageSize, sortBy);
        return RestResponse.success(projects);
    }

    @Override
    @Operation(description = "从ES检索标的信息", parameters = {
            @Parameter(name = "projectQueryDTO", description = "标的信息条件对象", required = true),
            @Parameter(name = "order", description = "顺序", required = false),
            @Parameter(name = "pageNo", description = "页码", required = true),
            @Parameter(name = "pageSize", description = "每页记录数", required = true),
            @Parameter(name = "sortBy", description = "排序字段", required = false)
    })
    @PostMapping("/projects/indexes/q")
    public RestResponse<PageVO<ProjectDTO>> queryProjectsWithIndex(@RequestBody ProjectQueryDTO projectQueryDTO,
                                                                   Integer pageNo, Integer pageSize, String sortBy, String order) {
        PageVO<ProjectDTO> projects = projectService.queryProjects(projectQueryDTO, order, pageNo, pageSize, sortBy);
        return RestResponse.success(projects);
    }


    @Override
    @Operation(description = "管理员审核标的信息", parameters = {
            @Parameter(name = "id", description = "标的id", required = true),
            @Parameter(name = "approveStatus", description = "审批状态", required = true)
    })
    @PutMapping("/m/projects/{id}/projectStatus/{approveStatus}")
    public RestResponse<String> projectsApprovalStatus(@PathVariable("id") Long id, @PathVariable("approveStatus") String approveStatus) {
        String result = projectService.projectsApprovalStatus(id, approveStatus);
        return RestResponse.success(result);
    }

    @Override
    @Operation(description = "通过ids获取多个标的")
    @GetMapping("/projects/{ids}")
    public RestResponse<List<ProjectDTO>> queryProjectsIds(@PathVariable String ids) {
        List<ProjectDTO> projectDTOS = projectService.queryProjectsIds(ids);
        return RestResponse.success(projectDTOS);
    }

    @Override
    @Operation(description = "根据标的id查询投标记录")
    @GetMapping("/tenders/projects/{id}")
    public RestResponse<List<TenderOverviewDTO>> queryTendersByProjectId(@PathVariable Long id) {
        return RestResponse.success(projectService.queryTendersByProjectId(id));
    }

    @Override
    @Operation(description = "用户投标", parameters = {
    @Parameter(name = "projectInvestDTO", description = "投标信息",
            required = true, schema = @Schema(implementation = ProjectInvestDTO.class))
    })
    @PostMapping("/my/tenders")
    public RestResponse<TenderDTO> createTender(@RequestBody ProjectInvestDTO projectInvestDTO){
        TenderDTO tenderDTO = projectService.createTender(projectInvestDTO);
        return RestResponse.success(tenderDTO);
    }

    @Override
    @Operation(description = "审核标的满标放款", parameters = {
            @Parameter(name = "id", description = "标的id", required = true),
            @Parameter(name = "approveStatus", description = "标的审核状态", required = true),
            @Parameter(name = "commission", description = "平台佣金", required = true)
    })
    @PutMapping("/m/loans/{id}/projectStatus/{approveStatus}")
    public RestResponse<String> loansApprovalStatus(@PathVariable("id") Long id,
                                                    @PathVariable("approveStatus") String approveStatus, String commission) {
        String result = projectService.loansApprovalStatus(id, approveStatus, commission);
        return RestResponse.success(result);
    }

}
