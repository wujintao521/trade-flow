package com.trade.response.inventory;

import com.trade.enums.warehouse.WarehouseLocationType;

public record InventoryStockResponse(Long stockId, Long warehouseId, Long locationId, String locationCode, WarehouseLocationType locationType, Long skuId, Integer stockQuantity, Integer lockedQuantity, Integer availableQuantity) {
}