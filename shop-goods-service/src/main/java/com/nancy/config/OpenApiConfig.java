package com.nancy.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI shopOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Shop 商品服务 API")
                        .description("品牌管理 / 分类管理 / 规格管理 / 模板管理")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("nancy")));
    }
}
