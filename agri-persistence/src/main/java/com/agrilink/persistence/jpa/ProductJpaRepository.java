package com.agrilink.persistence.jpa;

import com.agrilink.common.enums.ProductStatus;
import com.agrilink.persistence.entity.ProductEntity;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductJpaRepository extends JpaRepository<ProductEntity, UUID>, JpaSpecificationExecutor<ProductEntity> {
    boolean existsByCategoryId(UUID categoryId);
    long countByStatus(ProductStatus status);

    @Query("SELECT p FROM ProductEntity p WHERE p.seller.id = :sellerId AND p.status = 'ACTIVE' AND p.quantity <= p.lowStockThreshold ORDER BY p.quantity ASC")
    List<ProductEntity> findLowStockBySeller(@Param("sellerId") UUID sellerId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE ProductEntity p SET p.quantity = p.quantity - :qty, p.version = p.version + 1 " +
           "WHERE p.id = :id AND p.status = 'ACTIVE' AND p.quantity >= :qty")
    int decrementStockIfAvailable(@Param("id") UUID id, @Param("qty") BigDecimal qty);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE ProductEntity p SET p.quantity = p.quantity + :qty, p.version = p.version + 1 WHERE p.id = :id")
    int restoreStock(@Param("id") UUID id, @Param("qty") BigDecimal qty);
}
