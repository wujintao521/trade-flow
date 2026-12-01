package com.trade.config;

import com.trade.utils.id.IdGenerator;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(IdGeneratorProperties.class)
public class IdGeneratorConfiguration {

    @Bean
    public IdGenerator idGenerator(IdGeneratorProperties properties) {
        return new IdGenerator(properties.workerId(), properties.datacenterId());
    }
}