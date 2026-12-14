package com.agrilink.domain.model;

import com.agrilink.common.enums.OrderStatus;
import java.time.Instant;
import java.util.UUID;

public record OrderStatusHistory(
        UUID id,
        UUID orderId,
        OrderStatus fromStatus,
        OrderStatus toStatus,
        UUID changedBy,
        String changedByName,
        String reason,
        Instant changedAt
) {}
