package com.agrilink.persistence.jpa;

import com.agrilink.persistence.entity.CategoryEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryJpaRepository extends JpaRepository<CategoryEntity, UUID> {
    Optional<CategoryEntity> findByNameIgnoreCase(String name);
    List<CategoryEntity> findByActiveTrueOrderByNameAsc();
    List<CategoryEntity> findAllByOrderByNameAsc();
}
