package com.trade.service.inventory.impl;

import com.trade.common.exception.BusinessException;
import com.trade.dao.inventory.InvFlowMapper;
import com.trade.dao.inventory.InvProductStockMapper;
import com.trade.dao.warehouse.MdtWarehouseLocationMapper;
import com.trade.enums.inventory.InventoryErrorCode;
import com.trade.model.warehouse.WarehouseLocationState;
import com.trade.request.inventory.InventoryInitializeRequest;
import com.trade.response.inventory.InventorySaleableResponse;
import com.trade.response.inventory.InventoryStockResponse;
import com.trade.service.inventory.InventoryService;
import com.trade.service.product.ProductSkuService;
import com.trade.service.security.CurrentUserService;
import com.trade.utils.id.IdGenerator;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryServiceImpl implements InventoryService {

    private final MdtWarehouseLocationMapper locationMapper;

    private final InvProductStockMapper stockMapper;

    private final InvFlowMapper flowMapper;

    private final ProductSkuService productSkuService;

    private final CurrentUserService currentUserService;

    private final IdGenerator idGenerator;

    public InventoryServiceImpl(MdtWarehouseLocationMapper locationMapper, InvProductStockMapper stockMapper, InvFlowMapper flowMapper, ProductSkuService productSkuService, CurrentUserService currentUserService, IdGenerator idGenerator) {
        this.locationMapper = locationMapper;
        this.stockMapper = stockMapper;
        this.flowMapper = flowMapper;
        this.productSkuService = productSkuService;
        this.currentUserService = currentUserService;
        this.idGenerator = idGenerator;
    }

    @Override
    @Transactional
    public InventoryStockResponse initialize(InventoryInitializeRequest request) {

        if (request == null || request.locationId() == null || request.locationId() <= 0 || request.skuId() == null || request.skuId() <= 0) {
            throw error(InventoryErrorCode.INVALID_REQUEST, "库位 ID 和 SKU ID 必须为正整数");
        }

        if (request.stockQuantity() == null || request.stockQuantity() < 0) {
            throw error(InventoryErrorCode.INVALID_REQUEST, "库存数量必须是非负整数");
        }

        Long operatorId = currentUserService.getRequiredUserId();

        WarehouseLocationState location = locationMapper.selectForShareById(request.locationId());

        validateLocation(location);

        // 加入本次事务，检查并锁定 SKU 和父 SPU；初始化不要求门店已经上架。
        productSkuService.validateStockableSku(request.skuId());

        Long stockId = idGenerator.nextId();
        Long flowId = idGenerator.nextId();

        try {
            int inserted = stockMapper.insertInitialStock(stockId, request.locationId(), request.skuId(), request.stockQuantity(), operatorId);

            if (inserted != 1) {
                throw new IllegalStateException("初始化库存失败");
            }
        } catch (DuplicateKeyException exception) {

            Long existingId = stockMapper.selectIdForShare(request.locationId(), request.skuId());

            if (existingId != null) {
                throw error(InventoryErrorCode.STOCK_ALREADY_INITIALIZED, "该库位下的 SKU 已初始化");
            }

            throw new IllegalStateException("库存主键重复，请检查 ID 节点配置", exception);
        }

        int insertedFlows = flowMapper.insertInitialization(flowId, stockId, "INIT:" + stockId, request.stockQuantity(), operatorId);

        if (insertedFlows != 1) {
            throw new IllegalStateException("记录初始化库存流水失败");
        }

        return new InventoryStockResponse(stockId, location.warehouseId(), location.locationId(), location.locationCode(), location.locationType(), request.skuId(), request.stockQuantity(), 0, request.stockQuantity());
    }

    @Override
    @Transactional(readOnly = true)
    public InventorySaleableResponse getSaleable(Long storeId, Long skuId) {

        // 检查门店、SPU、SKU、当前门店价格和上架状态。
        productSkuService.getDetail(storeId, skuId);

        Long quantity = stockMapper.selectSaleableQuantity(storeId, skuId);

        if (quantity == null || quantity < 0) {
            throw error(InventoryErrorCode.INVENTORY_DATA_INVALID, "库存数量数据异常");
        }

        return new InventorySaleableResponse(storeId, skuId, quantity);
    }

    private void validateLocation(WarehouseLocationState location) {

        if (location == null) {
            throw error(InventoryErrorCode.LOCATION_NOT_FOUND, "库位不存在或所属仓储节点不存在");
        }

        if (location.warehouseType() == null || location.locationType() == null) {
            throw error(InventoryErrorCode.INVENTORY_DATA_INVALID, "仓储节点类型异常");
        }

        if (!Integer.valueOf(1).equals(location.warehouseStatus())) {
            throw error(InventoryErrorCode.WAREHOUSE_DISABLED, "所属仓储节点已停用");
        }

        if (!Integer.valueOf(1).equals(location.locationStatus())) {
            throw error(InventoryErrorCode.LOCATION_DISABLED, "库位已停用");
        }
    }

    private BusinessException error(InventoryErrorCode code, String message) {
        return new BusinessException(code.getCode(), message);
    }
}