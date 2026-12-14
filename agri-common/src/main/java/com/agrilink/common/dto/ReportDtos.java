package com.agrilink.common.dto;

import com.agrilink.common.enums.OrderStatus;
import java.math.BigDecimal;
import java.util.List;

public final class ReportDtos {
    private ReportDtos() {}

    public record SalesReportRow(
            String groupKey,
            String groupLabel,
            BigDecimal totalRevenue,
            BigDecimal totalQuantity,
            long orderCount
    ) {}

    public record SalesReportResponse(
            String groupBy,
            List<SalesReportRow> rows,
            BigDecimal grandTotalRevenue,
            long totalOrders
    ) {}

    public record OrdersByStatusRow(
            OrderStatus status,
            long orderCount,
            BigDecimal totalAmount
    ) {}

    public record OrdersByStatusResponse(
            List<OrdersByStatusRow> rows,
            long totalOrders
    ) {}
}
