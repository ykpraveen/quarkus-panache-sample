package com.example.orders.service;

import com.example.orders.api.CreateOrderItemRequest;
import com.example.orders.api.CreateOrderRequest;
import com.example.orders.api.OrderItemResponse;
import com.example.orders.api.OrderResponse;
import com.example.orders.api.UpdateOrderStatusRequest;
import com.example.orders.client.CatalogProductClient;
import com.example.orders.client.CatalogProductResponse;
import com.example.common.api.ApiException;
import com.example.orders.domain.OrderEntity;
import com.example.orders.domain.OrderItemEntity;
import com.example.orders.domain.OrderStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.eclipse.microprofile.faulttolerance.Bulkhead;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import io.smallrye.faulttolerance.api.RateLimit;

@ApplicationScoped
public class OrderService {

    @Inject
    @RestClient
    CatalogProductClient catalogClient;

    @Bulkhead(10)
    @RateLimit(value = 50, window = 1, windowUnit = ChronoUnit.SECONDS)
    @Transactional
    public CreateOrderResult createOrder(String customerId, String idempotencyKey, CreateOrderRequest request) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new ApiException(Response.Status.BAD_REQUEST, "Missing Idempotency-Key header");
        }

        OrderEntity existing = OrderEntity.findByIdempotencyKey(idempotencyKey).orElse(null);
        if (existing != null) {
            return new CreateOrderResult(toResponse(existing), true);
        }

        for (CreateOrderItemRequest itemRequest : request.items()) {
            CatalogProductResponse product;
            try {
                product = catalogClient.getProduct(itemRequest.productId());
            } catch (Exception e) {
                throw new ApiException(Response.Status.BAD_REQUEST,
                        "Product " + itemRequest.productId() + " not found in catalog");
            }
            if (product.price().compareTo(itemRequest.unitPrice()) != 0) {
                throw new ApiException(Response.Status.BAD_REQUEST,
                        "Price mismatch for product " + itemRequest.productId()
                        + ": expected " + product.price() + ", got " + itemRequest.unitPrice());
            }
        }

        OrderEntity order = new OrderEntity();
        order.setCustomerId(customerId);
        order.setStatus(OrderStatus.PENDING);
        order.setIdempotencyKey(idempotencyKey);

        for (CreateOrderItemRequest itemRequest : request.items()) {
            OrderItemEntity item = new OrderItemEntity();
            item.setOrder(order);
            item.setProductId(itemRequest.productId());
            item.setQuantity(itemRequest.quantity());
            item.setUnitPrice(itemRequest.unitPrice());
            order.getItems().add(item);
        }

        order.persist();
        return new CreateOrderResult(toResponse(order), false);
    }

    @Bulkhead(10)
    public List<OrderResponse> listOrders(Integer page, Integer limit) {
        int resolvedPage = page == null || page < 0 ? 0 : page;
        int resolvedLimit = (limit == null || limit < 1) ? 20 : Math.min(limit, 100);
        return OrderEntity.<OrderEntity>findAll().page(resolvedPage, resolvedLimit).list().stream()
                .map(this::toResponse)
                .toList();
    }

    @Bulkhead(5)
    @Transactional
    public OrderResponse updateStatus(Long orderId, UpdateOrderStatusRequest request) {
        OrderEntity order = OrderEntity.findById(orderId);
        if (order == null) {
            throw new ApiException(Response.Status.NOT_FOUND, "Order not found");
        }
        order.setStatus(request.status());
        return toResponse(order);
    }

    private OrderResponse toResponse(OrderEntity entity) {
        List<OrderItemResponse> items = entity.getItems().stream()
                .map(i -> new OrderItemResponse(i.getProductId(), i.getQuantity(), i.getUnitPrice()))
                .toList();
        return new OrderResponse(
                entity.getId(),
                entity.getCustomerId(),
                entity.getStatus(),
                items,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public record CreateOrderResult(OrderResponse order, boolean idempotencyHit) {
    }
}
