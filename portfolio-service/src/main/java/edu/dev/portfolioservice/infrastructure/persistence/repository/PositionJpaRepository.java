package edu.dev.portfolioservice.infrastructure.persistence.repository;

import edu.dev.portfolioservice.infrastructure.persistence.entity.PositionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PositionJpaRepository extends JpaRepository<PositionEntity, String> {

    Optional<PositionEntity> findByPortfolioIdAndAssetId(String portfolioId, String assetId);

    List<PositionEntity> findByPortfolioId(String portfolioId);
    List<PositionEntity> findByAssetId(String assetId);
    List<PositionEntity> findByPortfolioIdAndQuantityGreaterThan(
            String portfolioId,
            BigDecimal quantity
    );
}
