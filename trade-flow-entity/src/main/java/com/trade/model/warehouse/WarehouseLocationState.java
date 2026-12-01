package com.trade.model.warehouse;

import com.trade.enums.warehouse.WarehouseLocationType;
import com.trade.enums.warehouse.WarehouseType;

public record WarehouseLocationState(Long locationId, Long warehouseId, String locationCode, WarehouseLocationType locationType, Integer locationStatus, WarehouseType warehouseType, Integer warehouseStatus) {
}