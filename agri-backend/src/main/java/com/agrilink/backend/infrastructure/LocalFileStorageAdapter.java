package com.agrilink.backend.infrastructure;

import com.agrilink.backend.config.AppProperties;
import com.agrilink.domain.exception.FileStorageException;
import com.agrilink.domain.exception.NotFoundException;
import com.agrilink.domain.port.FileStoragePort;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Local filesystem adapter using Java buffered streams and path-traversal protection.
 */
@Component
public class LocalFileStorageAdapter implements FileStoragePort {
    private final Path rootDir;

    public LocalFileStorageAdapter(AppProperties properties) {
        this.rootDir = Path.of(properties.storage().root()).toAbsolutePath().normalize();
    }

    @Override
    public String storeProductImage(UUID productId, String extension, InputStream content) {
        String safeExt = extension.replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
        String relative = "products/" + productId + "/" + UUID.randomUUID() + "." + safeExt;
        Path target = resolveSafe(relative);
        try {
            Files.createDirectories(target.getParent());
            try (BufferedInputStream in = new BufferedInputStream(content);
                 BufferedOutputStream out = new BufferedOutputStream(Files.newOutputStream(target))) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
            }
            return relative;
        } catch (IOException ex) {
            deleteQuietly(relative);
            throw new FileStorageException("Could not store uploaded product image.");
        }
    }

    @Override
    public byte[] loadProductImage(String relativePath) {
        Path target = resolveSafe(relativePath);
        if (!Files.exists(target)) {
            throw new NotFoundException("Product image file was not found.");
        }
        try (BufferedInputStream in = new BufferedInputStream(Files.newInputStream(target));
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            return baos.toByteArray();
        } catch (IOException ex) {
            throw new FileStorageException("Could not read product image.");
        }
    }

    @Override
    public void deleteQuietly(String relativePath) {
        try {
            Files.deleteIfExists(resolveSafe(relativePath));
        } catch (Exception ignored) {
            // Best-effort cleanup on failure compensation
        }
    }

    private Path resolveSafe(String relativePath) {
        Path resolved = rootDir.resolve(relativePath).normalize();
        if (!resolved.startsWith(rootDir)) {
            throw new FileStorageException("Invalid storage path.");
        }
        return resolved;
    }
}
