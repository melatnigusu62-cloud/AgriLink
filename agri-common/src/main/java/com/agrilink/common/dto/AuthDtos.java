package com.agrilink.common.dto;

import com.agrilink.common.enums.Role;
import com.agrilink.common.enums.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank @Size(min = 2, max = 120) String fullName,
            @NotBlank @Email @Size(max = 180) String email,
            @NotBlank @Size(min = 7, max = 30) String phone,
            @NotBlank @Size(min = 8, max = 100) String password,
            @NotNull Role role,
            @Size(max = 150) String businessName,
            @Size(max = 150) String sellerLocation,
            @Size(max = 500) String sellerDescription
    ) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record UpdateProfileRequest(
            @NotBlank @Size(min = 2, max = 120) String fullName,
            @NotBlank @Size(min = 7, max = 30) String phone,
            @Size(max = 150) String businessName,
            @Size(max = 150) String sellerLocation,
            @Size(max = 500) String sellerDescription
    ) {}

    public record SellerProfileDto(
            String businessName,
            String location,
            String description
    ) {}

    public record UserProfileResponse(
            UUID id,
            String email,
            String fullName,
            String phone,
            Role role,
            UserStatus status,
            Instant createdAt,
            SellerProfileDto sellerProfile
    ) {}

    public record AuthResponse(
            String token,
            Instant expiresAt,
            UserProfileResponse user
    ) {}
}
