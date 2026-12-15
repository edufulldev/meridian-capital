package edu.dev.marketservice.domain.model;

import edu.dev.marketservice.domain.exception.InvalidQuoteException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

class QuoteTest {

    private Quote createQuote(String price) {

        return Quote.create(
                UUID.randomUUID(),
                new BigDecimal(price),
                OffsetDateTime.now().minusMinutes(1)
        );
    }
    @Test
    void shouldCreateQuoteSuccessfully() {

        UUID assetId = UUID.randomUUID();

        Quote quote = Quote.create(
                assetId,
                new BigDecimal("38.50"),
                OffsetDateTime.now().minusMinutes(1)
        );

        assertThat(quote.getId()).isNotNull();
        assertThat(quote.getAssetId()).isEqualTo(assetId);
        assertThat(quote.getPrice())
                .isEqualByComparingTo("38.50");
        assertThat(quote.getQuotedAt()).isNotNull();
        assertThat(quote.getCreatedAt()).isNotNull();
    }

    @Test
    void shouldRejectNullAssetId() {

        assertThatThrownBy(() -> Quote.create(
                null,
                new BigDecimal("38.50"),
                OffsetDateTime.now()
        )).isInstanceOf(InvalidQuoteException.class);
    }

    @Test
    void shouldRejectNullPrice() {

        assertThatThrownBy(() -> Quote.create(
                UUID.randomUUID(),
                null,
                OffsetDateTime.now()
        )).isInstanceOf(InvalidQuoteException.class);
    }

    @Test
    void shouldRejectZeroPrice() {

        assertThatThrownBy(() -> createQuote("0"))
                .isInstanceOf(InvalidQuoteException.class);
    }

    @Test
    void shouldRejectNegativePrice() {

        assertThatThrownBy(() -> createQuote("-10.50"))
                .isInstanceOf(InvalidQuoteException.class);
    }

    @Test
    void shouldRejectNullQuotedAt() {

        assertThatThrownBy(() -> Quote.create(
                UUID.randomUUID(),
                new BigDecimal("38.50"),
                null
        )).isInstanceOf(InvalidQuoteException.class);
    }

    @Test
    void shouldRejectFutureQuote() {

        assertThatThrownBy(() -> Quote.create(
                UUID.randomUUID(),
                new BigDecimal("38.50"),
                OffsetDateTime.now().plusDays(1)
        )).isInstanceOf(InvalidQuoteException.class);
    }

    @Test
    void shouldRejectExcessiveDecimalPrecision() {

        assertThatThrownBy(() -> createQuote("10.123456789"))
                .isInstanceOf(InvalidQuoteException.class);
    }

    @Test
    void shouldRejectExcessiveIntegerPrecision() {

        assertThatThrownBy(() -> createQuote("100000000000"))
                .isInstanceOf(InvalidQuoteException.class);
    }

    @Test
    void shouldNormalizePriceScale() {

        Quote quote = createQuote("38.50");

        assertThat(quote.getPrice().scale()).isEqualTo(8);
    }

    @Test
    void shouldNormalizeQuotedAtToUtc() {

        OffsetDateTime quotedAt = OffsetDateTime.parse(
                "2025-01-10T10:30:00.123456789-03:00"
        );

        Quote quote = Quote.create(
                UUID.randomUUID(),
                new BigDecimal("38.50"),
                quotedAt
        );

        assertThat(quote.getQuotedAt().getOffset())
                .isEqualTo(ZoneOffset.UTC);

        assertThat(quote.getQuotedAt())
                .isEqualTo(OffsetDateTime.parse(
                        "2025-01-10T13:30:00.123456Z"
                ));
    }

    @Test
    void shouldCalculatePositivePercentageChange() {

        Quote quote = createQuote("110.00");

        BigDecimal result = quote.calculatePercentageChange(
                new BigDecimal("100.00")
        );

        assertThat(result).isEqualByComparingTo("10.0000");
    }

    @Test
    void shouldCalculateNegativePercentageChange() {

        Quote quote = createQuote("90.00");

        BigDecimal result = quote.calculatePercentageChange(
                new BigDecimal("100.00")
        );

        assertThat(result).isEqualByComparingTo("-10.0000");
    }

    @Test
    void shouldCalculateZeroPercentageChange() {

        Quote quote = createQuote("100.00");

        BigDecimal result = quote.calculatePercentageChange(
                new BigDecimal("100.00")
        );

        assertThat(result).isEqualByComparingTo("0.0000");
    }

    @Test
    void shouldRejectInvalidPreviousPrice() {

        Quote quote = createQuote("100.00");

        assertThatThrownBy(() ->
                quote.calculatePercentageChange(BigDecimal.ZERO)
        ).isInstanceOf(InvalidQuoteException.class);
    }
}