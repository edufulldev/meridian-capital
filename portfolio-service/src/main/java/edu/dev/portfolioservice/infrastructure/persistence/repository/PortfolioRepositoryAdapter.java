package edu.dev.portfolioservice.infrastructure.persistence.repository;

import edu.dev.portfolioservice.domain.model.Portfolio;
import edu.dev.portfolioservice.domain.repository.PortfolioRepository;
import edu.dev.portfolioservice.infrastructure.persistence.mapper.PortfolioPersistenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class PortfolioRepositoryAdapter implements PortfolioRepository {

    private final PortfolioJpaRepository repository;
    private final PortfolioPersistenceMapper mapper;

    @Override
    public Portfolio save(Portfolio portfolio) {

        var entity = mapper.toEntity(portfolio);
        var saved = repository.saveAndFlush(entity);

        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Portfolio> findById(UUID id) {

        return repository.findById(id.toString())
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Portfolio> findByInvestorId(UUID investorId) {

        return repository.findByInvestorId(investorId.toString())
                .map(mapper::toDomain);
    }

    @Override
    public List<Portfolio> findAll() {

        return repository.findAll()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByInvestorId(UUID investorId) {

        return repository.existsByInvestorId(investorId.toString());
    }
}
