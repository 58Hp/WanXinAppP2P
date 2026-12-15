package cn.itcast.wanxinp2p.repayment;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication(scanBasePackages = "cn.itcast.wanxinp2p.repayment")
@EnableDiscoveryClient
@EnableTransactionManagement
@EnableFeignClients(basePackages = "cn.itcast.wanxinp2p.repayment")
public class RepaymentApplication {

	public static void main(String[] args) {
		SpringApplication.run(RepaymentApplication.class, args);
	}

}
