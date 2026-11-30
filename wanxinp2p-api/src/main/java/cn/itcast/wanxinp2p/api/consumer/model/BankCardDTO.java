package cn.itcast.wanxinp2p.api.consumer.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(title = "银行卡信息")
public class BankCardDTO {

	@Schema(title = "标识")
	private Long id;

	@Schema(title = "用户标识")
	private Long consumerId;

	@Schema(title = "用户实名")
	private String fullName;

	@Schema(title = "银行编码")
	private String bankCode;

	@Schema(title = "银行名称")
	private String bankName;

	@Schema(title = "银行卡号")
	private String cardNumber;

	@Schema(title = "银行预留手机号")
	private String mobile;

	@Schema(title = "可用状态")
	private Integer status;

}
