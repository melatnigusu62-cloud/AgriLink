package com.agrilink.backend.api.controller;

import com.agrilink.backend.application.service.ReportService;
import com.agrilink.backend.infrastructure.UserPrincipal;
import com.agrilink.common.dto.ReportDtos.OrdersByStatusResponse;
import com.agrilink.common.dto.ReportDtos.SalesReportResponse;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
public class ReportController {
    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/sales")
    public SalesReportResponse sales(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "category") String groupBy,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.salesReport(principal.id(), principal.role(), groupBy, from, to);
    }

    @GetMapping("/orders-by-status")
    public OrdersByStatusResponse ordersByStatus(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.ordersByStatusReport(principal.id(), principal.role(), from, to);
    }

    @GetMapping("/sales/export")
    public void exportSales(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "category") String groupBy,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            HttpServletResponse response) throws IOException {
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"agrilink-sales-report.csv\"");
        reportService.writeSalesCsv(principal.id(), principal.role(), groupBy, from, to, response.getOutputStream());
    }

    @GetMapping("/orders-by-status/export")
    public void exportOrdersByStatus(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            HttpServletResponse response) throws IOException {
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"agrilink-orders-by-status.csv\"");
        reportService.writeOrdersByStatusCsv(principal.id(), principal.role(), from, to, response.getOutputStream());
    }
}
