package com.agrilink.domain.rule;

import com.agrilink.domain.exception.ValidationException;
import com.agrilink.domain.model.OrderItem;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public final class PricingCalculator {
    private PricingCalculator() {}

    public static BigDecimal lineTotal(BigDecimal unitPrice, BigDecimal quantity) {
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Unit price must be greater than zero.");
        }
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Quantity must be greater than zero.");
        }
        return unitPrice.multiply(quantity).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal orderTotal(List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new ValidationException("An order must contain at least one item.");
        }
        return items.stream()
                .map(OrderItem::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
