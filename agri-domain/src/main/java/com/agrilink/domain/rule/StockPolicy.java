package com.agrilink.domain.rule;

import com.agrilink.domain.exception.InsufficientStockException;
import com.agrilink.domain.exception.ValidationException;
import java.math.BigDecimal;

public final class StockPolicy {
    private StockPolicy() {}

    public static BigDecimal applyDelta(BigDecimal currentQuantity, BigDecimal delta, String productName) {
        if (currentQuantity == null || delta == null) {
            throw new ValidationException("Stock quantities must not be null.");
        }
        BigDecimal updated = currentQuantity.add(delta);
        if (updated.compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientStockException(
                    "Insufficient stock for product '" + productName + "': available " + currentQuantity + "."
            );
        }
        return updated;
    }

    public static boolean isLowStock(BigDecimal quantity, int threshold) {
        if (quantity == null) {
            return false;
        }
        return quantity.compareTo(BigDecimal.valueOf(threshold)) <= 0;
    }
}
