package com.agrilink.persistence.jpa;

import com.agrilink.persistence.entity.AuditEntryEntity;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditEntryJpaRepository extends JpaRepository<AuditEntryEntity, UUID> {
    Page<AuditEntryEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
