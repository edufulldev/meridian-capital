package edu.dev.marketservice.infrastructure.persistence.repository;

import edu.dev.marketservice.domain.model.Quote;
import edu.dev.marketservice.domain.repository.QuoteRepository;
import edu.dev.marketservice.infrastructure.persistence.mapper.QuotePersistenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class QuoteRepositoryImpl implements QuoteRepository {

    private final QuoteJpaRepository jpaRepository;
    private final QuotePersistenceMapper mapper;

    @Override
    public Quote save(Quote quote) {

        return mapper.toDomain(
                jpaRepository.save(mapper.toEntity(quote)));
    }

    @Override
    public Optional<Quote> findById(UUID id) {

        return jpaRepository.findById(id.toString())
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Quote> findLatestByAssetId(UUID assetId) {

        return jpaRepository
                .findFirstByAssetIdOrderByQuotedAtDesc(
                        assetId.toString())
                .map(mapper::toDomain);
    }

    @Override
    public List<Quote> findByAssetId(UUID assetId) {

        return jpaRepository
                .findByAssetIdOrderByQuotedAtDesc(
                        assetId.toString())
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Quote> findByAssetIdAndPeriod(UUID assetId, OffsetDateTime start, OffsetDateTime end) {

        return jpaRepository
                .findByAssetIdAndQuotedAtBetweenOrderByQuotedAtDesc(
                        assetId.toString(),
                        mapper.toUtcLocalDateTime(start),
                        mapper.toUtcLocalDateTime(end))
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByAssetIdAndQuotedAt(UUID assetId, OffsetDateTime quotedAt) {

        return jpaRepository.existsByAssetIdAndQuotedAt(
                assetId.toString(),
                mapper.toUtcLocalDateTime(quotedAt));
    }
}
