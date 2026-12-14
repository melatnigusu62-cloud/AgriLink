package com.agrilink.common.dto;

import com.agrilink.common.enums.Role;
import com.agrilink.common.enums.UserStatus;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

public final class AdminDtos {
    private AdminDtos() {}

    public record UpdateUserStatusRequest(@NotNull UserStatus status) {}

    public record UpdateUserRoleRequest(@NotNull Role role) {}

    public record AuditEntryResponse(
            UUID id,
            UUID actorId,
            String actorEmail,
            String action,
            String entityType,
            UUID entityId,
            String details,
            Instant createdAt
    ) {}

    public record PlatformSummaryResponse(
            long totalUsers,
            long activeSellers,
            long activeProducts,
            long hiddenProducts,
            long totalOrders,
            long pendingOrders,
            long completedOrders
    ) {}
}
