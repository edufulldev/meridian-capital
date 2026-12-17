package edu.dev.orderservice.domain.model;

import edu.dev.orderservice.domain.enums.OrderStatus;
import edu.dev.orderservice.domain.enums.OrderType;
import edu.dev.orderservice.domain.exception.ConflictException;
import edu.dev.orderservice.domain.exception.ValidationException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.UUID;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Order {

    private UUID id;
    private UUID investorId;
    private UUID portfolioId;
    private UUID assetId;
    private String ticker;
    private OrderType orderType;
    private OrderStatus status;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private String failureReason;
    private Long version;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private OffsetDateTime executedAt;

    public static Order create(
            UUID investorId,
            UUID portfolioId,
            UUID assetId,
            String ticker,
            OrderType orderType,
            BigDecimal quantity,
            BigDecimal unitPrice) {

        if (investorId == null || portfolioId == null || assetId == null) {

            throw new ValidationException("Investidor, carteira e ativo são obrigatórios");
        }

        if (ticker == null || ticker.isBlank() || ticker.trim().length() > 20) {

            throw new ValidationException("Ticker inválido");
        }

        if (orderType == null) {
            throw new ValidationException("Tipo da ordem é obrigatório");
        }

        quantity = validateValue(quantity, "Quantidade");
        unitPrice = validateValue(unitPrice, "Preço unitário");

        BigDecimal totalAmount = quantity
                .multiply(unitPrice)
                .setScale(2, RoundingMode.HALF_UP);

        if (totalAmount.signum() <= 0 ||
                totalAmount.precision() > 19) {

            throw new ValidationException("Valor total da ordem fora dos limites permitidos");
        }

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        return new Order(
                UUID.randomUUID(),
                investorId,
                portfolioId,
                assetId,
                ticker.trim().toUpperCase(Locale.ROOT),
                orderType,
                OrderStatus.PENDING,
                quantity,
                unitPrice,
                totalAmount,
                null,
                null,
                now,
                now,
                null
        );
    }

    public static Order restore(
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
            Long version,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt,
            OffsetDateTime executedAt) {

        return new Order(
                id,
                investorId,
                portfolioId,
                assetId,
                ticker,
                orderType,
                status,
                quantity,
                unitPrice,
                totalAmount,
                failureReason,
                version,
                createdAt,
                updatedAt,
                executedAt
        );
    }

    public void validate() {

        requireStatus(OrderStatus.PENDING);

        this.status = OrderStatus.VALIDATED;
        updateTimestamp();
    }

    public void startProcessing() {

        requireStatus(OrderStatus.VALIDATED);

        this.status = OrderStatus.PROCESSING;
        updateTimestamp();
    }

    public void execute() {

        requireStatus(OrderStatus.PROCESSING);

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        this.status = OrderStatus.EXECUTED;
        this.executedAt = now;
        this.updatedAt = now;
    }

    public void cancel() {

        if (!canBeCancelled()) {
            throw new ConflictException(
                    "A ordem não pode ser cancelada no status: "
                            + status);
        }

        this.status = OrderStatus.CANCELLED;
        updateTimestamp();
    }

    public void reject(String reason) {

        if (status != OrderStatus.PENDING &&
                status != OrderStatus.VALIDATED) {

            throw new ConflictException("A ordem não pode ser rejeitada no status: " + status);
        }

        this.failureReason = validateReason(reason);
        this.status = OrderStatus.REJECTED;

        updateTimestamp();
    }

    public void fail(String reason) {

        requireStatus(OrderStatus.PROCESSING);

        this.failureReason = validateReason(reason);
        this.status = OrderStatus.FAILED;

        updateTimestamp();
    }

    public boolean isBuy() {
        return orderType == OrderType.BUY;
    }

    public boolean isSell() {
        return orderType == OrderType.SELL;
    }

    public boolean canBeCancelled() {

        return status == OrderStatus.PENDING ||
                status == OrderStatus.VALIDATED;
    }

    public boolean isTerminal() {

        return switch (status) {
            case EXECUTED, CANCELLED, REJECTED, FAILED -> true;
            default -> false;
        };
    }

    private void requireStatus(OrderStatus expected) {

        if (this.status != expected) {

            throw new ConflictException(
                    "Status inválido para a operação. Atual: "
                            + status + ", esperado: " + expected);
        }
    }

    private static BigDecimal validateValue(
            BigDecimal value,
            String field) {

        if (value == null || value.signum() <= 0) {

            throw new ValidationException(field + " deve ser maior que zero");
        }

        BigDecimal normalized = value.stripTrailingZeros();

        if (normalized.scale() > 8 || normalized.precision() - normalized.scale() > 11) {

            throw new ValidationException(field + " fora dos limites permitidos");
        }

        return value.setScale(8, RoundingMode.UNNECESSARY);
    }

    private static String validateReason(String reason) {

        if (reason == null || reason.isBlank() || reason.trim().length() > 500) {

            throw new ValidationException("Motivo deve possuir entre 1 e 500 caracteres");
        }

        return reason.trim();
    }

    private void updateTimestamp() {

        this.updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }
}