package com.trade.dao.inventory;

import org.apache.ibatis.annotations.Param;

public interface InvFlowMapper {

    int insertInitialization(@Param("id") Long id, @Param("stockId") Long stockId, @Param("businessNo") String businessNo, @Param("stockQuantity") Integer stockQuantity, @Param("operatorId") Long operatorId);
}