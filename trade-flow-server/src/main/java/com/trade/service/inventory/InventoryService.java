package com.trade.service.inventory;

import com.trade.request.inventory.InventoryInitializeRequest;
import com.trade.response.inventory.InventorySaleableResponse;
import com.trade.response.inventory.InventoryStockResponse;

public interface InventoryService {

    InventoryStockResponse initialize(InventoryInitializeRequest request);

    InventorySaleableResponse getSaleable(Long storeId, Long skuId);
}