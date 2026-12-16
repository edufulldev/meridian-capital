package edu.dev.portfolioservice.infrastructure.persistence.repository;

import edu.dev.portfolioservice.domain.model.Position;
import edu.dev.portfolioservice.domain.repository.PositionRepository;
import edu.dev.portfolioservice.infrastructure.persistence.mapper.PositionPersistenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class PositionRepositoryAdapter implements PositionRepository {

    private final PositionJpaRepository repository;
    private final PositionPersistenceMapper mapper;

    @Override
    public Position save(Position position) {

        var entity = mapper.toEntity(position);
        var saved = repository.saveAndFlush(entity);

        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Position> findById(UUID id) {

        return repository.findById(id.toString())
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Position> findByPortfolioIdAndAssetId(UUID portfolioId, UUID assetId) {

        return repository.findByPortfolioIdAndAssetId(
                        portfolioId.toString(),
                        assetId.toString())
                .map(mapper::toDomain);
    }

    @Override
    public List<Position> findByPortfolioId(UUID portfolioId) {

        return repository.findByPortfolioId(portfolioId.toString())
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Position> findByAssetId(UUID assetId) {

        return repository.findByAssetId(assetId.toString())
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Position> findActivePositionsByPortfolioId(UUID portfolioId) {

        return repository
                .findByPortfolioIdAndQuantityGreaterThan(
                        portfolioId.toString(),
                        BigDecimal.ZERO)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
