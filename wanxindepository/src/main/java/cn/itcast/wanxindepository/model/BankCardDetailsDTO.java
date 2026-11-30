package cn.itcast.wanxindepository.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 银行卡明细
 * </p>
 *
 */
@Data
@Schema(name = "BankCardDetailsDTO", description = "银行卡明细")
public class BankCardDetailsDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	@Schema(description = "主键")
	private Long id;

	@Schema(description = "银行卡ID")
	private Long bankCardId;

	@Schema(description = "账户变动类型")
	private Integer changeType;

	@Schema(description = "变动金额")
	private BigDecimal money;

	@Schema(description = "当前余额")
	private BigDecimal balance;

	@Schema(description = "账户变动时间")
	private LocalDateTime createDate;


}
