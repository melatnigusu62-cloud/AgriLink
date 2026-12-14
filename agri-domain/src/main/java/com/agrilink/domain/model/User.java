package com.agrilink.domain.model;

import com.agrilink.common.enums.Role;
import com.agrilink.common.enums.UserStatus;
import java.time.Instant;
import java.util.UUID;

public record User(
        UUID id,
        String email,
        String passwordHash,
        String fullName,
        String phone,
        Role role,
        UserStatus status,
        Instant createdAt,
        SellerProfile sellerProfile
) {
    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }
}
