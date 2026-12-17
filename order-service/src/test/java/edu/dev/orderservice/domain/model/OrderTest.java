package edu.dev.orderservice.domain.model;

import edu.dev.orderservice.domain.enums.OrderStatus;
import edu.dev.orderservice.domain.enums.OrderType;
import edu.dev.orderservice.domain.exception.ConflictException;
import edu.dev.orderservice.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

    private final UUID investorId = UUID.randomUUID();
    private final UUID portfolioId = UUID.randomUUID();
    private final UUID assetId = UUID.randomUUID();

    private Order createOrder() {
        return Order.create(
                investorId,
                portfolioId,
                assetId,
                "PETR4",
                OrderType.BUY,
                new BigDecimal("100"),
                new BigDecimal("38.50")
        );
    }

    @Test
    void shouldCreateBuyOrder() {

        Order order = createOrder();

        assertThat(order.getId()).isNotNull();
        assertThat(order.getInvestorId()).isEqualTo(investorId);
        assertThat(order.getPortfolioId()).isEqualTo(portfolioId);
        assertThat(order.getAssetId()).isEqualTo(assetId);
        assertThat(order.getTicker()).isEqualTo("PETR4");
        assertThat(order.getOrderType()).isEqualTo(OrderType.BUY);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.getCreatedAt()).isNotNull();
        assertThat(order.getUpdatedAt()).isNotNull();
        assertThat(order.getExecutedAt()).isNull();
        assertThat(order.getVersion()).isNull();
        assertThat(order.isBuy()).isTrue();
        assertThat(order.isSell()).isFalse();
    }

    @Test
    void shouldCreateSellOrder() {

        Order order = Order.create(
                investorId,
                portfolioId,
                assetId,
                "PETR4",
                OrderType.SELL,
                new BigDecimal("50"),
                new BigDecimal("38.50")
        );

        assertThat(order.isSell()).isTrue();
        assertThat(order.isBuy()).isFalse();
        assertThat(order.getTotalAmount())
                .isEqualByComparingTo("1925.00");
    }

    @Test
    void shouldCalculateTotalAmount() {

        Order order = createOrder();

        assertThat(order.getTotalAmount())
                .isEqualByComparingTo("3850.00");
    }

    @Test
    void shouldRoundTotalAmount() {

        Order order = Order.create(
                investorId,
                portfolioId,
                assetId,
                "PETR4",
                OrderType.BUY,
                BigDecimal.ONE,
                new BigDecimal("10.125")
        );

        assertThat(order.getTotalAmount())
                .isEqualByComparingTo("10.13");
    }

    @Test
    void shouldNormalizeTicker() {

        Order order = Order.create(
                investorId,
                portfolioId,
                assetId,
                " petr4 ",
                OrderType.BUY,
                BigDecimal.ONE,
                BigDecimal.TEN
        );

        assertThat(order.getTicker()).isEqualTo("PETR4");
    }

    @Test
    void shouldRejectNullInvestor() {

        assertThatThrownBy(() -> Order.create(
                null,
                portfolioId,
                assetId,
                "PETR4",
                OrderType.BUY,
                BigDecimal.ONE,
                BigDecimal.TEN
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectInvalidTicker() {

        assertThatThrownBy(() -> Order.create(
                investorId,
                portfolioId,
                assetId,
                " ",
                OrderType.BUY,
                BigDecimal.ONE,
                BigDecimal.TEN
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectNullOrderType() {

        assertThatThrownBy(() -> Order.create(
                investorId,
                portfolioId,
                assetId,
                "PETR4",
                null,
                BigDecimal.ONE,
                BigDecimal.TEN
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectZeroQuantity() {

        assertThatThrownBy(() -> Order.create(
                investorId,
                portfolioId,
                assetId,
                "PETR4",
                OrderType.BUY,
                BigDecimal.ZERO,
                BigDecimal.TEN
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectNegativeQuantity() {

        assertThatThrownBy(() -> Order.create(
                investorId,
                portfolioId,
                assetId,
                "PETR4",
                OrderType.BUY,
                new BigDecimal("-10"),
                BigDecimal.TEN
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectNegativeUnitPrice() {

        assertThatThrownBy(() -> Order.create(
                investorId,
                portfolioId,
                assetId,
                "PETR4",
                OrderType.BUY,
                BigDecimal.ONE,
                new BigDecimal("-38.50")
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectInvalidPrecision() {

        assertThatThrownBy(() -> Order.create(
                investorId,
                portfolioId,
                assetId,
                "PETR4",
                OrderType.BUY,
                new BigDecimal("1.123456789"),
                BigDecimal.TEN
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectTotalAmountRoundedToZero() {

        assertThatThrownBy(() -> Order.create(
                investorId,
                portfolioId,
                assetId,
                "PETR4",
                OrderType.BUY,
                new BigDecimal("0.00000001"),
                BigDecimal.ONE
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectTotalAmountOverflow() {

        assertThatThrownBy(() -> Order.create(
                investorId,
                portfolioId,
                assetId,
                "PETR4",
                OrderType.BUY,
                new BigDecimal("99999999999"),
                new BigDecimal("99999999999")
        )).isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldValidateOrder() {

        Order order = createOrder();

        order.validate();

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.VALIDATED);
    }

    @Test
    void shouldStartProcessing() {

        Order order = createOrder();

        order.validate();
        order.startProcessing();

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.PROCESSING);
    }

    @Test
    void shouldExecuteOrder() {

        Order order = createOrder();

        order.validate();
        order.startProcessing();
        order.execute();

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.EXECUTED);

        assertThat(order.getExecutedAt()).isNotNull();
        assertThat(order.isTerminal()).isTrue();
    }

    @Test
    void shouldCancelPendingOrder() {

        Order order = createOrder();

        order.cancel();

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.CANCELLED);

        assertThat(order.isTerminal()).isTrue();
    }

    @Test
    void shouldCancelValidatedOrder() {

        Order order = createOrder();

        order.validate();
        order.cancel();

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void shouldRejectPendingOrder() {

        Order order = createOrder();

        order.reject("Saldo insuficiente");

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.REJECTED);

        assertThat(order.getFailureReason())
                .isEqualTo("Saldo insuficiente");
    }

    @Test
    void shouldRejectValidatedOrder() {

        Order order = createOrder();

        order.validate();
        order.reject("Ativo indisponível");

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.REJECTED);
    }

    @Test
    void shouldFailProcessingOrder() {

        Order order = createOrder();

        order.validate();
        order.startProcessing();
        order.fail("Liquidação rejeitada");

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.FAILED);

        assertThat(order.getFailureReason())
                .isEqualTo("Liquidação rejeitada");

        assertThat(order.isTerminal()).isTrue();
    }

    @Test
    void shouldNotExecutePendingOrder() {

        Order order = createOrder();

        assertThatThrownBy(order::execute)
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void shouldNotProcessPendingOrder() {

        Order order = createOrder();

        assertThatThrownBy(order::startProcessing)
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void shouldNotCancelProcessingOrder() {

        Order order = createOrder();

        order.validate();
        order.startProcessing();

        assertThatThrownBy(order::cancel)
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void shouldNotCancelExecutedOrder() {

        Order order = createOrder();

        order.validate();
        order.startProcessing();
        order.execute();

        assertThatThrownBy(order::cancel)
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void shouldNotValidateCancelledOrder() {

        Order order = createOrder();

        order.cancel();

        assertThatThrownBy(order::validate)
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void shouldNotFailPendingOrder() {

        Order order = createOrder();

        assertThatThrownBy(() -> order.fail("Falha"))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void shouldRejectEmptyFailureReason() {

        Order order = createOrder();

        assertThatThrownBy(() -> order.reject(" "))
                .isInstanceOf(ValidationException.class);

        assertThat(order.getStatus())
                .isEqualTo(OrderStatus.PENDING);
    }

    @Test
    void shouldIdentifyCancellableOrder() {

        Order order = createOrder();

        assertThat(order.canBeCancelled()).isTrue();

        order.validate();

        assertThat(order.canBeCancelled()).isTrue();

        order.startProcessing();

        assertThat(order.canBeCancelled()).isFalse();
    }

    @Test
    void shouldIdentifyNonTerminalOrder() {

        Order order = createOrder();

        assertThat(order.isTerminal()).isFalse();

        order.validate();

        assertThat(order.isTerminal()).isFalse();

        order.startProcessing();

        assertThat(order.isTerminal()).isFalse();
    }
}