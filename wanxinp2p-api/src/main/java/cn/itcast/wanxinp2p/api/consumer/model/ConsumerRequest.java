package cn.itcast.wanxinp2p.api.consumer.model;

import cn.itcast.wanxinp2p.common.annotation.Sensitive;
import cn.itcast.wanxinp2p.common.constant.SensitiveType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(title = "平台c端用户开户信息")
public class ConsumerRequest {

    @Schema(title = "id")
	private Long id;

    @Schema(title = "用户名")
	private String username;

    @Schema(title = "真实姓名")
	private String fullname;

    @Schema(title = "身份证号")
    @Sensitive(SensitiveType.ID_CARD)
	private String idNumber;

    @Schema(title = "银行编码")
	private String bankCode;

    @Schema(title = "银行卡号")
	private String cardNumber;

    @Schema(title = "手机号")
	private String mobile;

    @Schema(title = "角色")
	private String role;

    @Schema(title = "请求流水号")
	private String requestNo;

    @Schema(title = "用户编号")
	private String userNo;

    @Schema(title = "页面回跳 URL")
	private String callbackUrl;

}
