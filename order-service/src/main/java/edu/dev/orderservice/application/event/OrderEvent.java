package edu.dev.orderservice.application.event;

import edu.dev.orderservice.domain.enums.OrderStatus;
import edu.dev.orderservice.domain.enums.OrderType;
import edu.dev.orderservice.domain.model.Order;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public record OrderEvent(

        UUID eventId,
        Integer eventVersion,
        OrderEventType eventType,
        OffsetDateTime occurredAt,
        String source,

        UUID orderId,
        UUID investorId,
        UUID portfolioId,
        UUID assetId,

        String ticker,
        OrderType orderType,
        OrderStatus status,

        BigDecimal quantity,
        BigDecimal unitPrice,
        BigDecimal totalAmount,

        String failureReason
) {
    public static OrderEvent from(
            Order order,
            OrderEventType eventType
    ){

        return new OrderEvent(
                UUID.randomUUID(),
                1,
                eventType,
                OffsetDateTime.now(ZoneOffset.UTC),
                "order-service",

                order.getId(),
                order.getInvestorId(),
                order.getPortfolioId(),
                order.getAssetId(),

                order.getTicker(),
                order.getOrderType(),
                order.getStatus(),

                order.getQuantity(),
                order.getUnitPrice(),
                order.getTotalAmount(),

                order.getFailureReason()
        );
    }
}
