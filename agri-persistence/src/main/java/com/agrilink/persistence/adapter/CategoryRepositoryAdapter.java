package com.agrilink.persistence.adapter;

import com.agrilink.domain.model.Category;
import com.agrilink.domain.port.CategoryRepositoryPort;
import com.agrilink.persistence.entity.CategoryEntity;
import com.agrilink.persistence.jpa.CategoryJpaRepository;
import com.agrilink.persistence.jpa.ProductJpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CategoryRepositoryAdapter implements CategoryRepositoryPort {
    private final CategoryJpaRepository categoryJpa;
    private final ProductJpaRepository productJpa;

    public CategoryRepositoryAdapter(CategoryJpaRepository categoryJpa, ProductJpaRepository productJpa) {
        this.categoryJpa = categoryJpa;
        this.productJpa = productJpa;
    }

    @Override
    public Optional<Category> findById(UUID id) {
        return categoryJpa.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Category> findByNameIgnoreCase(String name) {
        return categoryJpa.findByNameIgnoreCase(name).map(this::toDomain);
    }

    @Override
    public List<Category> findAll(boolean onlyActive) {
        List<CategoryEntity> list = onlyActive
                ? categoryJpa.findByActiveTrueOrderByNameAsc()
                : categoryJpa.findAllByOrderByNameAsc();
        return list.stream().map(this::toDomain).toList();
    }

    @Override
    public Category save(Category category) {
        CategoryEntity entity = categoryJpa.findById(category.id()).orElseGet(CategoryEntity::new);
        entity.setId(category.id());
        entity.setName(category.name());
        entity.setDescription(category.description());
        entity.setActive(category.active());
        return toDomain(categoryJpa.save(entity));
    }

    @Override
    public void deleteById(UUID id) {
        categoryJpa.deleteById(id);
    }

    @Override
    public boolean isReferencedByProducts(UUID categoryId) {
        return productJpa.existsByCategoryId(categoryId);
    }

    private Category toDomain(CategoryEntity e) {
        return new Category(e.getId(), e.getName(), e.getDescription(), e.isActive());
    }
}
