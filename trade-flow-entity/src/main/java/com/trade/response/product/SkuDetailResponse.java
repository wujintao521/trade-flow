package com.trade.response.product;



import com.trade.enums.product.SkuSaleStatus;

import java.math.BigDecimal;

/**
 * 商品详情接口响应。
 */
public record SkuDetailResponse(Long storeId, Long skuId, Long spuId, String productCode, String productName, String skuCode, String skuName, BigDecimal salePrice, String currency, Long priceVersion, SkuSaleStatus saleStatus) {
}