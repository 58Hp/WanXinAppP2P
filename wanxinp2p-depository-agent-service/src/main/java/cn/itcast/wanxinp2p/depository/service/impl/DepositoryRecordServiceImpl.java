package cn.itcast.wanxinp2p.depository.service.impl;

import cn.itcast.wanxinp2p.api.consumer.model.ConsumerRequest;
import cn.itcast.wanxinp2p.api.depository.model.*;
import cn.itcast.wanxinp2p.api.repayment.model.RepaymentRequest;
import cn.itcast.wanxinp2p.api.transaction.model.ProjectDTO;
import cn.itcast.wanxinp2p.common.cache.Cache;
import cn.itcast.wanxinp2p.common.domain.BusinessException;
import cn.itcast.wanxinp2p.common.domain.PreprocessBusinessTypeCode;
import cn.itcast.wanxinp2p.common.domain.StatusCode;
import cn.itcast.wanxinp2p.common.util.EncryptUtil;
import cn.itcast.wanxinp2p.common.util.RSAUtil;
import cn.itcast.wanxinp2p.depository.agent.DepositoryApiAgent;
import cn.itcast.wanxinp2p.depository.common.constant.CommonConstant;
import cn.itcast.wanxinp2p.depository.common.constant.DepositoryErrorCode;
import cn.itcast.wanxinp2p.depository.common.constant.DepositoryRequestTypeCode;
import cn.itcast.wanxinp2p.depository.config.ConfigService;
import cn.itcast.wanxinp2p.depository.converter.DepositoryConverter;
import cn.itcast.wanxinp2p.depository.entity.DepositoryRecord;
import cn.itcast.wanxinp2p.depository.mapper.DepositoryRecordMapper;
import cn.itcast.wanxinp2p.depository.service.DepositoryRecordService;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class DepositoryRecordServiceImpl extends ServiceImpl<DepositoryRecordMapper, DepositoryRecord> implements DepositoryRecordService {

    @Autowired
    private ConfigService configService;

    @Autowired
    private DepositoryApiAgent depositoryApiAgent;

    @Autowired
    private Cache cache;

    @Override
    public GatewayRequest createConsumer(ConsumerRequest consumerRequest) {

        //1.保存交易记录
        saveDepositoryRecord(consumerRequest);

        //2.签名数据并返回
        String reqData = JSON.toJSONString(consumerRequest);
        String sign = RSAUtil.sign(reqData, configService.getP2pPrivateKey(), "utf-8");
        GatewayRequest gatewayRequest = new GatewayRequest();
        gatewayRequest.setServiceName("PERSONAL_REGISTER");
        gatewayRequest.setPlatformNo(configService.getP2pCode());
        gatewayRequest.setReqData(EncryptUtil.encodeURL(EncryptUtil.encodeUTF8StringBase64(reqData)));
        gatewayRequest.setSignature(EncryptUtil.encodeURL(sign));
        gatewayRequest.setDepositoryUrl(configService.getDepositoryUrl() + "/gateway");
        return gatewayRequest;

    }

    @Override
    public Boolean modifyRequestStatus(String requestNo, Integer requestsStatus) {
        return update(Wrappers.<DepositoryRecord>lambdaUpdate()
                .eq(DepositoryRecord::getRequestNo, requestNo)
                .set(DepositoryRecord::getRequestStatus, requestsStatus)
                .set(DepositoryRecord::getConfirmDate, LocalDateTime.now()));
    }

    private void saveDepositoryRecord(ConsumerRequest consumerRequest) {
        DepositoryRecord depositoryRecord = new DepositoryRecord();
        depositoryRecord.setRequestNo(consumerRequest.getRequestNo());
        depositoryRecord.setRequestType(DepositoryRequestTypeCode.CONSUMER_CREATE.getCode());
        depositoryRecord.setObjectType("Consumer");
        depositoryRecord.setObjectId(consumerRequest.getId());
        depositoryRecord.setCreateDate(LocalDateTime.now());
        depositoryRecord.setRequestStatus(StatusCode.STATUS_OUT.getCode());
        save(depositoryRecord);
    }

    @Override
    public DepositoryResponseDTO<? extends DepositoryBaseResponse> createProject(ProjectDTO projectDTO) {
        DepositoryRecord depositoryRecord = new DepositoryRecord(projectDTO.getRequestNo(),
                DepositoryRequestTypeCode.CREATE.getCode(), "Project", projectDTO.getId());

        // 1. 幂等性实现保存交易信息
        DepositoryResponseDTO<DepositoryBaseResponse> responseDTO = handleIdempotent(depositoryRecord);
        if (responseDTO != null) {
            return responseDTO;
        }
        // 根据requestNo获取交易记录
        depositoryRecord = getOne(new QueryWrapper<DepositoryRecord>().lambda()
                .eq(DepositoryRecord::getRequestNo, projectDTO.getRequestNo()));

        //2. 签名数据
        // ProjectDTO 转换为 ProjectRequestDataDTO
        ProjectRequestDataDTO projectRequestDataDTO = DepositoryConverter.INSTANCE
                .convertProjectDTOToProjectRequestDataDTO(projectDTO, depositoryRecord.getRequestNo());
        //转换为JSON
        String jsonString = JSON.toJSONString(projectRequestDataDTO);
        //3. 往银行存管系统发送数据(标的信息),根据结果修改状态并返回结果
        // 怎么发  OKHttpClient  发送Http请求
        return sendHttpGet("CREATE_PROJECT", jsonString, depositoryRecord);
    }

    /**
     * 保存交易记录
     */
    private DepositoryRecord saveDepositoryRecord(String requestNo, String requestType, String objectType, Long objectId) {
        DepositoryRecord depositoryRecord = new DepositoryRecord();
        // 设置请求流水号
        depositoryRecord.setRequestNo(requestNo);
        // 设置请求类型
        depositoryRecord.setRequestType(requestType);
        // 设置关联业务实体类型
        depositoryRecord.setObjectType(objectType);
        // 设置关联业务实体标识
        depositoryRecord.setObjectId(objectId);
        // 设置请求时间
        depositoryRecord.setCreateDate(LocalDateTime.now());
        // 设置数据同步状态
        depositoryRecord.setRequestStatus(StatusCode.STATUS_OUT.getCode());
        // 保存数据
        save(depositoryRecord);
        return depositoryRecord;
    }

    private DepositoryResponseDTO<? extends DepositoryBaseResponse> sendHttpGet(String serviceName, String jsonString,
                                                                      DepositoryRecord depositoryRecord) {
        // 银行存管系统接收的4大参数: serviceName, platformNo, reqData, signature
        //base64编码
        String reqData = EncryptUtil.encodeUTF8StringBase64(jsonString);
        String signature = RSAUtil.sign(jsonString, configService.getP2pPrivateKey(), CommonConstant.INPUT_CHARSET);
        // signature会在okHttp拦截器(SignatureInterceptor)中处理
        // 平台编号
        String platformNo = configService.getP2pCode();
        // redData签名
        // 发送请求, 获取结果, 如果检验签名失败, 拦截器会在结果中放入: "signature", "false"
        DepositoryResponseDTO<? extends DepositoryBaseResponse> depositoryResponse =
                mapServiceNameCallApi(serviceName, platformNo, signature, reqData);
        depositoryRecord.setResponseData(JSON.toJSONString(depositoryResponse));
        // 响应后, 根据结果更新数据库( 进行签名判断 )
        // 判断签名(signature)是为 false, 如果是说明验签失败!
        if (!"false".equals(depositoryResponse.getSignature())) {
            // 成功 - 设置数据同步状态
            depositoryRecord.setRequestStatus(StatusCode.STATUS_IN.getCode());
            // 设置消息确认时间
            depositoryRecord.setConfirmDate(LocalDateTime.now());
            // 更新数据库
            updateById(depositoryRecord);
        } else {
            // 失败 - 设置数据同步状态
            depositoryRecord.setRequestStatus(StatusCode.STATUS_FAIL.getCode());
            // 设置消息确认时间
            depositoryRecord.setConfirmDate(LocalDateTime.now());
            // 更新数据库
            updateById(depositoryRecord);
            // 抛业务异常
            throw new BusinessException(DepositoryErrorCode.E_160101);
        }
        return depositoryResponse;
    }

    private DepositoryResponseDTO<? extends DepositoryBaseResponse> mapServiceNameCallApi(String serviceName, String platformNo, String signature, String reqData){
        DepositoryResponseDTO<? extends DepositoryBaseResponse> depositoryResponse = new DepositoryResponseDTO<>();
        switch (serviceName){
            case "CREATE_PROJECT":
                depositoryResponse = depositoryApiAgent.createProject(serviceName, platformNo, signature, reqData);
                break;
            case "USER_AUTO_PRE_TRANSACTION":
                depositoryResponse = depositoryApiAgent.authorizeAutoPreTransaction(serviceName, platformNo, signature, reqData);
                break;
            case "CONFIRM_LOAN":
                depositoryResponse = depositoryApiAgent.confirmLoan(serviceName, platformNo, signature, reqData);
                break;
            case "MODIFY_PROJECT":
                depositoryResponse = depositoryApiAgent.modifyProject(serviceName, platformNo, signature, reqData);
                break;
            case "CONFIRM_REPAYMENT":
                depositoryResponse = depositoryApiAgent.confirmRepayment(serviceName, platformNo, signature, reqData);
            default:
                return depositoryResponse;
        }
        return depositoryResponse;
    }

    /**
     * 实现幂等性
     *
     * @param depositoryRecord
     * @return
     */
    private DepositoryResponseDTO<DepositoryBaseResponse> handleIdempotent(DepositoryRecord depositoryRecord) {
        //根据requestNo查询交易记录
        String requestNo = depositoryRecord.getRequestNo();
        DepositoryRecord existingDepositoryRecord =
                getOne(new QueryWrapper<DepositoryRecord>().lambda().eq(DepositoryRecord::getRequestNo, requestNo));
        // 1.交易记录不存在则新增交易记录
        if (existingDepositoryRecord == null) {
            //保存交易记录
            save(depositoryRecord);
            return null;
        }
        // 2.交易记录存在并且数据状态为未同步，则利用redis原子性自增，来争夺请求执行权
        if (StatusCode.STATUS_OUT.getCode() == existingDepositoryRecord.getRequestStatus()) {
            //如果requestNo不存在则返回1,如果已经存在,则会返回（requestNo已存在个数+1）
            Long count = cache.incrBy(requestNo, 1L);
            if (count == 1) {
                cache.expire(requestNo, 5); //设置requestNo有效期5秒
                return null;
            }
            // 若count大于1，说明已有线程在执行该操作，直接返回“正在处理”
            if (count > 1) {
                throw new BusinessException(DepositoryErrorCode.E_160103);
            }
        }

        // 3.交易记录存在并且数据状态为已同步，直接返回处理结果
        return JSON.parseObject(existingDepositoryRecord.getResponseData(), new TypeReference<>(){});

    }

    /**
     * 远程调用存管系统获取用户余额信息
     *
     * @param userNo 用户编码
     * @return
     */
    public BalanceDetailsDTO getBalanceFromDepository(String userNo) {
        return depositoryApiAgent.getBalanceFromDepository(userNo);
    }

    @Override
    public DepositoryResponseDTO<? extends DepositoryBaseResponse> userAutoPreTransaction(UserAutoPreTransactionRequest userAutoPreTransactionRequest) {
        String requestNo = userAutoPreTransactionRequest.getRequestNo();
        DepositoryRecord depositoryRecord = new DepositoryRecord(requestNo, userAutoPreTransactionRequest.getBizType(),
                "UserAutoPreTransactionRequest", userAutoPreTransactionRequest.getId());
        // 幂等性实现
        DepositoryResponseDTO<DepositoryBaseResponse> responseDTO = handleIdempotent(depositoryRecord);
        if (responseDTO != null) {
            return responseDTO;
        }
        // 根据requestNo获取交易记录
        depositoryRecord = getOne(new QueryWrapper<DepositoryRecord>().lambda().eq(DepositoryRecord::getRequestNo, requestNo));
        // userAutoPreTransactionRequest 转为 json 用于数据签名
        final String jsonString = JSON.toJSONString(userAutoPreTransactionRequest);
        // 向银行存管系统发送请求
        return sendHttpGet("USER_AUTO_PRE_TRANSACTION", jsonString, depositoryRecord);
    }

    @Override
    public DepositoryResponseDTO<? extends DepositoryBaseResponse> confirmLoan(LoanRequest loanRequest) {
        String requestNo = loanRequest.getRequestNo();
        DepositoryRecord depositoryRecord = new DepositoryRecord(requestNo, DepositoryRequestTypeCode.FULL_LOAN.getCode(),
                "LoanRequest", loanRequest.getId());
        // 幂等性实现
        DepositoryResponseDTO<DepositoryBaseResponse> responseDTO = handleIdempotent(depositoryRecord);
        if (responseDTO != null) {
            return responseDTO;
        }
        // 根据requestNo获取交易记录
        depositoryRecord = getOne(new QueryWrapper<DepositoryRecord>().lambda().eq(DepositoryRecord::getRequestNo, requestNo));
        // loanRequest 转为 json 用于数据签名
        final String jsonString = JSON.toJSONString(loanRequest);
        // 封装通用方法, 请求银行存管系统
        return sendHttpGet("CONFIRM_LOAN", jsonString, depositoryRecord);
    }

    @Override
    public DepositoryResponseDTO<? extends DepositoryBaseResponse> modifyProjectStatus(ModifyProjectStatusDTO modifyProjectStatusDTO) {
        String requestNo = modifyProjectStatusDTO.getRequestNo();
        DepositoryRecord depositoryRecord = new DepositoryRecord(requestNo, DepositoryRequestTypeCode.MODIFY_STATUS.getCode(),
                "Project", modifyProjectStatusDTO.getId());
        // 幂等性实现
        DepositoryResponseDTO<DepositoryBaseResponse> responseDTO = handleIdempotent(depositoryRecord);
        if (responseDTO != null) {
            return responseDTO;
        }
        // 根据requestNo获取交易记录
        depositoryRecord = getOne(new QueryWrapper<DepositoryRecord>().lambda().eq(DepositoryRecord::getRequestNo, requestNo));
        // loanRequest 转为 json 进行数据签名
        final String jsonString = JSON.toJSONString(modifyProjectStatusDTO);
        // 封装通用方法, 请求银行存管系统
        return sendHttpGet("MODIFY_PROJECT", jsonString, depositoryRecord);
    }

    @Override
    public DepositoryResponseDTO<? extends DepositoryBaseResponse> confirmRepayment(RepaymentRequest repaymentRequest) {
        String requestNo = repaymentRequest.getRequestNo();
        try {
            //构造交易记录
            DepositoryRecord depositoryRecord = new DepositoryRecord(repaymentRequest.getRequestNo(),
                    PreprocessBusinessTypeCode.REPAYMENT.getCode(), "Repayment", repaymentRequest.getId());
            // 分布式事务幂等性实现
            DepositoryResponseDTO<DepositoryBaseResponse> responseDTO = handleIdempotent(depositoryRecord);
            if (responseDTO != null) {
                return responseDTO;
            }
            // 获取最新交易记录
            depositoryRecord = getOne(new QueryWrapper<DepositoryRecord>().lambda().eq(DepositoryRecord::getRequestNo, requestNo));
            final String jsonString = JSON.toJSONString(repaymentRequest);
            // 封装通用方法, 请求银行存管系统
            return sendHttpGet("CONFIRM_REPAYMENT", jsonString, depositoryRecord);
        } catch (Exception e) {
            throw new BusinessException(DepositoryErrorCode.E_160101);
        }
    }
}
