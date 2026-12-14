package com.agrilink.backend.application.event;

import com.agrilink.backend.application.event.DomainEvents.*;
import com.agrilink.backend.application.service.NotificationService;
import com.agrilink.common.enums.NotificationType;
import com.agrilink.common.enums.OrderStatus;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Observer listener that creates notifications asynchronously AFTER the originating transaction commits.
 */
@Component
public class NotificationListener {
    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);
    private final NotificationService notificationService;

    public NotificationListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Async("agrilinkTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onOrderPlaced(OrderPlacedEvent event) {
        try {
            notificationService.create(
                    event.sellerId(),
                    NotificationType.ORDER_PLACED,
                    "New purchase request received",
                    "Order #" + shortId(event.orderId()) + " for ETB " + event.totalAmount() + " is awaiting your review.",
                    "ORDER",
                    event.orderId()
            );
        } catch (Exception ex) {
            log.warn("Failed to persist post-commit notification for order {}: {}", event.orderId(), ex.getMessage());
        }
    }

    @Async("agrilinkTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onOrderStatusChanged(OrderStatusChangedEvent event) {
        try {
            UUID recipient = event.changedBy().equals(event.sellerId()) ? event.buyerId() : event.sellerId();
            if (event.newStatus() == OrderStatus.CANCELLED && event.changedBy().equals(event.buyerId())) {
                recipient = event.sellerId();
            } else if (event.newStatus() == OrderStatus.CANCELLED && !event.changedBy().equals(event.sellerId())) {
                // Admin cancellation notifies both buyer and seller
                notificationService.create(event.buyerId(), NotificationType.ORDER_STATUS_CHANGED,
                        "Order status updated", "Order #" + shortId(event.orderId()) + " is now " + event.newStatus() + ".",
                        "ORDER", event.orderId());
                notificationService.create(event.sellerId(), NotificationType.ORDER_STATUS_CHANGED,
                        "Order status updated", "Order #" + shortId(event.orderId()) + " is now " + event.newStatus() + ".",
                        "ORDER", event.orderId());
                return;
            }
            notificationService.create(
                    recipient,
                    NotificationType.ORDER_STATUS_CHANGED,
                    "Order status updated",
                    "Order #" + shortId(event.orderId()) + " transitioned to " + event.newStatus() + ".",
                    "ORDER",
                    event.orderId()
            );
        } catch (Exception ex) {
            log.warn("Failed to persist status notification for order {}: {}", event.orderId(), ex.getMessage());
        }
    }

    @Async("agrilinkTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onLowStock(LowStockEvent event) {
        try {
            notificationService.create(
                    event.sellerId(),
                    NotificationType.LOW_STOCK,
                    "Low stock alert: " + event.productName(),
                    "Remaining quantity for " + event.productName() + " is " + event.remainingQuantity() + ".",
                    "PRODUCT",
                    event.productId()
            );
        } catch (Exception ex) {
            log.warn("Failed to persist low-stock notification for product {}: {}", event.productId(), ex.getMessage());
        }
    }

    @Async("agrilinkTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onProductModerated(ProductModeratedEvent event) {
        try {
            notificationService.create(
                    event.sellerId(),
                    NotificationType.PRODUCT_MODERATED,
                    "Product listing status updated",
                    "Your listing '" + event.productName() + "' is now " + event.newStatus() + ".",
                    "PRODUCT",
                    event.productId()
            );
        } catch (Exception ex) {
            log.warn("Failed to persist moderation notification for product {}: {}", event.productId(), ex.getMessage());
        }
    }

    @Async("agrilinkTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onUserStatusChanged(UserStatusChangedEvent event) {
        try {
            notificationService.create(
                    event.userId(),
                    NotificationType.ACCOUNT_UPDATED,
                    "Account status updated",
                    "Your account status has been updated to " + event.newStatus() + ".",
                    "USER",
                    event.userId()
            );
        } catch (Exception ex) {
            log.warn("Failed to persist account notification for user {}: {}", event.userId(), ex.getMessage());
        }
    }

    private String shortId(UUID id) {
        return id.toString().substring(0, 8);
    }
}
