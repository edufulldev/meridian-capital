package edu.dev.marketservice.domain.repository;

import edu.dev.marketservice.domain.model.Quote;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QuoteRepository {

    Quote save(Quote quote);

    Optional<Quote> findById(UUID id);
    Optional<Quote> findLatestByAssetId(UUID assetId);

    List<Quote> findByAssetId(UUID assetId);

    List<Quote> findByAssetIdAndPeriod(
            UUID assetId,
            OffsetDateTime start,
            OffsetDateTime end
    );
    boolean existsByAssetIdAndQuotedAt(UUID assetId, OffsetDateTime quotedAt);
}
