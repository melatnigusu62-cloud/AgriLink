package com.agrilink.domain.port;

import java.io.InputStream;
import java.util.UUID;

public interface FileStoragePort {
    String storeProductImage(UUID productId, String extension, InputStream content);
    byte[] loadProductImage(String relativePath);
    void deleteQuietly(String relativePath);
}
