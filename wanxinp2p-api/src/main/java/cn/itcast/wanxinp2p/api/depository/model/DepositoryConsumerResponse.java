package cn.itcast.wanxinp2p.api.depository.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <P>
 * 开户返回参数信息
 * </p>
 */
@Data
@Schema
public class DepositoryConsumerResponse extends DepositoryBaseResponse {

	@Schema(title = "银行代码")
	private String bankCode;

	@Schema(title = "银行名称")
	private String bankName;
}
