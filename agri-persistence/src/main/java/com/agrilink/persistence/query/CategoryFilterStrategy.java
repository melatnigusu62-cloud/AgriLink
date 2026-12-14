package com.agrilink.persistence.query;

import com.agrilink.domain.model.ProductSearchCriteria;
import com.agrilink.persistence.entity.ProductEntity;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class CategoryFilterStrategy implements ProductFilterStrategy {
    @Override
    public Specification<ProductEntity> toSpecification(ProductSearchCriteria criteria) {
        if (criteria.categoryId() == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("category").get("id"), criteria.categoryId());
    }
}
