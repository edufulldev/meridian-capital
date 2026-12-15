package edu.dev.marketservice.application.dto.response;

import edu.dev.marketservice.domain.enums.AssetType;
import edu.dev.marketservice.domain.enums.Currency;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AssetResponse(

        UUID id,
        String ticker,
        String name,
        AssetType assetType,
        String exchange,
        Currency currency,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
