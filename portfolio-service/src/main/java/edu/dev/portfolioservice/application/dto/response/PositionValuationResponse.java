package edu.dev.portfolioservice.application.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PositionValuationResponse(

        UUID positionId,
        UUID assetId,
        String ticker,
        BigDecimal quantity,
        BigDecimal averagePrice,
        BigDecimal currentPrice,
        BigDecimal investedValue,
        BigDecimal marketValue,
        BigDecimal profitLoss,
        BigDecimal profitLossPercentage,
        OffsetDateTime quotedAt
) {
}
