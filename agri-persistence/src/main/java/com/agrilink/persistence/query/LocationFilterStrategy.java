package com.agrilink.persistence.query;

import com.agrilink.domain.model.ProductSearchCriteria;
import com.agrilink.persistence.entity.ProductEntity;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class LocationFilterStrategy implements ProductFilterStrategy {
    @Override
    public Specification<ProductEntity> toSpecification(ProductSearchCriteria criteria) {
        if (criteria.location() == null || criteria.location().isBlank()) {
            return null;
        }
        String pattern = "%" + criteria.location().trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.like(cb.lower(root.get("location")), pattern);
    }
}
