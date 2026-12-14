package com.agrilink.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public final class CategoryDtos {
    private CategoryDtos() {}

    public record CategoryRequest(
            @NotBlank @Size(min = 2, max = 80) String name,
            @Size(max = 400) String description,
            Boolean active
    ) {}

    public record CategoryResponse(
            UUID id,
            String name,
            String description,
            boolean active
    ) {}
}
