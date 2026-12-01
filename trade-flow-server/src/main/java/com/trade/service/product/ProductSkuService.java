package com.trade.service.product;

import com.trade.model.product.ProductSkuSnapshot;
import com.trade.request.product.SkuBatchQueryRequest;
import com.trade.response.product.SkuBatchQueryResponse;
import com.trade.response.product.SkuDetailResponse;

import java.util.List;

public interface ProductSkuService {

    SkuDetailResponse getDetail(Long storeId, Long skuId);

    SkuBatchQueryResponse batchQuery(SkuBatchQueryRequest request);

    List<ProductSkuSnapshot> getOnSaleSkus(Long storeId, List<Long> skuIds);

    void validateStockableSku(Long skuId);
}