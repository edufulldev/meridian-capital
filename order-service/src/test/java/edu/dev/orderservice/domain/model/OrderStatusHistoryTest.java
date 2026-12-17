package edu.dev.orderservice.domain.model;

import edu.dev.orderservice.domain.enums.OrderStatus;
import edu.dev.orderservice.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderStatusHistoryTest {

    private final UUID orderId = UUID.randomUUID();

    @Test
    void shouldCreateInitialHistory() {

        var history = OrderStatusHistory.create(
                orderId,
                null,
                OrderStatus.PENDING,
                "Ordem criada"
        );

        assertThat(history.getId()).isNotNull();
        assertThat(history.getOrderId()).isEqualTo(orderId);
        assertThat(history.getPreviousStatus()).isNull();
        assertThat(history.getNewStatus())
                .isEqualTo(OrderStatus.PENDING);
        assertThat(history.getReason()).isEqualTo("Ordem criada");
        assertThat(history.getCreatedAt()).isNotNull();
    }

    @Test
    void shouldRegisterValidation() {

        var history = OrderStatusHistory.create(
                orderId,
                OrderStatus.PENDING,
                OrderStatus.VALIDATED,
                "Ordem validada"
        );

        assertThat(history.getPreviousStatus())
                .isEqualTo(OrderStatus.PENDING);

        assertThat(history.getNewStatus())
                .isEqualTo(OrderStatus.VALIDATED);
    }

    @Test
    void shouldRegisterProcessing() {

        var history = OrderStatusHistory.create(
                orderId,
                OrderStatus.VALIDATED,
                OrderStatus.PROCESSING,
                "Processamento iniciado"
        );

        assertThat(history.getNewStatus())
                .isEqualTo(OrderStatus.PROCESSING);
    }

    @Test
    void shouldRegisterExecution() {

        var history = OrderStatusHistory.create(
                orderId,
                OrderStatus.PROCESSING,
                OrderStatus.EXECUTED,
                "Ordem executada"
        );

        assertThat(history.getNewStatus())
                .isEqualTo(OrderStatus.EXECUTED);
    }

    @Test
    void shouldRegisterPendingCancellation() {

        var history = OrderStatusHistory.create(
                orderId,
                OrderStatus.PENDING,
                OrderStatus.CANCELLED,
                "Cancelamento solicitado"
        );

        assertThat(history.getNewStatus())
                .isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void shouldRegisterValidatedCancellation() {

        var history = OrderStatusHistory.create(
                orderId,
                OrderStatus.VALIDATED,
                OrderStatus.CANCELLED,
                "Cancelamento solicitado"
        );

        assertThat(history.getNewStatus())
                .isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void shouldRegisterPendingRejection() {

        var history = OrderStatusHistory.create(
                orderId,
                OrderStatus.PENDING,
                OrderStatus.REJECTED,
                "Saldo insuficiente"
        );

        assertThat(history.getNewStatus())
                .isEqualTo(OrderStatus.REJECTED);

        assertThat(history.getReason())
                .isEqualTo("Saldo insuficiente");
    }

    @Test
    void shouldRegisterValidatedRejection() {

        var history = OrderStatusHistory.create(
                orderId,
                OrderStatus.VALIDATED,
                OrderStatus.REJECTED,
                "Ativo indisponível"
        );

        assertThat(history.getNewStatus())
                .isEqualTo(OrderStatus.REJECTED);
    }

    @Test
    void shouldRegisterFailure() {

        var history = OrderStatusHistory.create(
                orderId,
                OrderStatus.PROCESSING,
                OrderStatus.FAILED,
                "Liquidação rejeitada"
        );

        assertThat(history.getNewStatus())
                .isEqualTo(OrderStatus.FAILED);
    }

    @Test
    void shouldRejectNullOrderId() {

        assertThatThrownBy(() -> OrderStatusHistory.create(
                null,
                null,
                OrderStatus.PENDING,
                "Ordem criada"
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectNullNewStatus() {

        assertThatThrownBy(() -> OrderStatusHistory.create(
                orderId,
                OrderStatus.PENDING,
                null,
                "Status inválido"
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectSameStatus() {

        assertThatThrownBy(() -> OrderStatusHistory.create(
                orderId,
                OrderStatus.PENDING,
                OrderStatus.PENDING,
                "Status repetido"
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectInvalidInitialStatus() {

        assertThatThrownBy(() -> OrderStatusHistory.create(
                orderId,
                null,
                OrderStatus.EXECUTED,
                "Transição inválida"
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectInvalidTransition() {

        assertThatThrownBy(() -> OrderStatusHistory.create(
                orderId,
                OrderStatus.PENDING,
                OrderStatus.EXECUTED,
                "Transição inválida"
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectTransitionFromTerminalStatus() {

        assertThatThrownBy(() -> OrderStatusHistory.create(
                orderId,
                OrderStatus.EXECUTED,
                OrderStatus.CANCELLED,
                "Cancelamento inválido"
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectReasonAboveMaximumLength() {

        assertThatThrownBy(() -> OrderStatusHistory.create(
                orderId,
                null,
                OrderStatus.PENDING,
                "A".repeat(501)
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldNormalizeReason() {

        var history = OrderStatusHistory.create(
                orderId,
                null,
                OrderStatus.PENDING,
                "  Ordem criada  "
        );

        assertThat(history.getReason())
                .isEqualTo("Ordem criada");
    }

    @Test
    void shouldAcceptNullReason() {

        var history = OrderStatusHistory.create(
                orderId,
                null,
                OrderStatus.PENDING,
                null
        );

        assertThat(history.getReason()).isNull();
    }

    @Test
    void shouldNormalizeBlankReasonToNull() {

        var history = OrderStatusHistory.create(
                orderId,
                null,
                OrderStatus.PENDING,
                "   "
        );

        assertThat(history.getReason()).isNull();
    }

    @Test
    void shouldRestoreHistory() {

        UUID id = UUID.randomUUID();

        OffsetDateTime createdAt =
                OffsetDateTime.now(ZoneOffset.UTC);

        var history = OrderStatusHistory.restore(
                id,
                orderId,
                OrderStatus.PROCESSING,
                OrderStatus.EXECUTED,
                "Ordem executada",
                createdAt
        );

        assertThat(history.getId()).isEqualTo(id);
        assertThat(history.getOrderId()).isEqualTo(orderId);

        assertThat(history.getPreviousStatus())
                .isEqualTo(OrderStatus.PROCESSING);

        assertThat(history.getNewStatus())
                .isEqualTo(OrderStatus.EXECUTED);

        assertThat(history.getReason())
                .isEqualTo("Ordem executada");

        assertThat(history.getCreatedAt())
                .isEqualTo(createdAt);
    }
}