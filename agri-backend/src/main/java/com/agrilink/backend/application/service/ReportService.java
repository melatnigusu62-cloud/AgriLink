package com.agrilink.backend.application.service;

import com.agrilink.common.dto.ReportDtos.*;
import com.agrilink.common.enums.Role;
import com.agrilink.domain.exception.ValidationException;
import com.agrilink.domain.port.OrderRepositoryPort;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {
    private final OrderRepositoryPort orderRepo;

    public ReportService(OrderRepositoryPort orderRepo) {
        this.orderRepo = orderRepo;
    }

    @Transactional(readOnly = true)
    public SalesReportResponse salesReport(UUID callerId, Role role, String groupBy, LocalDate fromDate, LocalDate toDate) {
        DateWindow window = validateWindow(fromDate, toDate);
        UUID sellerScope = role == Role.ADMIN ? null : callerId;
        String safeGroup = "seller".equalsIgnoreCase(groupBy) && role == Role.ADMIN ? "seller" : "category";

        List<SalesReportRow> rows = orderRepo.aggregateSales(sellerScope, safeGroup, window.from(), window.to());
        BigDecimal grandTotal = rows.stream()
                .map(SalesReportRow::totalRevenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long totalOrders = rows.stream().mapToLong(SalesReportRow::orderCount).sum();
        return new SalesReportResponse(safeGroup, rows, grandTotal, totalOrders);
    }

    @Transactional(readOnly = true)
    public OrdersByStatusResponse ordersByStatusReport(UUID callerId, Role role, LocalDate fromDate, LocalDate toDate) {
        DateWindow window = validateWindow(fromDate, toDate);
        UUID sellerScope = role == Role.ADMIN ? null : callerId;
        List<OrdersByStatusRow> rows = orderRepo.aggregateByStatus(sellerScope, window.from(), window.to());
        long totalOrders = rows.stream().mapToLong(OrdersByStatusRow::orderCount).sum();
        return new OrdersByStatusResponse(rows, totalOrders);
    }

    @Async("agrilinkTaskExecutor")
    @Transactional(readOnly = true)
    public CompletableFuture<SalesReportResponse> salesReportAsync(UUID callerId, Role role, String groupBy,
                                                                   LocalDate fromDate, LocalDate toDate) {
        return CompletableFuture.completedFuture(salesReport(callerId, role, groupBy, fromDate, toDate));
    }

    @Transactional(readOnly = true)
    public void writeSalesCsv(UUID callerId, Role role, String groupBy, LocalDate fromDate, LocalDate toDate,
                              OutputStream out) throws IOException {
        SalesReportResponse report = salesReport(callerId, role, groupBy, fromDate, toDate);
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8))) {
            writer.write('\uFEFF');
            writer.write("group_key,group_label,total_revenue_etb,total_quantity,order_count");
            writer.newLine();
            for (SalesReportRow row : report.rows()) {
                writer.write(String.join(",",
                        csvCell(row.groupKey()),
                        csvCell(row.groupLabel()),
                        csvCell(row.totalRevenue().toPlainString()),
                        csvCell(row.totalQuantity().toPlainString()),
                        csvCell(String.valueOf(row.orderCount()))
                ));
                writer.newLine();
            }
            writer.flush();
        }
    }

    @Transactional(readOnly = true)
    public void writeOrdersByStatusCsv(UUID callerId, Role role, LocalDate fromDate, LocalDate toDate,
                                       OutputStream out) throws IOException {
        OrdersByStatusResponse report = ordersByStatusReport(callerId, role, fromDate, toDate);
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8))) {
            writer.write('\uFEFF');
            writer.write("status,order_count,total_amount_etb");
            writer.newLine();
            for (OrdersByStatusRow row : report.rows()) {
                writer.write(String.join(",",
                        csvCell(row.status().name()),
                        csvCell(String.valueOf(row.orderCount())),
                        csvCell(row.totalAmount().toPlainString())
                ));
                writer.newLine();
            }
            writer.flush();
        }
    }

    private DateWindow validateWindow(LocalDate fromDate, LocalDate toDate) {
        LocalDate end = toDate != null ? toDate : LocalDate.now(ZoneOffset.UTC);
        LocalDate start = fromDate != null ? fromDate : end.minusDays(30);
        if (start.isAfter(end)) {
            throw new ValidationException("Report start date must not be after end date.");
        }
        if (Duration.between(start.atStartOfDay(), end.plusDays(1).atStartOfDay()).toDays() > 366) {
            throw new ValidationException("Report date range must not exceed 366 days.");
        }
        return new DateWindow(
                start.atStartOfDay().toInstant(ZoneOffset.UTC),
                end.plusDays(1).atStartOfDay().minusNanos(1).toInstant(ZoneOffset.UTC)
        );
    }

    private String csvCell(String raw) {
        if (raw == null) return "\"\"";
        boolean needsQuotes = raw.contains(",") || raw.contains("\"") || raw.contains("\n") || raw.contains("\r");
        String escaped = raw.replace("\"", "\"\"");
        return needsQuotes ? "\"" + escaped + "\"" : escaped;
    }

    private record DateWindow(Instant from, Instant to) {}
}
