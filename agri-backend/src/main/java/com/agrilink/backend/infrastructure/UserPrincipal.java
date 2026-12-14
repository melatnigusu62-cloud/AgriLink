package com.agrilink.backend.infrastructure;

import com.agrilink.common.enums.Role;
import java.util.UUID;

public record UserPrincipal(UUID id, String email, Role role) {}
