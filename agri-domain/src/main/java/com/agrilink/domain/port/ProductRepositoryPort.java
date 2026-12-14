package com.agrilink.domain.port;

import com.agrilink.common.dto.PageResponse;
import com.agrilink.common.enums.ProductStatus;
import com.agrilink.domain.model.Product;
import com.agrilink.domain.model.ProductImage;
import com.agrilink.domain.model.ProductSearchCriteria;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepositoryPort {
    Optional<Product> findById(UUID id);
    PageResponse<Product> search(ProductSearchCriteria criteria, int page, int size, String sortBy, String sortDir);
    Product save(Product product);
    List<Product> saveAll(List<Product> products);
    boolean decrementStockIfAvailable(UUID productId, BigDecimal quantity);
    void restoreStock(UUID productId, BigDecimal quantity);
    long countImages(UUID productId);
    ProductImage saveImage(ProductImage image);
    Optional<ProductImage> findImageById(UUID imageId);
    void deleteImage(UUID imageId);
    long countByStatus(ProductStatus status);
    List<Product> findLowStockBySeller(UUID sellerId);
}
