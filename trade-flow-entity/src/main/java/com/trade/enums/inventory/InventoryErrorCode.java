package com.trade.enums.inventory;

public enum InventoryErrorCode {

    INVALID_REQUEST(40051),

    LOCATION_NOT_FOUND(40451),

    WAREHOUSE_DISABLED(40951),

    LOCATION_DISABLED(40952),

    STOCK_ALREADY_INITIALIZED(40953),

    INVENTORY_DATA_INVALID(50051);

    private final int code;

    InventoryErrorCode(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}