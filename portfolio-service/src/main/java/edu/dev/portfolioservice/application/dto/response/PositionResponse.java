package edu.dev.portfolioservice.application.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PositionResponse(

        UUID id,
        UUID portfolioId,
        UUID assetId,
        String ticker,
        BigDecimal quantity,
        BigDecimal averagePrice,
        BigDecimal investedValue,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
