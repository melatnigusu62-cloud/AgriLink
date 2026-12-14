package com.agrilink.domain.model;

import com.agrilink.common.enums.OrderStatus;
import com.agrilink.common.enums.Unit;
import com.agrilink.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderBuilderTest {

    @Test
    void buildsOrderAndComputesTotal() {
        UUID buyerId = UUID.randomUUID();
        UUID sellerId = UUID.randomUUID();
        OrderItem item1 = OrderItem.create(UUID.randomUUID(), "Teff", Unit.KG, sellerId,
                new BigDecimal("10"), new BigDecimal("100.00"));
        OrderItem item2 = OrderItem.create(UUID.randomUUID(), "Honey", Unit.KG, sellerId,
                new BigDecimal("2"), new BigDecimal("50.00"));

        Order order = Order.builder(buyerId, sellerId)
                .items(List.of(item1, item2))
                .note("Morning pickup")
                .build();

        assertEquals(OrderStatus.PENDING, order.status());
        assertEquals(new BigDecimal("1100.00"), order.totalAmount());
        assertEquals(2, order.items().size());
    }

    @Test
    void rejectsMixedSellers() {
        UUID buyerId = UUID.randomUUID();
        UUID sellerA = UUID.randomUUID();
        UUID sellerB = UUID.randomUUID();
        OrderItem item = OrderItem.create(UUID.randomUUID(), "Maize", Unit.KG, sellerB,
                new BigDecimal("5"), new BigDecimal("40.00"));

        assertThrows(ValidationException.class, () ->
                Order.builder(buyerId, sellerA).items(List.of(item)).build());
    }

    @Test
    void rejectsEmptyItemsAndSelfOrder() {
        UUID userId = UUID.randomUUID();
        assertThrows(ValidationException.class, () ->
                Order.builder(userId, UUID.randomUUID()).items(List.of()).build());
        assertThrows(ValidationException.class, () ->
                Order.builder(userId, userId).items(List.of(
                        OrderItem.create(UUID.randomUUID(), "Onion", Unit.KG, userId, BigDecimal.ONE, BigDecimal.TEN)
                )).build());
    }
}
