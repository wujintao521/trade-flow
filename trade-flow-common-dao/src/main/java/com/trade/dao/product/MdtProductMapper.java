package com.trade.dao.product;

import com.trade.model.product.ProductSkuSnapshot;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface MdtProductMapper {

    Long selectAvailableStoreId(@Param("storeId") Long storeId);

    ProductSkuSnapshot selectOnSaleById(@Param("storeId") Long storeId, @Param("skuId") Long skuId);

    List<ProductSkuSnapshot> selectOnSaleByIds(@Param("storeId") Long storeId, @Param("skuIds") List<Long> skuIds);

    Long selectStockableSkuIdForShare(@Param("skuId") Long skuId);
}