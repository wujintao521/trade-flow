package com.trade.controller.inventory;

import com.trade.common.response.ApiResponse;
import com.trade.request.inventory.InventoryInitializeRequest;
import com.trade.response.inventory.InventorySaleableResponse;
import com.trade.response.inventory.InventoryStockResponse;
import com.trade.service.inventory.InventoryService;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    /**
     * 初始化库存
     * */
    @PostMapping("/stocks")
    public ResponseEntity<ApiResponse<InventoryStockResponse>> initialize(@RequestBody InventoryInitializeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore()).body(ApiResponse.success(inventoryService.initialize(request)));
    }

    /**
     * 查询总库存
     * */
    @GetMapping("/saleable")
    public ResponseEntity<ApiResponse<InventorySaleableResponse>> getSaleable(@RequestParam("storeId") Long storeId, @RequestParam("skuId") Long skuId) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(ApiResponse.success(inventoryService.getSaleable(storeId, skuId)));
    }
}