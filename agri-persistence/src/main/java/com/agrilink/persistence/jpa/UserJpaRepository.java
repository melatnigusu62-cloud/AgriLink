package com.agrilink.persistence.jpa;

import com.agrilink.common.enums.Role;
import com.agrilink.common.enums.UserStatus;
import com.agrilink.persistence.entity.UserEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserJpaRepository extends JpaRepository<UserEntity, UUID> {
    Optional<UserEntity> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    long countByRoleAndStatus(Role role, UserStatus status);
}
