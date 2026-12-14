package com.agrilink.domain.model;

import java.time.Instant;
import java.util.UUID;

public record AuditEntry(
        UUID id,
        UUID actorId,
        String actorEmail,
        String action,
        String entityType,
        UUID entityId,
        String details,
        Instant createdAt
) {}
