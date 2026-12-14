package com.agrilink.persistence.jpa;

import com.agrilink.persistence.entity.ProductImageEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductImageJpaRepository extends JpaRepository<ProductImageEntity, UUID> {
    long countByProductId(UUID productId);
}
