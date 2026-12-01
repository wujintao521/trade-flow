package com.trade.enums.product;

/**
 * 商品业务错误码
 * */
public enum ProductErrorCode {

    INVALID_SKU_ID(40011),

    INVALID_BATCH_QUERY(40012),

    INVALID_STORE_ID(40013),

    SKU_NOT_FOUND(40411),

    STORE_UNAVAILABLE(40412),

    PRODUCT_DATA_INVALID(50011);

    private final int code;

    ProductErrorCode(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}