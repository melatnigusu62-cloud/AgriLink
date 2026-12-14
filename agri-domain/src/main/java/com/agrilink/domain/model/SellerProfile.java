package com.agrilink.domain.model;

import com.agrilink.common.enums.Role;
import com.agrilink.common.enums.UserStatus;
import java.time.Instant;
import java.util.UUID;

public record SellerProfile(
        UUID userId,
        String businessName,
        String location,
        String description
) {}
