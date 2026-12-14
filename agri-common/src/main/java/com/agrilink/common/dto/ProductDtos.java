package com.agrilink.common.dto;

import com.agrilink.common.enums.ProductStatus;
import com.agrilink.common.enums.Unit;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class ProductDtos {
    private ProductDtos() {}

    public record ProductRequest(
            @NotNull UUID categoryId,
            @NotBlank @Size(min = 2, max = 140) String name,
            @Size(max = 2000) String description,
            @NotNull @DecimalMin(value = "0.01") BigDecimal price,
            @NotNull @DecimalMin(value = "0.000") BigDecimal quantity,
            @NotNull Unit unit,
            @NotBlank @Size(min = 2, max = 150) String location,
            @Min(0) Integer lowStockThreshold
    ) {}

    public record ProductImageDto(
            UUID id,
            String contentType,
            long sizeBytes,
            Instant uploadedAt
    ) {}

    public record SellerSummaryDto(
            UUID id,
            String fullName,
            String phone,
            String businessName,
            String location
    ) {}

    public record ProductResponse(
            UUID id,
            String name,
            String description,
            BigDecimal price,
            BigDecimal quantity,
            Unit unit,
            String location,
            ProductStatus status,
            int lowStockThreshold,
            boolean lowStock,
            UUID categoryId,
            String categoryName,
            SellerSummaryDto seller,
            List<ProductImageDto> images,
            Instant createdAt
    ) {}

    public record CsvImportError(int lineNumber, String reason) {}

    public record CsvImportResult(int importedCount, List<CsvImportError> errors) {}
}
