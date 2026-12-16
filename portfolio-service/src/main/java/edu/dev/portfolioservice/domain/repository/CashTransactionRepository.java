package edu.dev.portfolioservice.domain.repository;

import edu.dev.portfolioservice.domain.enums.CashTransactionType;
import edu.dev.portfolioservice.domain.model.CashTransaction;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CashTransactionRepository {

    CashTransaction save(CashTransaction transaction);

    Optional<CashTransaction> findById(UUID id);

    List<CashTransaction> findByPortfolioId(UUID portfolioId);
    List<CashTransaction> findByPortfolioIdAndTransactionType(
            UUID portfolioId,
            CashTransactionType transactionType
    );
    List<CashTransaction> findByPortfolioIdAndPeriod(
            UUID portfolioId,
            OffsetDateTime start,
            OffsetDateTime end
    );
    List<CashTransaction> findByReferenceId(UUID referenceId);
}
