package com.agrilink.common.dto;

import com.agrilink.common.enums.OrderStatus;
import com.agrilink.common.enums.Unit;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class OrderDtos {
    private OrderDtos() {}

    public record OrderItemRequest(
            @NotNull UUID productId,
            @NotNull @DecimalMin(value = "0.001") BigDecimal quantity
    ) {}

    public record PlaceOrderRequest(
            @NotNull UUID sellerId,
            @NotEmpty @Valid List<OrderItemRequest> items,
            @Size(max = 500) String note,
            @Size(max = 100) String submissionToken
    ) {}

    public record TransitionOrderRequest(
            @NotNull OrderStatus targetStatus,
            @Size(max = 400) String reason
    ) {}

    public record OrderItemResponse(
            UUID id,
            UUID productId,
            String productName,
            Unit unit,
            BigDecimal quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal
    ) {}

    public record OrderStatusHistoryResponse(
            UUID id,
            OrderStatus fromStatus,
            OrderStatus toStatus,
            UUID changedBy,
            String changedByName,
            String reason,
            Instant changedAt
    ) {}

    public record OrderResponse(
            UUID id,
            UUID buyerId,
            String buyerName,
            UUID sellerId,
            String sellerName,
            OrderStatus status,
            BigDecimal totalAmount,
            String note,
            Instant createdAt,
            Instant updatedAt,
            List<OrderItemResponse> items
    ) {}
}
