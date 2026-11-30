package cn.itcast.wanxindepository.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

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
	 * 获取银行存管系统公钥
	 * @return
	 */
	public String getDepositoryPublicKey() {
		return environment.getProperty("depository.publicKey");
	}

	/**
	 * 获取银行存管系统私钥
	 * @return
	 */
	public String getDepositoryPrivateKey() {
		return environment.getProperty("depository.privateKey");
	}

	/**
	 * 获取P2P平台公钥
	 * @return
	 */
	public String getP2PPublicKey(String platformNo) {
		return environment.getProperty("client-info.clients[" + platformNo + "].publicKey");
	}

	/**
	 * 获取P2P平台公钥
	 * @return
	 */
	public String getP2PNotifyUrl(String platformNo) {
		return environment.getProperty("client-info.clients[" + platformNo + "].notifyUrl");
	}

}
