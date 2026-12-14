package com.agrilink.backend.application.service;

import com.agrilink.backend.api.mapper.DtoMapper;
import com.agrilink.backend.infrastructure.JwtService;
import com.agrilink.common.dto.AuthDtos.*;
import com.agrilink.common.enums.Role;
import com.agrilink.common.enums.UserStatus;
import com.agrilink.domain.exception.DuplicateEmailException;
import com.agrilink.domain.exception.ForbiddenException;
import com.agrilink.domain.exception.InvalidCredentialsException;
import com.agrilink.domain.exception.NotFoundException;
import com.agrilink.domain.exception.ValidationException;
import com.agrilink.domain.model.SellerProfile;
import com.agrilink.domain.model.User;
import com.agrilink.domain.port.UserRepositoryPort;
import java.time.Instant;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepositoryPort userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepositoryPort userRepo, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (req.role() == Role.ADMIN) {
            throw new ForbiddenException("Administrator accounts cannot be self-registered.");
        }
        String normalizedEmail = req.email().trim().toLowerCase();
        if (userRepo.existsByEmail(normalizedEmail)) {
            throw new DuplicateEmailException();
        }
        UUID userId = UUID.randomUUID();
        SellerProfile sellerProfile = null;
        if (req.role() == Role.SELLER) {
            if (req.businessName() == null || req.businessName().isBlank() ||
                req.sellerLocation() == null || req.sellerLocation().isBlank()) {
                throw new ValidationException("Sellers must provide a business name and location.");
            }
            sellerProfile = new SellerProfile(
                    userId,
                    req.businessName().trim(),
                    req.sellerLocation().trim(),
                    req.sellerDescription() != null ? req.sellerDescription().trim() : ""
            );
        }
        User saved = userRepo.save(new User(
                userId,
                normalizedEmail,
                passwordEncoder.encode(req.password()),
                req.fullName().trim(),
                req.phone().trim(),
                req.role(),
                UserStatus.ACTIVE,
                Instant.now(),
                sellerProfile
        ));
        var token = jwtService.issueToken(saved);
        return new AuthResponse(token.token(), token.expiresAt(), DtoMapper.toUserResponse(saved));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        User user = userRepo.findByEmail(req.email().trim().toLowerCase())
                .orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(req.password(), user.passwordHash())) {
            throw new InvalidCredentialsException();
        }
        if (user.status() == UserStatus.SUSPENDED) {
            throw new ForbiddenException("Your account has been suspended. Please contact an administrator.");
        }
        var token = jwtService.issueToken(user);
        return new AuthResponse(token.token(), token.expiresAt(), DtoMapper.toUserResponse(user));
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(UUID userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new NotFoundException("User account not found."));
        return DtoMapper.toUserResponse(user);
    }

    @Transactional
    public UserProfileResponse updateProfile(UUID userId, UpdateProfileRequest req) {
        User existing = userRepo.findById(userId)
                .orElseThrow(() -> new NotFoundException("User account not found."));
        SellerProfile updatedSp = existing.sellerProfile();
        if (existing.role() == Role.SELLER) {
            String biz = req.businessName() != null && !req.businessName().isBlank()
                    ? req.businessName().trim()
                    : (updatedSp != null ? updatedSp.businessName() : existing.fullName());
            String loc = req.sellerLocation() != null && !req.sellerLocation().isBlank()
                    ? req.sellerLocation().trim()
                    : (updatedSp != null ? updatedSp.location() : "Injibara");
            String desc = req.sellerDescription() != null
                    ? req.sellerDescription().trim()
                    : (updatedSp != null ? updatedSp.description() : "");
            updatedSp = new SellerProfile(existing.id(), biz, loc, desc);
        }
        User updated = userRepo.save(new User(
                existing.id(),
                existing.email(),
                existing.passwordHash(),
                req.fullName().trim(),
                req.phone().trim(),
                existing.role(),
                existing.status(),
                existing.createdAt(),
                updatedSp
        ));
        return DtoMapper.toUserResponse(updated);
    }
}
