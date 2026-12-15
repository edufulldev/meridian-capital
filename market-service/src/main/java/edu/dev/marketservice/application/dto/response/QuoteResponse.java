package edu.dev.marketservice.application.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record QuoteResponse(

        UUID id,
        UUID assetId,
        BigDecimal price,
        OffsetDateTime quotedAt,
        OffsetDateTime createdAt
) {
}
