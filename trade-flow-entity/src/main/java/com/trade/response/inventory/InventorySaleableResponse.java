package com.trade.response.inventory;

public record InventorySaleableResponse(Long storeId, Long skuId, Long saleableQuantity) {
}