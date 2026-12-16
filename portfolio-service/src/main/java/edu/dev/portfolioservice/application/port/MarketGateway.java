package edu.dev.portfolioservice.application.port;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public interface MarketGateway {

    MarketAsset findAssetById(UUID assetId);
    MarketQuote findLatestQuote(String ticker);

    record MarketAsset(
            UUID id,
            String ticker,
            String currency,
            boolean active
    ) {
    }

    record MarketQuote(
            UUID assetId,
            BigDecimal price,
            OffsetDateTime quotedAt
    ) {
    }
}
