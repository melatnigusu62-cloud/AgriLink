package com.agrilink.domain.port;

import com.agrilink.common.dto.PageResponse;
import com.agrilink.domain.model.AuditEntry;

public interface AuditRepositoryPort {
    AuditEntry save(AuditEntry entry);
    PageResponse<AuditEntry> findAll(int page, int size);
}
