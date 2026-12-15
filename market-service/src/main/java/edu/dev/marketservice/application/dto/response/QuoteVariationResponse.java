package edu.dev.marketservice.application.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record QuoteVariationResponse(

        UUID assetId,
        String ticker,
        BigDecimal previousPrice,
        BigDecimal currentPrice,
        BigDecimal percentageChange,
        OffsetDateTime previousQuotedAt,
        OffsetDateTime currentQuotedAt
) {
}
