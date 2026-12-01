package cn.itcast.wanxinp2p.api.depository.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 与银行存管系统对接使用的签名请求数据
 */
@Data
@Schema(title = "与银行存管系统对接使用的签名请求数据")
public class GatewayRequest {

	@Schema(title = "请求的存管接口名")
	private String serviceName;

	@Schema(title = "平台编号，平台与存管系统签约时获取")
	private String platformNo;

	@Schema(title = "业务数据报文，json格式")
	private String reqData;

	@Schema(title = "对reqData参数的签名")
	private String signature;

	@Schema(title = "银行存管系统地址")
	private String depositoryUrl;
}
