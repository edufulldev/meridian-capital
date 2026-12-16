package edu.dev.portfolioservice.domain.model;

import edu.dev.portfolioservice.domain.exception.ConflictException;
import edu.dev.portfolioservice.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PositionTest {

    private Position position;

    @BeforeEach
    void setUp() {
        position = Position.create(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "PETR4"
        );
    }

    @Test
    void shouldCreatePosition() {

        assertThat(position.getId()).isNotNull();
        assertThat(position.getPortfolioId()).isNotNull();
        assertThat(position.getAssetId()).isNotNull();
        assertThat(position.getTicker()).isEqualTo("PETR4");
        assertThat(position.getQuantity()).isEqualByComparingTo("0");
        assertThat(position.getAveragePrice()).isEqualByComparingTo("0");
        assertThat(position.getVersion()).isNull();
        assertThat(position.isEmpty()).isTrue();
    }

    @Test
    void shouldRejectNullPortfolio() {

        assertThatThrownBy(() ->
                Position.create(null, UUID.randomUUID(), "PETR4"))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectNullAsset() {

        assertThatThrownBy(() ->
                Position.create(UUID.randomUUID(), null, "PETR4"))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectInvalidTicker() {

        assertThatThrownBy(() ->
                Position.create(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        " "
                ))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldNormalizeTicker() {

        Position result = Position.create(
                UUID.randomUUID(),
                UUID.randomUUID(),
                " petr4 "
        );

        assertThat(result.getTicker()).isEqualTo("PETR4");
    }

    @Test
    void shouldBuyAssets() {

        position.buy(
                new BigDecimal("100"),
                new BigDecimal("35.00")
        );

        assertThat(position.getQuantity())
                .isEqualByComparingTo("100");

        assertThat(position.getAveragePrice())
                .isEqualByComparingTo("35.00");

        assertThat(position.isEmpty()).isFalse();
    }

    @Test
    void shouldCalculateWeightedAveragePrice() {

        position.buy(
                new BigDecimal("100"),
                new BigDecimal("35.00")
        );

        position.buy(
                new BigDecimal("50"),
                new BigDecimal("38.00")
        );

        assertThat(position.getQuantity())
                .isEqualByComparingTo("150");

        assertThat(position.getAveragePrice())
                .isEqualByComparingTo("36.00");
    }

    @Test
    void shouldRejectNegativeQuantity() {

        assertThatThrownBy(() ->
                position.buy(
                        new BigDecimal("-10"),
                        new BigDecimal("35.00")
                ))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectZeroPrice() {

        assertThatThrownBy(() ->
                position.buy(
                        new BigDecimal("10"),
                        BigDecimal.ZERO
                ))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldRejectInvalidDecimalScale() {

        assertThatThrownBy(() ->
                position.buy(
                        new BigDecimal("0.123456789"),
                        new BigDecimal("35.00")
                ))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldSellAssets() {

        position.buy(
                new BigDecimal("100"),
                new BigDecimal("35.00")
        );

        position.sell(new BigDecimal("40"));

        assertThat(position.getQuantity())
                .isEqualByComparingTo("60");

        assertThat(position.getAveragePrice())
                .isEqualByComparingTo("35.00");
    }

    @Test
    void shouldRejectSaleWithInsufficientQuantity() {

        position.buy(
                new BigDecimal("100"),
                new BigDecimal("35.00")
        );

        assertThatThrownBy(() ->
                position.sell(new BigDecimal("150")))
                .isInstanceOf(ConflictException.class);

        assertThat(position.getQuantity())
                .isEqualByComparingTo("100");
    }

    @Test
    void shouldResetAveragePriceWhenPositionIsEmpty() {

        position.buy(
                new BigDecimal("100"),
                new BigDecimal("35.00")
        );

        position.sell(new BigDecimal("100"));

        assertThat(position.getQuantity())
                .isEqualByComparingTo("0");

        assertThat(position.getAveragePrice())
                .isEqualByComparingTo("0");

        assertThat(position.isEmpty()).isTrue();
    }

    @Test
    void shouldCalculateInvestedValue() {

        position.buy(
                new BigDecimal("100"),
                new BigDecimal("35.00")
        );

        assertThat(position.getInvestedValue())
                .isEqualByComparingTo("3500.00");
    }

    @Test
    void shouldCalculateMarketValue() {

        position.buy(
                new BigDecimal("100"),
                new BigDecimal("35.00")
        );

        assertThat(position.calculateMarketValue(
                new BigDecimal("42.00")))
                .isEqualByComparingTo("4200.00");
    }

    @Test
    void shouldCalculateProfit() {

        position.buy(
                new BigDecimal("100"),
                new BigDecimal("35.00")
        );

        assertThat(position.calculateProfitLoss(
                new BigDecimal("42.00")))
                .isEqualByComparingTo("700.00");
    }

    @Test
    void shouldCalculateLoss() {

        position.buy(
                new BigDecimal("100"),
                new BigDecimal("35.00")
        );

        assertThat(position.calculateProfitLoss(
                new BigDecimal("28.00")))
                .isEqualByComparingTo("-700.00");
    }

    @Test
    void shouldCalculateProfitPercentage() {

        position.buy(
                new BigDecimal("100"),
                new BigDecimal("35.00")
        );

        assertThat(position.calculateProfitLossPercentage(
                new BigDecimal("42.00")))
                .isEqualByComparingTo("20.0000");
    }

    @Test
    void shouldCalculateLossPercentage() {

        position.buy(
                new BigDecimal("100"),
                new BigDecimal("35.00")
        );

        assertThat(position.calculateProfitLossPercentage(
                new BigDecimal("28.00")))
                .isEqualByComparingTo("-20.0000");
    }

    @Test
    void shouldReturnZeroPercentageForEmptyPosition() {

        assertThat(position.calculateProfitLossPercentage(
                new BigDecimal("35.00")))
                .isEqualByComparingTo("0");
    }

    @Test
    void shouldRejectQuantityOverflow() {

        position.buy(
                new BigDecimal("99999999999.99999999"),
                new BigDecimal("35.00")
        );

        assertThatThrownBy(() ->
                position.buy(
                        new BigDecimal("0.00000001"),
                        new BigDecimal("35.00")
                ))
                .isInstanceOf(ConflictException.class);
    }
}