package com.yyt.rehab.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI rehabOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("HealthVcan 康复信息平台 API")
                .version("V5.0")
                .description("上海宏康医院专业康复系统 - 接口文档")
                .contact(new Contact().name("南京医养通软件有限公司")));
    }
}
