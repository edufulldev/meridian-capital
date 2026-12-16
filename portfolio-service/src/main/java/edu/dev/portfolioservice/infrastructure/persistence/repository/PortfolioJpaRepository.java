package edu.dev.portfolioservice.infrastructure.persistence.repository;

import edu.dev.portfolioservice.infrastructure.persistence.entity.PortfolioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PortfolioJpaRepository extends JpaRepository<PortfolioEntity, String> {

    Optional<PortfolioEntity> findByInvestorId(String investorId);

    boolean existsByInvestorId(String investorId);
}
