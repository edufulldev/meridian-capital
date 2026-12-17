package edu.dev.orderservice.domain.model;

import edu.dev.orderservice.domain.enums.OrderStatus;
import edu.dev.orderservice.domain.exception.ValidationException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderStatusHistory {

    private final UUID id;
    private final UUID orderId;
    private final OrderStatus previousStatus;
    private final OrderStatus newStatus;
    private final String reason;
    private final OffsetDateTime createdAt;

    public static OrderStatusHistory create(
            UUID orderId,
            OrderStatus previousStatus,
            OrderStatus newStatus,
            String reason) {

        if (orderId == null) {
            throw new ValidationException("Identificador da ordem é obrigatório");
        }

        if (newStatus == null) {
            throw new ValidationException("Novo status é obrigatório");
        }

        if (previousStatus == newStatus) {
            throw new ValidationException("O novo status deve ser diferente do anterior");
        }

        if (!isValidTransition(previousStatus, newStatus)) {
            throw new ValidationException(
                    "Transição de status inválida: "
                            + previousStatus + " -> " + newStatus);
        }

        if (reason != null && reason.trim().length() > 500) {
            throw new ValidationException("Motivo deve possuir até 500 caracteres");
        }

        String normalizedReason = reason == null || reason.isBlank()
                ? null
                : reason.trim();

        return new OrderStatusHistory(
                UUID.randomUUID(),
                orderId,
                previousStatus,
                newStatus,
                normalizedReason,
                OffsetDateTime.now(ZoneOffset.UTC)
        );
    }

    public static OrderStatusHistory restore(
            UUID id,
            UUID orderId,
            OrderStatus previousStatus,
            OrderStatus newStatus,
            String reason,
            OffsetDateTime createdAt) {

        return new OrderStatusHistory(
                id,
                orderId,
                previousStatus,
                newStatus,
                reason,
                createdAt
        );
    }

    private static boolean isValidTransition(OrderStatus previousStatus, OrderStatus newStatus) {

        if (previousStatus == null) {
            return newStatus == OrderStatus.PENDING;
        }

        return switch (previousStatus) {

            case PENDING ->
                    newStatus == OrderStatus.VALIDATED ||
                            newStatus == OrderStatus.REJECTED ||
                            newStatus == OrderStatus.CANCELLED;

            case VALIDATED ->
                    newStatus == OrderStatus.PROCESSING ||
                            newStatus == OrderStatus.CANCELLED ||
                            newStatus == OrderStatus.REJECTED;

            case PROCESSING ->
                    newStatus == OrderStatus.EXECUTED ||
                            newStatus == OrderStatus.FAILED;
            case EXECUTED, CANCELLED, REJECTED, FAILED -> false;
        };
    }
}
