package cn.itcast.wanxinp2p.search.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(prefix = "swagger", value = {"enable"}, havingValue = "true")
public class SwaggerConfiguration {

	@Bean
	public OpenAPI openAPI() {
		return new OpenAPI().info(new Info()
				.title("检索服务API文档")
				.description("包含检索服务api")
				.contact(new Contact().name(""))
				.version("1.0.0"));
	}

}
