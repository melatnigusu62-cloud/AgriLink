package com.agrilink.persistence.jpa;

import com.agrilink.common.enums.OrderStatus;
import com.agrilink.persistence.entity.OrderEntity;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderJpaRepository extends JpaRepository<OrderEntity, UUID> {
    boolean existsBySubmissionToken(String submissionToken);
    List<OrderEntity> findByBuyerIdOrderByCreatedAtDesc(UUID buyerId);
    List<OrderEntity> findByBuyerIdAndStatusOrderByCreatedAtDesc(UUID buyerId, OrderStatus status);
    List<OrderEntity> findBySellerIdOrderByCreatedAtDesc(UUID sellerId);
    List<OrderEntity> findBySellerIdAndStatusOrderByCreatedAtDesc(UUID sellerId, OrderStatus status);
    List<OrderEntity> findByStatusOrderByCreatedAtDesc(OrderStatus status);
    List<OrderEntity> findAllByOrderByCreatedAtDesc();
    long countByStatus(OrderStatus status);

    @Query("SELECT o FROM OrderEntity o WHERE (:sellerId IS NULL OR o.seller.id = :sellerId) " +
           "AND o.createdAt >= :from AND o.createdAt <= :to")
    List<OrderEntity> findForReporting(@Param("sellerId") UUID sellerId, @Param("from") Instant from, @Param("to") Instant to);
}
