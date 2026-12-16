package edu.dev.portfolioservice.domain.repository;

import edu.dev.portfolioservice.domain.model.Position;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PositionRepository {

    Position save(Position position);

    Optional<Position> findById(UUID id);
    Optional<Position> findByPortfolioIdAndAssetId(UUID portfolioId, UUID assetId);

    List<Position> findByPortfolioId(UUID portfolioId);
    List<Position> findByAssetId(UUID assetId);
    List<Position> findActivePositionsByPortfolioId(UUID portfolioId);
}
