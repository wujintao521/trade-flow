package com.trade.service.product.impl;

import com.trade.common.exception.BusinessException;
import com.trade.dao.product.MdtProductMapper;
import com.trade.enums.product.ProductErrorCode;
import com.trade.enums.product.SkuSaleStatus;
import com.trade.model.product.ProductSkuSnapshot;
import com.trade.request.product.SkuBatchQueryRequest;
import com.trade.response.product.SkuBatchQueryResponse;
import com.trade.response.product.SkuDetailResponse;
import com.trade.service.product.ProductSkuService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

@Service
public class ProductSkuServiceImpl implements ProductSkuService {

    private static final int MAX_INPUT_IDS = 100;

    private static final int MAX_DISTINCT_SKUS = 50;

    private static final BigDecimal MAX_PRICE = new BigDecimal("9999999999.99");

    private final MdtProductMapper mdtProductMapper;

    public ProductSkuServiceImpl(MdtProductMapper mdtProductMapper) {
        this.mdtProductMapper = Objects.requireNonNull(mdtProductMapper, "mdtProductMapper");
    }

    @Override
    @Transactional(readOnly = true)
    public SkuDetailResponse getDetail(Long storeId, Long skuId) {

        validateStoreId(storeId);

        if (skuId == null || skuId <= 0) {
            throw error(ProductErrorCode.INVALID_SKU_ID, "SKU ID 必须为正整数");
        }

        validateAvailableStore(storeId);

        ProductSkuSnapshot sku = mdtProductMapper.selectOnSaleById(storeId, skuId);

        if (sku == null) {
            throw error(ProductErrorCode.SKU_NOT_FOUND, "该门店商品不存在、已下架或销售配置不完整");
        }

        validateSnapshot(storeId, sku);

        return toResponse(sku);
    }

    @Override
    @Transactional(readOnly = true)
    public SkuBatchQueryResponse batchQuery(SkuBatchQueryRequest request) {

        if (request == null) {
            throw error(ProductErrorCode.INVALID_BATCH_QUERY, "批量查询请求不能为空");
        }

        List<ProductSkuSnapshot> skus = getOnSaleSkus(request.storeId(), request.skuIds());
        List<SkuDetailResponse> items = new ArrayList<>(skus.size());

        for (ProductSkuSnapshot sku : skus) {
            items.add(toResponse(sku));
        }

        return new SkuBatchQueryResponse(items);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductSkuSnapshot> getOnSaleSkus(Long storeId, List<Long> skuIds) {

        validateStoreId(storeId);

        List<Long> distinctIds = validateAndDeduplicate(skuIds);

        validateAvailableStore(storeId);

        List<ProductSkuSnapshot> skus = mdtProductMapper.selectOnSaleByIds(storeId, distinctIds);

        for (ProductSkuSnapshot sku : skus) {
            validateSnapshot(storeId, sku);
        }

        return List.copyOf(skus);
    }

    private void validateStoreId(Long storeId) {

        if (storeId == null || storeId <= 0) {
            throw error(ProductErrorCode.INVALID_STORE_ID, "门店 ID 必须为正整数");
        }
    }

    private void validateAvailableStore(Long storeId) {

        if (mdtProductMapper.selectAvailableStoreId(storeId) == null) {
            throw error(ProductErrorCode.STORE_UNAVAILABLE, "门店不存在、已停用或节点类型不是门店");
        }
    }

    private List<Long> validateAndDeduplicate(List<Long> skuIds) {

        if (skuIds == null || skuIds.isEmpty() || skuIds.size() > MAX_INPUT_IDS) {
            throw error(ProductErrorCode.INVALID_BATCH_QUERY, "SKU ID 列表不能为空，原始数量不能超过 100 条");
        }

        Set<Long> distinctIds = new TreeSet<>();

        for (Long skuId : skuIds) {

            if (skuId == null || skuId <= 0) {
                throw error(ProductErrorCode.INVALID_BATCH_QUERY, "SKU ID 必须为正整数");
            }

            distinctIds.add(skuId);
        }

        if (distinctIds.size() > MAX_DISTINCT_SKUS) {
            throw error(ProductErrorCode.INVALID_BATCH_QUERY, "单次最多查询 50 种 SKU");
        }

        return List.copyOf(distinctIds);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void validateStockableSku(Long skuId) {

        if (skuId == null || skuId <= 0) {
            throw error(ProductErrorCode.INVALID_SKU_ID, "SKU ID 必须为正整数");
        }

        if (mdtProductMapper.selectStockableSkuIdForShare(skuId) == null) {
            throw error(ProductErrorCode.SKU_NOT_FOUND, "SKU 或所属 SPU 不存在、已停用或主数据不完整");
        }
    }

    private void validateSnapshot(Long storeId, ProductSkuSnapshot sku) {

        if (sku == null || !storeId.equals(sku.storeId()) || sku.skuId() == null || sku.skuId() <= 0 || sku.spuId() == null || sku.spuId() <= 0) {
            throw error(ProductErrorCode.PRODUCT_DATA_INVALID, "商品查询结果标识异常");
        }

        if (isBlank(sku.productCode()) || isBlank(sku.productName()) || isBlank(sku.skuCode()) || isBlank(sku.skuName())) {
            throw error(ProductErrorCode.PRODUCT_DATA_INVALID, "商品编码或名称异常");
        }

        if (!"CNY".equals(sku.currency()) || sku.priceVersion() == null || sku.priceVersion() <= 0 || sku.saleStatus() != SkuSaleStatus.ON_SALE) {
            throw error(ProductErrorCode.PRODUCT_DATA_INVALID, "商品销售配置异常");
        }

        if (sku.salePrice() == null || sku.salePrice().signum() < 0 || sku.salePrice().compareTo(MAX_PRICE) > 0) {
            throw error(ProductErrorCode.PRODUCT_DATA_INVALID, "商品价格超出允许范围");
        }

        try {
            sku.salePrice().setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw error(ProductErrorCode.PRODUCT_DATA_INVALID, "商品价格最多支持两位小数");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private SkuDetailResponse toResponse(ProductSkuSnapshot sku) {
        return new SkuDetailResponse(sku.storeId(), sku.skuId(), sku.spuId(), sku.productCode(), sku.productName(), sku.skuCode(), sku.skuName(), sku.salePrice(), sku.currency(), sku.priceVersion(), sku.saleStatus());
    }

    private BusinessException error(ProductErrorCode code, String message) {
        return new BusinessException(code.getCode(), message);
    }

}