package com.trade.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "trade.id")
public record IdGeneratorProperties(Long workerId, Long datacenterId) {

    public IdGeneratorProperties {

        if (workerId == null || workerId < 0 || workerId > 31) {
            throw new IllegalArgumentException("请配置 trade.id.worker-id，范围为 0～31");
        }

        if (datacenterId == null || datacenterId < 0 || datacenterId > 31) {
            throw new IllegalArgumentException("请配置 trade.id.datacenter-id，范围为 0～31");
        }
    }
}