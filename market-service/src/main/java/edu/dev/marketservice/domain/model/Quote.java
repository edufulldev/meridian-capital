package edu.dev.marketservice.domain.model;

import edu.dev.marketservice.domain.exception.InvalidQuoteException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Quote {

    private final UUID id;
    private final UUID assetId;
    private final BigDecimal price;
    private final OffsetDateTime quotedAt;
    private final OffsetDateTime createdAt;

    public static Quote create(
            UUID assetId,
            BigDecimal price,
            OffsetDateTime quotedAt) {

        validate(assetId, price, quotedAt);

        return new Quote(
                UUID.randomUUID(),
                assetId,
                price.setScale(8, RoundingMode.UNNECESSARY),
                quotedAt.withOffsetSameInstant(ZoneOffset.UTC)
                        .truncatedTo(ChronoUnit.MICROS),
                OffsetDateTime.now(ZoneOffset.UTC)
        );
    }

    public static Quote restore(
            UUID id,
            UUID assetId,
            BigDecimal price,
            OffsetDateTime quotedAt,
            OffsetDateTime createdAt) {

        return new Quote(
                id,
                assetId,
                price,
                quotedAt,
                createdAt
        );
    }

    public BigDecimal calculatePercentageChange(BigDecimal previousPrice) {

        if (previousPrice == null || previousPrice.signum() <= 0) {

            throw new InvalidQuoteException("Preço anterior inválido");
        }
        return price.subtract(previousPrice)
                .multiply(BigDecimal.valueOf(100))
                .divide(previousPrice, 4, RoundingMode.HALF_UP);
    }

    private static void validate(
            UUID assetId,
            BigDecimal price,
            OffsetDateTime quotedAt) {

        if (assetId == null) {
            throw new InvalidQuoteException("Identificador do ativo é obrigatório");
        }
        if (price == null || price.signum() <= 0) {
            throw new InvalidQuoteException("O preço deve ser maior que zero");
        }
        BigDecimal normalizedPrice = price.stripTrailingZeros();

        if (normalizedPrice.scale() > 8 || normalizedPrice.precision()
                - normalizedPrice.scale() > 11) {

            throw new InvalidQuoteException("Preço excede a precisão permitida");
        }
        if (quotedAt == null) {
            throw new InvalidQuoteException("Data da cotação é obrigatória");
        }

        if (quotedAt.isAfter(OffsetDateTime.now(ZoneOffset.UTC))) {
            throw new InvalidQuoteException("A data da cotação não pode ser futura");
        }
    }
}
