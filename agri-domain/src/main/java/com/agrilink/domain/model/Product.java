package com.agrilink.domain.model;

import com.agrilink.common.enums.ProductStatus;
import com.agrilink.common.enums.Unit;
import com.agrilink.domain.rule.StockPolicy;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record Product(
        UUID id,
        UUID sellerId,
        String sellerName,
        String sellerPhone,
        String sellerBusinessName,
        String sellerLocation,
        UUID categoryId,
        String categoryName,
        String name,
        String description,
        BigDecimal price,
        BigDecimal quantity,
        Unit unit,
        String location,
        ProductStatus status,
        int lowStockThreshold,
        long version,
        Instant createdAt,
        List<ProductImage> images
) {
    public boolean isLowStock() {
        return StockPolicy.isLowStock(quantity, lowStockThreshold);
    }
}
