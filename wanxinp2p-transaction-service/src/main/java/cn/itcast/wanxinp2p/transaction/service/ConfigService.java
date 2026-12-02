package cn.itcast.wanxinp2p.transaction.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * <P>
 * 本类用于获取配置文件中的配置, 封装成service方便调用
 * </p>
 */
@Service
public class ConfigService {

	@Autowired
	private Environment environment;

	/**
	 * 获取流标时间, 单位天
	 */
	public Integer getMiscarryDays() {
		return environment.getProperty("miscarry.days", Integer.class, 15);
	}

	/**
	 * 借款人给平台的利率 ( 借款人让利 )
	 */
	public BigDecimal getCommissionBorrowerAnnualRate() {
		return environment.getProperty("commission.borrower.annual.rate", BigDecimal.class);
	}

	/**
	 * 投资人让出利率 ( 投资人让利 )
	 */
	public BigDecimal getCommissionInvestorAnnualRate() {
		return environment.getProperty("commission.investor.annual.rate", BigDecimal.class);
	}

	/**
	 * 年化利率(平台佣金，利差)
	 *
	 * @return
	 */
	public BigDecimal getCommissionAnnualRate() {
		return getCommissionBorrowerAnnualRate().add(getCommissionInvestorAnnualRate());
	}

	/**
	 * 年化利率(借款人视图)
	 *
	 * @return
	 */
	public BigDecimal getBorrowerAnnualRate() {
		return environment.getProperty("borrower.annual.rate", BigDecimal.class);
	}

	/**
	 * 年化利率(投资人视图) = 借款人利率 - ( 平台佣金 = 借款人佣金  +  投资人佣金 )
	 *
	 * @return
	 */
	public BigDecimal getAnnualRate() {
		return getBorrowerAnnualRate().subtract(getCommissionAnnualRate());
	}

	/**
	 * 最小投标金额
	 *
	 * @return
	 */
	public BigDecimal getMiniInvestmentAmount() {
		// 如果配置文件中没有获取到, 这里使用默认值: 100.0, 有则使用配置文件中的
		return environment.getProperty("mini.investment.amount", BigDecimal.class, new BigDecimal("100.0"));
	}
}
