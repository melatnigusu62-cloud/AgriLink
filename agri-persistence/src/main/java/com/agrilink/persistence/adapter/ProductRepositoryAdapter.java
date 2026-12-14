package com.agrilink.persistence.adapter;

import com.agrilink.common.dto.PageResponse;
import com.agrilink.common.enums.ProductStatus;
import com.agrilink.domain.model.Product;
import com.agrilink.domain.model.ProductImage;
import com.agrilink.domain.model.ProductSearchCriteria;
import com.agrilink.domain.port.ProductRepositoryPort;
import com.agrilink.persistence.entity.ProductEntity;
import com.agrilink.persistence.entity.ProductImageEntity;
import com.agrilink.persistence.jpa.CategoryJpaRepository;
import com.agrilink.persistence.jpa.ProductImageJpaRepository;
import com.agrilink.persistence.jpa.ProductJpaRepository;
import com.agrilink.persistence.jpa.UserJpaRepository;
import com.agrilink.persistence.query.ProductFilterStrategy;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
public class ProductRepositoryAdapter implements ProductRepositoryPort {
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("createdAt", "price", "name", "quantity");

    private final ProductJpaRepository productJpa;
    private final ProductImageJpaRepository imageJpa;
    private final UserJpaRepository userJpa;
    private final CategoryJpaRepository categoryJpa;
    private final List<ProductFilterStrategy> strategies;

    public ProductRepositoryAdapter(ProductJpaRepository productJpa,
                                    ProductImageJpaRepository imageJpa,
                                    UserJpaRepository userJpa,
                                    CategoryJpaRepository categoryJpa,
                                    List<ProductFilterStrategy> strategies) {
        this.productJpa = productJpa;
        this.imageJpa = imageJpa;
        this.userJpa = userJpa;
        this.categoryJpa = categoryJpa;
        this.strategies = strategies;
    }

    @Override
    public Optional<Product> findById(UUID id) {
        return productJpa.findById(id).map(this::toDomain);
    }

    @Override
    public PageResponse<Product> search(ProductSearchCriteria criteria, int page, int size, String sortBy, String sortDir) {
        String safeSort = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "createdAt";
        Sort.Direction dir = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(dir, safeSort));

        Specification<ProductEntity> spec = strategies.stream()
                .map(s -> s.toSpecification(criteria))
                .filter(Objects::nonNull)
                .reduce(Specification::and)
                .orElse(null);

        Page<ProductEntity> result = spec == null ? productJpa.findAll(pageable) : productJpa.findAll(spec, pageable);
        return new PageResponse<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Override
    public Product save(Product product) {
        ProductEntity entity = productJpa.findById(product.id()).orElseGet(ProductEntity::new);
        applyDomain(entity, product);
        return toDomain(productJpa.save(entity));
    }

    @Override
    public List<Product> saveAll(List<Product> products) {
        List<ProductEntity> entities = products.stream().map(p -> {
            ProductEntity entity = productJpa.findById(p.id()).orElseGet(ProductEntity::new);
            applyDomain(entity, p);
            return entity;
        }).toList();
        return productJpa.saveAll(entities).stream().map(this::toDomain).toList();
    }

    @Override
    public boolean decrementStockIfAvailable(UUID productId, BigDecimal quantity) {
        return productJpa.decrementStockIfAvailable(productId, quantity) == 1;
    }

    @Override
    public void restoreStock(UUID productId, BigDecimal quantity) {
        productJpa.restoreStock(productId, quantity);
    }

    @Override
    public long countImages(UUID productId) {
        return imageJpa.countByProductId(productId);
    }

    @Override
    public ProductImage saveImage(ProductImage image) {
        ProductImageEntity entity = new ProductImageEntity();
        entity.setId(image.id());
        entity.setProduct(productJpa.getReferenceById(image.productId()));
        entity.setFilePath(image.filePath());
        entity.setContentType(image.contentType());
        entity.setSizeBytes(image.sizeBytes());
        entity.setUploadedAt(image.uploadedAt());
        ProductImageEntity saved = imageJpa.save(entity);
        return toImageDomain(saved);
    }

    @Override
    public Optional<ProductImage> findImageById(UUID imageId) {
        return imageJpa.findById(imageId).map(this::toImageDomain);
    }

    @Override
    public void deleteImage(UUID imageId) {
        imageJpa.deleteById(imageId);
    }

    @Override
    public long countByStatus(ProductStatus status) {
        return productJpa.countByStatus(status);
    }

    @Override
    public List<Product> findLowStockBySeller(UUID sellerId) {
        return productJpa.findLowStockBySeller(sellerId).stream().map(this::toDomain).toList();
    }

    private void applyDomain(ProductEntity entity, Product p) {
        entity.setId(p.id());
        entity.setSeller(userJpa.findById(p.sellerId()).orElseThrow());
        entity.setCategory(categoryJpa.findById(p.categoryId()).orElseThrow());
        entity.setName(p.name());
        entity.setDescription(p.description());
        entity.setPrice(p.price());
        entity.setQuantity(p.quantity());
        entity.setUnit(p.unit());
        entity.setLocation(p.location());
        entity.setStatus(p.status());
        entity.setLowStockThreshold(p.lowStockThreshold());
        entity.setCreatedAt(p.createdAt());
    }

    private Product toDomain(ProductEntity e) {
        var seller = e.getSeller();
        var sp = seller.getSellerProfile();
        return new Product(
                e.getId(),
                seller.getId(),
                seller.getFullName(),
                seller.getPhone(),
                sp != null ? sp.getBusinessName() : seller.getFullName(),
                sp != null ? sp.getLocation() : e.getLocation(),
                e.getCategory().getId(),
                e.getCategory().getName(),
                e.getName(),
                e.getDescription(),
                e.getPrice(),
                e.getQuantity(),
                e.getUnit(),
                e.getLocation(),
                e.getStatus(),
                e.getLowStockThreshold(),
                e.getVersion(),
                e.getCreatedAt(),
                e.getImages().stream().map(this::toImageDomain).toList()
        );
    }

    private ProductImage toImageDomain(ProductImageEntity e) {
        return new ProductImage(
                e.getId(),
                e.getProduct().getId(),
                e.getFilePath(),
                e.getContentType(),
                e.getSizeBytes(),
                e.getUploadedAt()
        );
    }
}
