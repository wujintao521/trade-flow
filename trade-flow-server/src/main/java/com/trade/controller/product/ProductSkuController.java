package com.trade.controller.product;

import com.trade.common.response.ApiResponse;
import com.trade.request.product.SkuBatchQueryRequest;
import com.trade.response.product.SkuBatchQueryResponse;
import com.trade.response.product.SkuDetailResponse;
import com.trade.service.product.ProductSkuService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

@RestController
@RequestMapping("/api/products/skus")
public class ProductSkuController {

    private final ProductSkuService productSkuService;

    public ProductSkuController(ProductSkuService productSkuService) {
        this.productSkuService = Objects.requireNonNull(productSkuService, "productSkuService");
    }

    @GetMapping("/{skuId}")
    public ResponseEntity<ApiResponse<SkuDetailResponse>> getDetail(@RequestParam("storeId") Long storeId, @PathVariable("skuId") Long skuId) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(ApiResponse.success(productSkuService.getDetail(storeId, skuId)));
    }

    @PostMapping("/batch-query")
    public ResponseEntity<ApiResponse<SkuBatchQueryResponse>> batchQuery(@RequestBody SkuBatchQueryRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(ApiResponse.success(productSkuService.batchQuery(request)));
    }
}