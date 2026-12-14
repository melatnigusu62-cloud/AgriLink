package com.agrilink.domain.model;

import com.agrilink.common.enums.OrderStatus;
import com.agrilink.common.enums.Role;
import com.agrilink.domain.exception.ValidationException;
import com.agrilink.domain.rule.OrderStateMachine;
import com.agrilink.domain.rule.PricingCalculator;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Order aggregate constructed via Builder to enforce multi-field invariants.
 */
public final class Order {
    private final UUID id;
    private final UUID buyerId;
    private final String buyerName;
    private final UUID sellerId;
    private final String sellerName;
    private final OrderStatus status;
    private final BigDecimal totalAmount;
    private final String note;
    private final String submissionToken;
    private final long version;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final List<OrderItem> items;

    private Order(Builder b, BigDecimal totalAmount) {
        this.id = b.id != null ? b.id : UUID.randomUUID();
        this.buyerId = b.buyerId;
        this.buyerName = b.buyerName;
        this.sellerId = b.sellerId;
        this.sellerName = b.sellerName;
        this.status = b.status != null ? b.status : OrderStatus.PENDING;
        this.totalAmount = totalAmount;
        this.note = b.note;
        this.submissionToken = b.submissionToken;
        this.version = b.version;
        this.createdAt = b.createdAt != null ? b.createdAt : Instant.now();
        this.updatedAt = b.updatedAt != null ? b.updatedAt : this.createdAt;
        this.items = List.copyOf(b.items);
    }

    public static Builder builder(UUID buyerId, UUID sellerId) {
        return new Builder(buyerId, sellerId);
    }

    public Order transitionTo(OrderStatus target, Role actorRole, String reason) {
        OrderStateMachine.validateTransition(this.status, target, actorRole, reason);
        return new Builder(this.buyerId, this.sellerId)
                .id(this.id)
                .buyerName(this.buyerName)
                .sellerName(this.sellerName)
                .status(target)
                .note(this.note)
                .submissionToken(this.submissionToken)
                .version(this.version)
                .createdAt(this.createdAt)
                .updatedAt(Instant.now())
                .items(this.items)
                .build();
    }

    public UUID id() { return id; }
    public UUID buyerId() { return buyerId; }
    public String buyerName() { return buyerName; }
    public UUID sellerId() { return sellerId; }
    public String sellerName() { return sellerName; }
    public OrderStatus status() { return status; }
    public BigDecimal totalAmount() { return totalAmount; }
    public String note() { return note; }
    public String submissionToken() { return submissionToken; }
    public long version() { return version; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }
    public List<OrderItem> items() { return items; }

    public static final class Builder {
        private UUID id;
        private final UUID buyerId;
        private String buyerName;
        private final UUID sellerId;
        private String sellerName;
        private OrderStatus status = OrderStatus.PENDING;
        private String note;
        private String submissionToken;
        private long version = 0L;
        private Instant createdAt;
        private Instant updatedAt;
        private List<OrderItem> items = new ArrayList<>();

        private Builder(UUID buyerId, UUID sellerId) {
            this.buyerId = Objects.requireNonNull(buyerId, "buyerId is required");
            this.sellerId = Objects.requireNonNull(sellerId, "sellerId is required");
        }

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder buyerName(String buyerName) { this.buyerName = buyerName; return this; }
        public Builder sellerName(String sellerName) { this.sellerName = sellerName; return this; }
        public Builder status(OrderStatus status) { this.status = status; return this; }
        public Builder note(String note) { this.note = note; return this; }
        public Builder submissionToken(String submissionToken) { this.submissionToken = submissionToken; return this; }
        public Builder version(long version) { this.version = version; return this; }
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(Instant updatedAt) { this.updatedAt = updatedAt; return this; }
        public Builder items(List<OrderItem> items) { this.items = new ArrayList<>(items); return this; }

        public Order build() {
            if (buyerId.equals(sellerId)) {
                throw new ValidationException("A buyer cannot place an order for their own products.");
            }
            if (items == null || items.isEmpty()) {
                throw new ValidationException("An order must contain at least one item.");
            }
            for (OrderItem item : items) {
                if (item.productSellerId() != null && !item.productSellerId().equals(sellerId)) {
                    throw new ValidationException("All items in a purchase request must belong to the same seller.");
                }
            }
            BigDecimal computedTotal = PricingCalculator.orderTotal(items);
            return new Order(this, computedTotal);
        }
    }
}
