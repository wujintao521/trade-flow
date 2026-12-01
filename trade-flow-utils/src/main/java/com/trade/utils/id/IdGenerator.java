package com.trade.utils.id;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;

public final class IdGenerator {

    private final Snowflake snowflake;

    public IdGenerator(long workerId, long datacenterId) {

        if (workerId < 0 || workerId > 31 || datacenterId < 0 || datacenterId > 31) {
            throw new IllegalArgumentException("ID 节点编号必须在 0～31 范围内");
        }

        this.snowflake = IdUtil.getSnowflake(workerId, datacenterId);
    }

    public long nextId() {

        long id = snowflake.nextId();

        if (id <= 0) {
            throw new IllegalStateException("生成的 ID 必须为正整数");
        }

        return id;
    }
}