package edu.dev.marketservice.infrastructure.persistence.repository;

import edu.dev.marketservice.infrastructure.persistence.entity.QuoteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface QuoteJpaRepository
        extends JpaRepository<QuoteEntity, String> {

    Optional<QuoteEntity> findFirstByAssetIdOrderByQuotedAtDesc(String assetId);

    List<QuoteEntity> findByAssetIdOrderByQuotedAtDesc(String assetId);

    List<QuoteEntity> findByAssetIdAndQuotedAtBetweenOrderByQuotedAtDesc(
            String assetId,
            LocalDateTime start,
            LocalDateTime end
    );

    boolean existsByAssetIdAndQuotedAt(String assetId, LocalDateTime quotedAt);
}