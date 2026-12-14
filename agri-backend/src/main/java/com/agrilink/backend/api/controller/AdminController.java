package com.agrilink.backend.api.controller;

import com.agrilink.backend.application.service.AdminService;
import com.agrilink.backend.infrastructure.UserPrincipal;
import com.agrilink.common.dto.AdminDtos.*;
import com.agrilink.common.dto.AuthDtos.UserProfileResponse;
import com.agrilink.common.dto.PageResponse;
import com.agrilink.common.dto.ProductDtos.ProductResponse;
import com.agrilink.common.enums.ProductStatus;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public List<UserProfileResponse> listUsers() {
        return adminService.listUsers();
    }

    @PatchMapping("/users/{id}/status")
    public UserProfileResponse updateStatus(@AuthenticationPrincipal UserPrincipal principal,
                                            @PathVariable UUID id,
                                            @Valid @RequestBody UpdateUserStatusRequest request) {
        return adminService.updateUserStatus(principal.id(), id, request.status());
    }

    @PatchMapping("/users/{id}/role")
    public UserProfileResponse updateRole(@AuthenticationPrincipal UserPrincipal principal,
                                          @PathVariable UUID id,
                                          @Valid @RequestBody UpdateUserRoleRequest request) {
        return adminService.updateUserRole(principal.id(), id, request.role());
    }

    @GetMapping("/products")
    public PageResponse<ProductResponse> listProducts(@RequestParam(defaultValue = "HIDDEN") ProductStatus status,
                                                      @RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "20") int size) {
        return adminService.listProductsByStatus(status, page, size);
    }

    @PatchMapping("/products/{id}/hide")
    public ProductResponse hideProduct(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        return adminService.moderateProduct(principal.id(), id, ProductStatus.HIDDEN);
    }

    @PatchMapping("/products/{id}/restore")
    public ProductResponse restoreProduct(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        return adminService.moderateProduct(principal.id(), id, ProductStatus.ACTIVE);
    }

    @GetMapping("/audit")
    public PageResponse<AuditEntryResponse> audit(@RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        return adminService.listAudit(page, size);
    }

    @GetMapping("/summary")
    public PlatformSummaryResponse summary() {
        return adminService.summary();
    }
}
