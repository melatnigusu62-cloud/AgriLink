package com.agrilink.backend.application.service;

import com.agrilink.backend.api.mapper.DtoMapper;
import com.agrilink.common.dto.CategoryDtos.CategoryRequest;
import com.agrilink.common.dto.CategoryDtos.CategoryResponse;
import com.agrilink.domain.exception.CategoryInUseException;
import com.agrilink.domain.exception.ConflictException;
import com.agrilink.domain.exception.NotFoundException;
import com.agrilink.domain.model.AuditEntry;
import com.agrilink.domain.model.Category;
import com.agrilink.domain.port.AuditRepositoryPort;
import com.agrilink.domain.port.CategoryRepositoryPort;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {
    private final CategoryRepositoryPort categoryRepo;
    private final AuditRepositoryPort auditRepo;

    public CategoryService(CategoryRepositoryPort categoryRepo, AuditRepositoryPort auditRepo) {
        this.categoryRepo = categoryRepo;
        this.auditRepo = auditRepo;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> list(boolean onlyActive) {
        return categoryRepo.findAll(onlyActive).stream()
                .map(DtoMapper::toCategoryResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse create(UUID adminId, CategoryRequest req) {
        String name = req.name().trim();
        categoryRepo.findByNameIgnoreCase(name).ifPresent(c -> {
            throw new ConflictException("DUPLICATE_CATEGORY", "A category with this name already exists.");
        });
        Category saved = categoryRepo.save(new Category(
                UUID.randomUUID(),
                name,
                req.description() != null ? req.description().trim() : "",
                req.active() == null || req.active()
        ));
        auditRepo.save(new AuditEntry(UUID.randomUUID(), adminId, null, "CREATE_CATEGORY", "CATEGORY", saved.id(),
                "Created category " + saved.name(), Instant.now()));
        return DtoMapper.toCategoryResponse(saved);
    }

    @Transactional
    public CategoryResponse update(UUID adminId, UUID id, CategoryRequest req) {
        Category existing = categoryRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found."));
        String name = req.name().trim();
        categoryRepo.findByNameIgnoreCase(name).ifPresent(other -> {
            if (!other.id().equals(id)) {
                throw new ConflictException("DUPLICATE_CATEGORY", "A category with this name already exists.");
            }
        });
        Category saved = categoryRepo.save(new Category(
                existing.id(),
                name,
                req.description() != null ? req.description().trim() : existing.description(),
                req.active() != null ? req.active() : existing.active()
        ));
        auditRepo.save(new AuditEntry(UUID.randomUUID(), adminId, null, "UPDATE_CATEGORY", "CATEGORY", saved.id(),
                "Updated category " + saved.name() + " (active=" + saved.active() + ")", Instant.now()));
        return DtoMapper.toCategoryResponse(saved);
    }

    @Transactional
    public void delete(UUID adminId, UUID id) {
        Category existing = categoryRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found."));
        if (categoryRepo.isReferencedByProducts(id)) {
            throw new CategoryInUseException();
        }
        categoryRepo.deleteById(id);
        auditRepo.save(new AuditEntry(UUID.randomUUID(), adminId, null, "DELETE_CATEGORY", "CATEGORY", id,
                "Deleted category " + existing.name(), Instant.now()));
    }
}
