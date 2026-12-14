package com.agrilink.domain.model;

import java.time.Instant;
import java.util.UUID;

public record ProductImage(
        UUID id,
        UUID productId,
        String filePath,
        String contentType,
        long sizeBytes,
        Instant uploadedAt
) {}
