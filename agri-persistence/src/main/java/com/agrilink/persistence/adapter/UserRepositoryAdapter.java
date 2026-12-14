package com.agrilink.persistence.adapter;

import com.agrilink.common.enums.Role;
import com.agrilink.common.enums.UserStatus;
import com.agrilink.domain.model.SellerProfile;
import com.agrilink.domain.model.User;
import com.agrilink.domain.port.UserRepositoryPort;
import com.agrilink.persistence.entity.SellerProfileEntity;
import com.agrilink.persistence.entity.UserEntity;
import com.agrilink.persistence.jpa.UserJpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
public class UserRepositoryAdapter implements UserRepositoryPort {
    private final UserJpaRepository userJpa;

    public UserRepositoryAdapter(UserJpaRepository userJpa) {
        this.userJpa = userJpa;
    }

    @Override
    public Optional<User> findById(UUID id) {
        return userJpa.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userJpa.findByEmailIgnoreCase(email).map(this::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userJpa.existsByEmailIgnoreCase(email);
    }

    @Override
    public User save(User user) {
        UserEntity entity = userJpa.findById(user.id()).orElseGet(UserEntity::new);
        entity.setId(user.id());
        entity.setEmail(user.email());
        entity.setPasswordHash(user.passwordHash());
        entity.setFullName(user.fullName());
        entity.setPhone(user.phone());
        entity.setRole(user.role());
        entity.setStatus(user.status());
        entity.setCreatedAt(user.createdAt());

        if (user.sellerProfile() != null) {
            SellerProfileEntity sp = entity.getSellerProfile();
            if (sp == null) {
                sp = new SellerProfileEntity();
                sp.setUser(entity);
                entity.setSellerProfile(sp);
            }
            sp.setBusinessName(user.sellerProfile().businessName());
            sp.setLocation(user.sellerProfile().location());
            sp.setDescription(user.sellerProfile().description());
        }
        return toDomain(userJpa.save(entity));
    }

    @Override
    public List<User> findAll() {
        return userJpa.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public long countAll() {
        return userJpa.count();
    }

    @Override
    public long countActiveSellers() {
        return userJpa.countByRoleAndStatus(Role.SELLER, UserStatus.ACTIVE);
    }

    private User toDomain(UserEntity e) {
        SellerProfile sp = null;
        if (e.getSellerProfile() != null) {
            sp = new SellerProfile(
                    e.getId(),
                    e.getSellerProfile().getBusinessName(),
                    e.getSellerProfile().getLocation(),
                    e.getSellerProfile().getDescription()
            );
        }
        return new User(
                e.getId(), e.getEmail(), e.getPasswordHash(), e.getFullName(),
                e.getPhone(), e.getRole(), e.getStatus(), e.getCreatedAt(), sp
        );
    }
}
