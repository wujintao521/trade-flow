package com.trade.service.order.impl;

import com.trade.common.exception.BusinessException;
import com.trade.enums.order.OrderErrorCode;
import com.trade.enums.product.SkuSaleStatus;
import com.trade.model.order.OrderDraft;
import com.trade.model.order.OrderItemDraft;
import com.trade.model.order.OrderSkuSnapshot;
import com.trade.model.product.ProductSkuSnapshot;
import com.trade.request.order.OrderItemRequest;
import com.trade.request.order.OrderPreviewRequest;
import com.trade.response.order.OrderPreviewItemResponse;
import com.trade.response.order.OrderPreviewResponse;
import com.trade.service.order.OrderDraftService;
import com.trade.service.order.OrderItemNormalizer;
import com.trade.service.order.OrderPreviewService;
import com.trade.service.product.ProductSkuService;
import com.trade.service.security.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class OrderPreviewServiceImpl implements OrderPreviewService {

    private final CurrentUserService currentUserService;

    private final OrderItemNormalizer orderItemNormalizer;

    private final ProductSkuService productSkuService;

    private final OrderDraftService orderDraftService;

    public OrderPreviewServiceImpl(CurrentUserService currentUserService, OrderItemNormalizer orderItemNormalizer, ProductSkuService productSkuService, OrderDraftService orderDraftService) {
        this.currentUserService = Objects.requireNonNull(currentUserService, "currentUserService");
        this.orderItemNormalizer = Objects.requireNonNull(orderItemNormalizer, "orderItemNormalizer");
        this.productSkuService = Objects.requireNonNull(productSkuService, "productSkuService");
        this.orderDraftService = Objects.requireNonNull(orderDraftService, "orderDraftService");
    }

    @Override
    @Transactional(readOnly = true)
    public OrderPreviewResponse preview(OrderPreviewRequest request) {

        Long buyerId = currentUserService.getRequiredUserId();

        if (request == null) {
            throw new BusinessException(OrderErrorCode.INVALID_ORDER_REQUEST.getCode(), "订单预览请求不能为空");
        }

        List<OrderItemRequest> normalizedItems = orderItemNormalizer.normalize(request.items());
        List<Long> skuIds = new ArrayList<>(normalizedItems.size());

        for (OrderItemRequest item : normalizedItems) {
            skuIds.add(item.skuId());
        }

        // 通过本服务商品模块，读取指定门店的上架商品及当前价格。
        List<ProductSkuSnapshot> skus = productSkuService.getOnSaleSkus(request.storeId(), skuIds);
        Map<Long, OrderSkuSnapshot> skuSnapshots = new HashMap<>(skus.size());

        for (ProductSkuSnapshot sku : skus) {
            OrderSkuSnapshot snapshot = new OrderSkuSnapshot(sku.skuId(), sku.skuCode(), sku.skuName(), sku.salePrice(), sku.saleStatus() == SkuSaleStatus.ON_SALE);
            skuSnapshots.put(sku.skuId(), snapshot);
        }

        OrderDraft draft = orderDraftService.buildDraft(buyerId, normalizedItems, skuSnapshots);
        List<OrderPreviewItemResponse> items = new ArrayList<>(draft.items().size());

        for (OrderItemDraft item : draft.items()) {
            items.add(new OrderPreviewItemResponse(item.skuId(), item.skuCodeSnapshot(), item.skuNameSnapshot(), item.unitPrice(), item.quantity(), item.lineAmount()));
        }

        return new OrderPreviewResponse(draft.buyerId(), request.storeId(), draft.totalAmount(), draft.currency(), items);
    }
}