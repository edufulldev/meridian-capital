package edu.dev.portfolioservice.infrastructure.persistence.repository;

import edu.dev.portfolioservice.domain.enums.CashTransactionType;
import edu.dev.portfolioservice.infrastructure.persistence.entity.CashTransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface CashTransactionJpaRepository extends JpaRepository<CashTransactionEntity, String> {

    Optional<CashTransactionEntity> findById(String id);

    List<CashTransactionEntity> findByPortfolioIdOrderByCreatedAtDesc(String portfolioId);
    List<CashTransactionEntity>
    findByPortfolioIdAndTransactionTypeOrderByCreatedAtDesc(
            String portfolioId,
            CashTransactionType transactionType
    );
    List<CashTransactionEntity>
    findByPortfolioIdAndCreatedAtBetweenOrderByCreatedAtDesc(
            String portfolioId,
            OffsetDateTime start,
            OffsetDateTime end
    );

    List<CashTransactionEntity> findByReferenceIdOrderByCreatedAtDesc(String referenceId);
}
