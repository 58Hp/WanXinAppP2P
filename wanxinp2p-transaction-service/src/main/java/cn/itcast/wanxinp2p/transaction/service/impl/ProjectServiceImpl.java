package cn.itcast.wanxinp2p.transaction.service.impl;

import cn.itcast.wanxinp2p.api.consumer.model.ConsumerDTO;
import cn.itcast.wanxinp2p.api.depository.model.LoanDetailRequest;
import cn.itcast.wanxinp2p.api.depository.model.LoanRequest;
import cn.itcast.wanxinp2p.api.depository.model.ModifyProjectStatusDTO;
import cn.itcast.wanxinp2p.api.depository.model.UserAutoPreTransactionRequest;
import cn.itcast.wanxinp2p.api.repayment.model.ProjectWithTendersDTO;
import cn.itcast.wanxinp2p.api.transaction.model.*;
import cn.itcast.wanxinp2p.common.domain.*;
import cn.itcast.wanxinp2p.common.util.CodeNoUtil;
import cn.itcast.wanxinp2p.common.util.CommonUtil;
import cn.itcast.wanxinp2p.common.util.SecurityUtil;
import cn.itcast.wanxinp2p.transaction.agent.ConsumerApiAgent;
import cn.itcast.wanxinp2p.transaction.agent.ContentSearchApiAgent;
import cn.itcast.wanxinp2p.transaction.agent.DepositoryAgentApiAgent;
import cn.itcast.wanxinp2p.transaction.common.constant.TradingCode;
import cn.itcast.wanxinp2p.transaction.common.constant.TransactionErrorCode;
import cn.itcast.wanxinp2p.transaction.common.utils.IncomeCalcUtil;
import cn.itcast.wanxinp2p.transaction.converter.ProjectConverter;
import cn.itcast.wanxinp2p.transaction.converter.TenderConverter;
import cn.itcast.wanxinp2p.transaction.entity.Project;
import cn.itcast.wanxinp2p.transaction.entity.Tender;
import cn.itcast.wanxinp2p.transaction.mapper.ProjectMapper;
import cn.itcast.wanxinp2p.transaction.mapper.TenderMapper;
import cn.itcast.wanxinp2p.transaction.mq.P2pTransactionProducer;
import cn.itcast.wanxinp2p.transaction.service.ConfigService;
import cn.itcast.wanxinp2p.transaction.service.ProjectService;
import com.alibaba.cloud.commons.lang.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {

    @Autowired
    private ConsumerApiAgent consumerApiAgent;

    @Autowired
    private DepositoryAgentApiAgent depositoryAgentApiAgent;
    
    @Autowired
    private ConfigService configService;

    @Autowired
    private ContentSearchApiAgent contentSearchApiAgent;

    @Autowired
    private TenderMapper tenderMapper;

    @Autowired
    private P2pTransactionProducer p2pTransactionProducer;


    @Override
    public ProjectDTO createProject(ProjectDTO projectDTO) {
        RestResponse<ConsumerDTO> consumerRsp = consumerApiAgent.getCurrConsumer(SecurityUtil.getCurrentMobile());
        ConsumerDTO consumerDTO = consumerRsp.getResult();
        // 设置用户编码
        projectDTO.setUserNo(consumerDTO.getUserNo());
        // 设置用户id
        projectDTO.setConsumerId(consumerDTO.getId());
        // 生成标的编码
        projectDTO.setProjectNo(CodeNoUtil.getNo(CodePrefixCode.CODE_PROJECT_PREFIX));
        // 标的状态修改
        projectDTO.setProjectStatus(ProjectCode.COLLECTING.getCode());
        // 标的可用状态修改, 未同步
        projectDTO.setStatus(StatusCode.STATUS_OUT.getCode());
        // 设置标的创建时间
        projectDTO.setCreateDate(LocalDateTime.now());
        // 设置还款方式
        projectDTO.setRepaymentWay(RepaymentWayCode.FIXED_REPAYMENT.getCode());
        // 设置标的类型
        projectDTO.setType("NEW");
        // 把dto转换为entity
        Project project = ProjectConverter.INSTANCE.convertProjectDTOToEntity(projectDTO);
        // 设置利率(需要在Apollo上进行配置)
        // 年化利率(借款人视图)
        project.setBorrowerAnnualRate(configService.getBorrowerAnnualRate());
        // 年化利率(投资人视图)
        project.setAnnualRate(configService.getAnnualRate());
        // 年化利率(平台佣金，利差)

        project.setCommissionAnnualRate(configService.getCommissionAnnualRate());
        // 债权转让
        project.setIsAssignment(0);
        // 设置标的名字, 姓名+性别+第N次借款
        // 判断男女
        String sex = Integer.parseInt(consumerDTO.getIdNumber().substring(16, 17)) % 2 == 0 ? "女士" : "先生";
        // 构造借款次数查询条件
        QueryWrapper<Project> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(Project::getConsumerId,  consumerDTO.getId());
        project.setName(consumerDTO.getFullname() + sex + "第" + (count(queryWrapper) + 1) + "次借款");
        project.setModifyDate(LocalDateTime.now());
        // 保存到数据库
        save(project);
        // 设置主键
        projectDTO.setId(project.getId());
        projectDTO.setName(project.getName());
        return projectDTO;
    }

    @Override
    public PageVO<ProjectDTO> queryProjectsByQueryDTO(ProjectQueryDTO projectQueryDTO,
                                                      String order, Integer pageNo, Integer pageSize, String sortBy) {
        // 条件构造器
        QueryWrapper<Project> queryWrapper = new QueryWrapper();
        // 标的类型
        if (StringUtils.isNotBlank(projectQueryDTO.getType())) {
            queryWrapper.lambda().eq(Project::getType, projectQueryDTO.getType());
        }
        // 起止年化利率(投资人) -- 区间
        if (null != projectQueryDTO.getStartAnnualRate()) {
            queryWrapper.lambda().ge(Project::getAnnualRate, projectQueryDTO.getStartAnnualRate());
        }
        if (null != projectQueryDTO.getEndAnnualRate()) {
            queryWrapper.lambda().le(Project::getAnnualRate, projectQueryDTO.getStartAnnualRate());
        }
        // 借款期限 -- 区间
        if (null != projectQueryDTO.getStartPeriod()) {
            queryWrapper.lambda().ge(Project::getPeriod, projectQueryDTO.getStartPeriod());
        }
        if (null != projectQueryDTO.getEndPeriod()) {
            queryWrapper.lambda().le(Project::getPeriod, projectQueryDTO.getEndPeriod());
        }
        // 标的状态
        if (StringUtils.isNotBlank(projectQueryDTO.getProjectStatus())) {
            queryWrapper.lambda().eq(Project::getProjectStatus, projectQueryDTO.getProjectStatus());
        }
        // 可用状态
        if (null != projectQueryDTO.getStatus()) {
            queryWrapper.lambda().eq(Project::getStatus, projectQueryDTO.getStatus());
        }
        // 构造分页对象
        Page<Project> page = new Page<>(pageNo, pageSize);
        // 处理排序 order值: desc 或者 asc
        if (StringUtils.isNotBlank(order) && StringUtils.isNotBlank(sortBy)) {
            if (order.toLowerCase().equals("asc")) {
                queryWrapper.orderByAsc(sortBy);
            } else if (order.toLowerCase().equals("desc")) {
                queryWrapper.orderByDesc(sortBy);
            }
        } else {
            //默认按发标时间倒序排序
            queryWrapper.lambda().orderByDesc(Project::getCreateDate);
        }
        // 执行查询
        IPage<Project> projectIPage = page(page, queryWrapper);
        // ENTITY转换为DTO, 不向外部暴露ENTITY
        List<ProjectDTO> dtoList = ProjectConverter.INSTANCE.convertProjectEntityListToDTOList(projectIPage.getRecords());
        // 封装结果集
        return new PageVO<>(dtoList, projectIPage.getTotal(), pageNo, pageSize);
    }

    @Override
    public PageVO<ProjectDTO> queryProjects(ProjectQueryDTO projectQueryDTO, String order, Integer pageNo, Integer pageSize, String sortBy) {
        RestResponse<PageVO<ProjectDTO>> esResponse = contentSearchApiAgent.queryProjectIndex(projectQueryDTO, pageNo, pageSize, sortBy, order);
        if (!esResponse.isSuccessful()) {
            throw new BusinessException(CommonErrorCode.UNKOWN);
        }
        return esResponse.getResult();
    }


    @Override
    public String projectsApprovalStatus(Long id, String approveStatus) {
        // 1.根据id查询出标的信息并转换为DTO对象
        final Project project = getById(id);
        final ProjectDTO projectDTO = ProjectConverter.INSTANCE.toProjectDTO(project);
        // 2.生成请求流水号
        projectDTO.setRequestNo(CodeNoUtil.getNo(CodePrefixCode.CODE_REQUEST_PREFIX));
        // 3.调用存管代理服务同步标的信息
        final RestResponse<String> restResponse = depositoryAgentApiAgent.createProject(projectDTO);
        if (DepositoryReturnCode.RETURN_CODE_00000.getCode().equals(restResponse.getResult())) {
            // 4.修改状态为: 已发布
            update(Wrappers.<Project>lambdaUpdate()
                    .set(Project::getStatus,Integer.parseInt(approveStatus))
                    .eq(Project::getId,id));
            return "success";
        }
        // 5.失败抛出一个业务异常
        throw new BusinessException(TransactionErrorCode.E_150113);
    }

    @Override
    public List<ProjectDTO> queryProjectsIds(String ids) {
        //1.构造查询条件
        QueryWrapper<Project> queryWrapper = new QueryWrapper<>();
        List<Long> list = new ArrayList<>();
        Arrays.asList(ids.split(",")).forEach(str -> {
            list.add(Long.parseLong(str));
        });
        queryWrapper.lambda().in(Project::getId, list);
        //2.执行查询
        List<Project> projects = list(queryWrapper);
        List<ProjectDTO> dtos = new ArrayList<>();
        //3.实体转DTO并封装信息
        for (Project project : projects) {
            // 实体转换为DTO
            ProjectDTO projectDTO = ProjectConverter.INSTANCE.toProjectDTO(project);
            // 封装剩余额度
            projectDTO.setRemainingAmount(getProjectRemainingAmount(project));
            // 封装标的已投记录数
            projectDTO.setTenderCount(tenderMapper.selectCount(Wrappers.<Tender>lambdaQuery().eq(Tender::getProjectId,project.getId())).intValue());
            dtos.add(projectDTO);
        }
        return dtos;
    }

    /**
     * 获取标的剩余可投额度
     *
     * @param project
     * @return
     */
    private BigDecimal getProjectRemainingAmount(Project project) {
        // 根据标的id在投标表查询已投金额
        List<BigDecimal> decimalList = tenderMapper.selectAmountInvestedByProjectId(project.getId());
        // 求和结果集
        BigDecimal amountInvested = new BigDecimal("0.0");
        for (BigDecimal d : decimalList) {
            amountInvested = amountInvested.add(d);
        }
        // 得到剩余额度
        return project.getAmount().subtract(amountInvested);
    }

    @Override
    public List<TenderOverviewDTO> queryTendersByProjectId(Long id) {
        List<Tender> tenderList = tenderMapper.selectList(Wrappers.<Tender>lambdaQuery().eq(Tender::getProjectId,id));
        if(tenderList.isEmpty()){
            return new ArrayList<>();
        }
        List<TenderOverviewDTO> tenderOverviewDTOList = new ArrayList<>();
        tenderList.forEach(tender -> {
            TenderOverviewDTO tenderOverviewDTO = TenderConverter.INSTANCE.toTenderOverviewDTO(tender);
            tenderOverviewDTO.setConsumerUsername(CommonUtil

                    .hiddenMobile(tenderOverviewDTO.getConsumerUsername()));
            tenderOverviewDTOList.add(tenderOverviewDTO);
        });
        return tenderOverviewDTOList;
    }

    @Override
    public TenderDTO createTender(ProjectInvestDTO projectInvestDTO) {

        // 1. 取数据
        BigDecimal amount = new BigDecimal(projectInvestDTO.getAmount());
        ConsumerDTO currConsumer = getCurrentConsumer();
        Project project = getById(projectInvestDTO.getId());

        // 2. 校验
        validateMinAmount(amount);
        validateBalance(currConsumer, amount);
        validateNotFull(project);
        validateRemainingAmount(project, amount);

        // 3.1.保存投标信息并发送给存管代理服务
        Tender tender = saveTenderInfo(amount, currConsumer, projectInvestDTO, project);
        // 3.2 发送数据给存管代理服务
        sendTenderInfoToDepository(projectInvestDTO, amount, currConsumer, project, tender);

        // 4. 状态更新
        updateStatusAfterSuccess(tender, project);
        // 5. 组装返回
        return assembleTenderDTO(tender, project, amount);
    }

    private TenderDTO assembleTenderDTO(Tender tender, Project project, BigDecimal amount) {
        TenderDTO dto = TenderConverter.INSTANCE.toTenderDTO(tender);
        // 封装标的信息
        project.setRepaymentWay(RepaymentWayCode.FIXED_REPAYMENT.getDesc());
        dto.setProject(ProjectConverter.INSTANCE.toProjectDTO(project));
        // 根据标的期限计算还款月数
        Integer month = (int) Math.ceil(project.getPeriod() / 30.0);
        dto.setExpectedIncome(IncomeCalcUtil.getIncomeTotalInterest(amount, configService.getAnnualRate(), month));
        return dto;
    }

    private void updateStatusAfterSuccess(Tender tender, Project project) {
        // 状态更新
        tender.setStatus(1);
        tenderMapper.updateById(tender);
        // 投标成功后判断标的是否已投满, 如果满标, 更新标的状态
        if (getProjectRemainingAmount(project).compareTo(BigDecimal.ZERO) == 0) {
            project.setProjectStatus(ProjectCode.FULLY.getCode());
            updateById(project);
        }
    }

    private ConsumerDTO getCurrentConsumer() {
        String mobile = SecurityUtil.getCurrentMobile();
        return consumerApiAgent.getCurrConsumer(mobile).getResult();
    }

    /**
     * 判断投标金额是否大于最小投标金额
     * @param amount
     */
    private void validateMinAmount(BigDecimal amount) {
        if (amount.compareTo(configService.getMiniInvestmentAmount()) < 0) {
            throw new BusinessException(TransactionErrorCode.E_150109);
        }
    }

    /**
     * 判断用户账户余额是否足够
     * @param consumer
     * @param amount
     */
    private void validateBalance(ConsumerDTO consumer, BigDecimal amount) {
        BigDecimal balance = depositoryAgentApiAgent
                .getBalance(consumer.getUserNo()).getResult().getBalance();
        if (balance.compareTo(amount) < 0) {
            throw new BusinessException(TransactionErrorCode.E_150112);
        }
    }

    /**
     * 判断标的是否满标，标的状态为FULLY就表示满标
     * @param project
     */
    private void validateNotFull(Project project) {
        if ("FULLY".equalsIgnoreCase(project.getProjectStatus())) {
            throw new BusinessException(TransactionErrorCode.E_150114);
        }
    }

    /**
     * 判断投标金额是否超过剩余未投金额, 判断此次投标后的剩余未投金额是否满足最小投标金额
     * @param project
     * @param amount
     */
    private void validateRemainingAmount(Project project, BigDecimal amount) {
        BigDecimal remaining = getProjectRemainingAmount(project);
        if (amount.compareTo(remaining) > 0) {
            throw new BusinessException(TransactionErrorCode.E_150110);
        }
        // 如果剩余金额刚好为0，不需要判断剩余金额是否满足最小投标金额
        if (remaining.subtract(amount).compareTo(BigDecimal.ZERO) == 0){
            return;
        }
        if (remaining.subtract(amount).compareTo(configService.getMiniInvestmentAmount()) < 0) {
            throw new BusinessException(TransactionErrorCode.E_150111);
        }
    }

    private Tender saveTenderInfo(BigDecimal amount, ConsumerDTO currConsumer, ProjectInvestDTO projectInvestDTO, Project project){
        // 封装投标信息
        final Tender tender = new Tender();
        // 投资人投标金额( 投标冻结金额 )
        tender.setAmount(amount);
        // 投标人用户标识
        tender.setConsumerId(currConsumer.getId());
        tender.setConsumerUsername(currConsumer.getUsername());
        // 投标人用户编码
        tender.setUserNo(currConsumer.getUserNo());
        // 标的标识
        tender.setProjectId(projectInvestDTO.getId());
        // 标的编码
        tender.setProjectNo(project.getProjectNo());
        // 投标状态
        tender.setTenderStatus(TradingCode.FROZEN.getCode());
        // 创建时间
        tender.setCreateDate(LocalDateTime.now());
        // 请求流水号
        tender.setRequestNo(CodeNoUtil.getNo(CodePrefixCode.CODE_REQUEST_PREFIX));
        // 可用状态
        tender.setStatus(0);
        tender.setProjectName(project.getName());
        // 标的期限(单位:天)
        tender.setProjectPeriod(project.getPeriod());
        // 年化利率(投资人视图)
        tender.setProjectAnnualRate(project.getAnnualRate());
        // 保存到数据库
        tenderMapper.insert(tender);
        return tender;
    }

    private RestResponse<String> sendTenderInfoToDepository(ProjectInvestDTO projectInvestDTO, BigDecimal amount,
                                                            ConsumerDTO currConsumer, Project project, Tender tender){
        // 构造请求数据
        UserAutoPreTransactionRequest userAutoPreTransactionRequest = new UserAutoPreTransactionRequest();
        // 冻结金额
        userAutoPreTransactionRequest.setAmount(amount);
        // 预处理业务类型
        userAutoPreTransactionRequest.setBizType(PreprocessBusinessTypeCode.TENDER.getCode());
        // 标的号
        userAutoPreTransactionRequest.setProjectNo(project.getProjectNo());
        // 请求流水号
        userAutoPreTransactionRequest.setRequestNo(tender.getRequestNo());
        // 投资人用户编码
        userAutoPreTransactionRequest.setUserNo(currConsumer.getUserNo());
        // 设置 关联业务实体标识
        userAutoPreTransactionRequest.setId(tender.getId());
        // 远程调用存管代理服务
        RestResponse<String> response = depositoryAgentApiAgent.userAutoPreTransaction(userAutoPreTransactionRequest);
        if (!DepositoryReturnCode.RETURN_CODE_00000.getCode().equals(response.getResult())) {
            log.warn( String.format("投标失败 ! 标的ID为: %s, 存管代理服务返回的状态为: %s", projectInvestDTO.getId(), response.getResult()));
            throw new BusinessException(TransactionErrorCode.E_150113);
        }
        return response;
    }

    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public String loansApprovalStatus(Long id, String approveStatus, String commission) {
        // 获取需要的参数
        Project project = getById(id);
        QueryWrapper<Tender> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(Tender::getProjectId, id);
        List<Tender> tenderList = tenderMapper.selectList(queryWrapper);
        LoanRequest loanRequest = generateLoanRequest(project, tenderList, commission);
        // 放款
        callDepositoryAgentToConfirmLoan(loanRequest, project);
        // 响应成功, 更新投标信息为已放款
        updateTenderStatusAlreadyLoan(tenderList);
        // 调用存管代理服务，修改状态为还款中
        callDepositoryAgentUpdateTenderStatusToRepay(project, loanRequest);
        // 如果处理成功，就修改标的状态为还款中
        updateLocalTenderStatusToRepay(project);
        // 启动还款
        sendMsgToStartRepaymen(project, tenderList);
        return "审核成功";
    }

    /**
     * 第四阶段：启动还款
     * @param project
     * @param tenderList
     */
    private void sendMsgToStartRepaymen(Project project, List<Tender> tenderList) {
        // 封装调用还款服务请求对象的数据
        ProjectWithTendersDTO projectWithTendersDTO = new ProjectWithTendersDTO();
        // 封装标的信息
        projectWithTendersDTO.setProject(ProjectConverter.INSTANCE.toProjectDTO(project));
        // 封装投标信息
        projectWithTendersDTO.setTenders(TenderConverter.INSTANCE.toTenderDTOList(tenderList));
        // 封装投资人让利
        projectWithTendersDTO.setCommissionInvestorAnnualRate(configService.getCommissionInvestorAnnualRate());
        // 封装借款人让利
        projectWithTendersDTO.setCommissionBorrowerAnnualRate(configService.getCommissionBorrowerAnnualRate());
        // 调用还款服务, 启动还款(生成还款计划、应收明细)
        p2pTransactionProducer.updateProjectStatusAndStartRepayment(project,projectWithTendersDTO);
    }

    @Transactional(rollbackFor = BusinessException.class)
    @Override
    public Boolean updateProjectStatusAndStartRepayment(Project project) {
        project.setProjectStatus(ProjectCode.REPAYING.getCode());
        return updateById(project);
    }


    private void callDepositoryAgentToConfirmLoan(LoanRequest loanRequest, Project project) {
        // 请求存管代理服务
        final RestResponse<String> restResponse = depositoryAgentApiAgent.confirmLoan(loanRequest);
        if (!DepositoryReturnCode.RETURN_CODE_00000.getCode().equals(restResponse.getResult())) {
            // 失败抛出一个业务异常
            log.warn(String.format("审核满标放款失败 ! 标的ID为: %d, 存管代理服务返回的状态为: %s", project.getId(), restResponse.getResult()));
            throw new BusinessException(TransactionErrorCode.E_150113);
        }
    }

    /**
     * 将服务记录的标的信息修改为还款中
     * @param project
     */
    private void updateLocalTenderStatusToRepay(Project project) {
        project.setProjectStatus(ProjectCode.REPAYING.getCode());
        updateById(project);
    }

    /**
     * 将标的状态和银行同步
     * @param project
     * @param loanRequest
     */
    private void callDepositoryAgentUpdateTenderStatusToRepay(Project project, LoanRequest loanRequest) {
        ModifyProjectStatusDTO modifyProjectStatusDTO = new ModifyProjectStatusDTO();
        modifyProjectStatusDTO.setId(project.getId());
        modifyProjectStatusDTO.setProjectStatus(ProjectCode.REPAYING.getCode());
        modifyProjectStatusDTO.setRequestNo(loanRequest.getRequestNo());
        // 执行请求
        final RestResponse<String> modifyProjectProjectStatus = depositoryAgentApiAgent.modifyProjectStatus(modifyProjectStatusDTO);
        if (!DepositoryReturnCode.RETURN_CODE_00000.getCode().equals(modifyProjectProjectStatus.getResult())) {
            // 失败抛出一个业务异常
            log.warn(String.format("审核满标放款失败 ! 标的ID为: %d, 存管代理服务返回的状态为: %s", project.getId(), modifyProjectProjectStatus.getResult()));
            throw new BusinessException(TransactionErrorCode.E_150113);
        }
    }

    /**
     * 根据标的及投标信息生成放款明细
     */
    public LoanRequest generateLoanRequest(Project project, List<Tender> tenderList, String commission) {
        LoanRequest loanRequest = new LoanRequest();
        // 设置标的id
        loanRequest.setId(project.getId());
        // 设置平台佣金
        if (StringUtils.isNotBlank(commission)) {
            loanRequest.setCommission(new BigDecimal(commission));
        }
        // 设置标的编码
        loanRequest.setProjectNo(project.getProjectNo());
        // 设置请求流水号( 标的不没有需要生成新的 )

        loanRequest.setRequestNo(CodeNoUtil.getNo(CodePrefixCode.CODE_REQUEST_PREFIX));
        // 处理放款明细
        List<LoanDetailRequest> details = new ArrayList<>();
        tenderList.forEach(tender -> {
            final LoanDetailRequest loanDetailRequest = new LoanDetailRequest();
            // 设置放款金额
            loanDetailRequest.setAmount(tender.getAmount());
            // 设置预处理业务流水号
            loanDetailRequest.setPreRequestNo(tender.getRequestNo());
            details.add(loanDetailRequest);
        });
        // 设置放款明细
        loanRequest.setDetails(details);
        // 返回封装好的数据
        return loanRequest;
    }

    /**
     * 更新投标信息: 已放款
     *
     * @param tenderList
     */
    private void updateTenderStatusAlreadyLoan(List<Tender> tenderList) {
        tenderList.forEach(tender -> {
            // 设置状态为已放款
            tender.setTenderStatus(TradingCode.LOAN.getCode());
            // 更新数据库
            tenderMapper.updateById(tender);
        });
    }
    
    
}
