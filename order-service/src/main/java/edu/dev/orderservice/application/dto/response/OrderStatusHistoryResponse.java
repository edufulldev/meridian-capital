package edu.dev.orderservice.application.dto.response;

import edu.dev.orderservice.domain.enums.OrderStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record OrderStatusHistoryResponse(

        UUID id,
        UUID orderId,
        OrderStatus previousStatus,
        OrderStatus newStatus,
        String reason,
        OffsetDateTime createdAt
) {
}
