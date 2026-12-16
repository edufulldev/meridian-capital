package edu.dev.portfolioservice.domain.repository;

import edu.dev.portfolioservice.domain.model.Portfolio;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PortfolioRepository {

    Portfolio save(Portfolio portfolio);

    Optional<Portfolio> findById(UUID id);
    Optional<Portfolio> findByInvestorId(UUID investorId);

    List<Portfolio> findAll();

    boolean existsByInvestorId(UUID investorId);
}
