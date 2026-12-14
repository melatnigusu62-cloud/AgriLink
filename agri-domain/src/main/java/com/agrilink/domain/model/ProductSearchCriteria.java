package com.agrilink.domain.model;

import com.agrilink.common.enums.ProductStatus;
import java.math.BigDecimal;
import java.util.UUID;

public record ProductSearchCriteria(
        String keyword,
        UUID categoryId,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        String location,
        UUID sellerId,
        ProductStatus status,
        boolean onlyInStock
) {}
