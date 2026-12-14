package com.agrilink.domain.model;

import com.agrilink.common.enums.Unit;
import com.agrilink.domain.rule.PricingCalculator;
import java.math.BigDecimal;
import java.util.UUID;

public record OrderItem(
        UUID id,
        UUID productId,
        String productName,
        Unit unit,
        UUID productSellerId,
        BigDecimal quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
    public static OrderItem create(UUID productId, String productName, Unit unit, UUID productSellerId,
                                   BigDecimal quantity, BigDecimal unitPrice) {
        BigDecimal total = PricingCalculator.lineTotal(unitPrice, quantity);
        return new OrderItem(UUID.randomUUID(), productId, productName, unit, productSellerId, quantity, unitPrice, total);
    }
}
