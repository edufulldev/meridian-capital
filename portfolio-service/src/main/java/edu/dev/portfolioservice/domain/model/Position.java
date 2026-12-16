package edu.dev.portfolioservice.domain.model;

import edu.dev.portfolioservice.domain.exception.ConflictException;
import edu.dev.portfolioservice.domain.exception.ValidationException;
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
public class Position {

    private UUID id;
    private UUID portfolioId;
    private UUID assetId;
    private String ticker;
    private BigDecimal quantity;
    private BigDecimal averagePrice;
    private Long version;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public static Position create(UUID portfolioId, UUID assetId, String ticker) {

        if (portfolioId == null || assetId == null) {
            throw new ValidationException("Carteira e ativo são obrigatórios");
        }

        if (ticker == null || ticker.isBlank() || ticker.trim().length() > 20) {

            throw new ValidationException("Ticker inválido");
        }

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        return new Position(
                UUID.randomUUID(),
                portfolioId,
                assetId,
                ticker.trim().toUpperCase(Locale.ROOT),
                BigDecimal.valueOf(0, 8),
                BigDecimal.valueOf(0, 8),
                null,
                now,
                now
        );
    }

    public static Position restore(
            UUID id,
            UUID portfolioId,
            UUID assetId,
            String ticker,
            BigDecimal quantity,
            BigDecimal averagePrice,
            Long version,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {

        return new Position(
                id,
                portfolioId,
                assetId,
                ticker,
                quantity,
                averagePrice,
                version,
                createdAt,
                updatedAt
        );
    }

    public void buy(BigDecimal amount, BigDecimal price) {

        amount = validateValue(amount, "Quantidade");
        price = validateValue(price, "Preço");

        BigDecimal newQuantity = quantity.add(amount);

        if (newQuantity.precision() > 19) {
            throw new ConflictException("Limite máximo de quantidade excedido");
        }

        BigDecimal currentCost = quantity.multiply(averagePrice);
        BigDecimal purchaseCost = amount.multiply(price);
        BigDecimal newAveragePrice = currentCost
                .add(purchaseCost)
                .divide(newQuantity, 8, RoundingMode.HALF_UP);

        quantity = newQuantity;
        averagePrice = newAveragePrice;

        updateTimestamp();
    }

    public void sell(BigDecimal amount) {

        amount = validateValue(amount, "Quantidade");

        if (quantity.compareTo(amount) < 0) {
            throw new ConflictException("Quantidade de ativos insuficiente");
        }

        quantity = quantity.subtract(amount);

        if (quantity.signum() == 0) {
            averagePrice = BigDecimal.valueOf(0, 8);
        }

        updateTimestamp();
    }

    public BigDecimal getInvestedValue() {

        return quantity.multiply(averagePrice).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateMarketValue(BigDecimal currentPrice) {

        currentPrice = validateValue(currentPrice, "Preço atual");

        return quantity.multiply(currentPrice).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateProfitLoss(BigDecimal currentPrice) {

        return calculateMarketValue(currentPrice).subtract(getInvestedValue());
    }

    public BigDecimal calculateProfitLossPercentage(BigDecimal currentPrice) {

        currentPrice = validateValue(currentPrice, "Preço atual");

        if (quantity.signum() == 0 || averagePrice.signum() == 0) {

            return BigDecimal.valueOf(0, 4);
        }

        return currentPrice.subtract(averagePrice)
                .multiply(BigDecimal.valueOf(100))
                .divide(averagePrice, 4, RoundingMode.HALF_UP);
    }

    public boolean isEmpty() {

        return quantity.signum() == 0;
    }

    private BigDecimal validateValue(BigDecimal value, String field) {

        if (value == null || value.signum() <= 0) {
            throw new ValidationException(field + " deve ser maior que zero");
        }

        BigDecimal normalized = value.stripTrailingZeros();

        if (normalized.scale() > 8
                || normalized.precision() - normalized.scale() > 11) {

            throw new ValidationException(field + " fora dos limites permitidos");
        }

        return value.setScale(8, RoundingMode.UNNECESSARY);
    }
    private void updateTimestamp() {

        updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }
}
