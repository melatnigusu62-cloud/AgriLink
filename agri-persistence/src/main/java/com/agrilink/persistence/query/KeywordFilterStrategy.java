package com.agrilink.persistence.query;

import com.agrilink.domain.model.ProductSearchCriteria;
import com.agrilink.persistence.entity.ProductEntity;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class KeywordFilterStrategy implements ProductFilterStrategy {
    @Override
    public Specification<ProductEntity> toSpecification(ProductSearchCriteria criteria) {
        if (criteria.keyword() == null || criteria.keyword().isBlank()) {
            return null;
        }
        String pattern = "%" + criteria.keyword().trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("name")), pattern),
                cb.like(cb.lower(root.get("description")), pattern)
        );
    }
}
