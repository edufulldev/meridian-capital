package edu.dev.orderservice.application.dto.response;

import edu.dev.orderservice.domain.enums.OrderStatus;
import edu.dev.orderservice.domain.enums.OrderType;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record OrderResponse(

        UUID id,
        UUID investorId,
        UUID portfolioId,
        UUID assetId,
        String ticker,
        OrderType orderType,
        OrderStatus status,
        BigDecimal quantity,
        BigDecimal unitPrice,
        BigDecimal totalAmount,
        String failureReason,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        OffsetDateTime executedAt

) {
}
