package com.agrilink.persistence.adapter;

import com.agrilink.common.dto.PageResponse;
import com.agrilink.domain.model.AuditEntry;
import com.agrilink.domain.port.AuditRepositoryPort;
import com.agrilink.persistence.entity.AuditEntryEntity;
import com.agrilink.persistence.jpa.AuditEntryJpaRepository;
import com.agrilink.persistence.jpa.UserJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
public class AuditRepositoryAdapter implements AuditRepositoryPort {
    private final AuditEntryJpaRepository auditJpa;
    private final UserJpaRepository userJpa;

    public AuditRepositoryAdapter(AuditEntryJpaRepository auditJpa, UserJpaRepository userJpa) {
        this.auditJpa = auditJpa;
        this.userJpa = userJpa;
    }

    @Override
    public AuditEntry save(AuditEntry entry) {
        AuditEntryEntity e = new AuditEntryEntity();
        e.setId(entry.id());
        e.setActor(userJpa.getReferenceById(entry.actorId()));
        e.setAction(entry.action());
        e.setEntityType(entry.entityType());
        e.setEntityId(entry.entityId());
        e.setDetails(entry.details());
        e.setCreatedAt(entry.createdAt());
        return toDomain(auditJpa.save(e));
    }

    @Override
    public PageResponse<AuditEntry> findAll(int page, int size) {
        Page<AuditEntryEntity> result = auditJpa.findAllByOrderByCreatedAtDesc(
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100))
        );
        return new PageResponse<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    private AuditEntry toDomain(AuditEntryEntity e) {
        return new AuditEntry(
                e.getId(), e.getActor().getId(), e.getActor().getEmail(),
                e.getAction(), e.getEntityType(), e.getEntityId(),
                e.getDetails(), e.getCreatedAt()
        );
    }
}
