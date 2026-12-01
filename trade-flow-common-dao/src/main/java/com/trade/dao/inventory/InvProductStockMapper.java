package com.trade.dao.inventory;

import org.apache.ibatis.annotations.Param;

public interface InvProductStockMapper {

    int insertInitialStock(@Param("id") Long id, @Param("locationId") Long locationId, @Param("skuId") Long skuId, @Param("stockQuantity") Integer stockQuantity, @Param("operatorId") Long operatorId);

    Long selectIdForShare(@Param("locationId") Long locationId, @Param("skuId") Long skuId);

    Long selectSaleableQuantity(@Param("storeId") Long storeId, @Param("skuId") Long skuId);
}