package com.trade.request.inventory;

public record InventoryInitializeRequest(Long locationId, Long skuId, Integer stockQuantity) {
}