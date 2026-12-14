package com.agrilink.domain.port;

import com.agrilink.domain.model.Category;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepositoryPort {
    Optional<Category> findById(UUID id);
    Optional<Category> findByNameIgnoreCase(String name);
    List<Category> findAll(boolean onlyActive);
    Category save(Category category);
    void deleteById(UUID id);
    boolean isReferencedByProducts(UUID categoryId);
}
