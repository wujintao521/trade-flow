package com.trade.model.product;

import com.trade.enums.product.SkuSaleStatus;

import java.math.BigDecimal;

/**
 * 门店商品查询结果，由主数据、价格和上下架状态联合查询得到。
 */
public record ProductSkuSnapshot(Long storeId, Long skuId, Long spuId, String productCode, String productName, String skuCode, String skuName, BigDecimal salePrice, String currency, Long priceVersion, SkuSaleStatus saleStatus) {
}