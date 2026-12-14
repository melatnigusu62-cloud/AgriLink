package com.agrilink.persistence.query;

import com.agrilink.domain.model.ProductSearchCriteria;
import com.agrilink.persistence.entity.ProductEntity;
import org.springframework.data.jpa.domain.Specification;

/**
 * Strategy pattern interface for composable product search criteria.
 */
public interface ProductFilterStrategy {
    Specification<ProductEntity> toSpecification(ProductSearchCriteria criteria);
}
