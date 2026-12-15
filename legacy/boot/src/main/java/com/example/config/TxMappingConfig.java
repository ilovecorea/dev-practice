package com.example.config;

import org.springframework.beans.factory.config.PropertiesFactoryBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

/** context-common.xml 의 txMapping 빈을 옮긴 설정 */
@Configuration
public class TxMappingConfig {

    @Bean
    public PropertiesFactoryBean txMapping() {
        PropertiesFactoryBean bean = new PropertiesFactoryBean();
        bean.setLocation(new ClassPathResource("config/tx-mapping.properties"));
        return bean;
    }
}
