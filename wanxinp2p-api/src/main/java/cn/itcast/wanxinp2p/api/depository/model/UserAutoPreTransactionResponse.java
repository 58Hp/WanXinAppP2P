package cn.itcast.wanxinp2p.api.depository.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * <P>
 *  预授权处理返回信息
 * </p>
 */
@Data
@Schema(description = "预授权处理返回信息")
public class UserAutoPreTransactionResponse extends DepositoryBaseResponse{

	@Schema(description = "交易状态")
	private String status;

	@Schema(description = "预处理业务类型")
	private String bizType;
}
