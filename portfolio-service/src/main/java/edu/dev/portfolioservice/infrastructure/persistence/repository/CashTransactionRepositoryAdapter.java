package edu.dev.portfolioservice.infrastructure.persistence.repository;

import edu.dev.portfolioservice.domain.enums.CashTransactionType;
import edu.dev.portfolioservice.domain.model.CashTransaction;
import edu.dev.portfolioservice.domain.repository.CashTransactionRepository;
import edu.dev.portfolioservice.infrastructure.persistence.mapper.CashTransactionPersistenceMapper;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class CashTransactionRepositoryAdapter implements CashTransactionRepository {

    private final CashTransactionJpaRepository repository;
    private final CashTransactionPersistenceMapper mapper;
    private final EntityManager entityManager;


    @Override
    @Transactional
    public CashTransaction save(CashTransaction transaction) {

        var entity = mapper.toEntity(transaction);
        entityManager.persist(entity);

        return mapper.toDomain(entity);
    }

    @Override
    public Optional<CashTransaction> findById(UUID id) {

        return repository.findById(id.toString())
                .map(mapper::toDomain);
    }

    @Override
    public List<CashTransaction> findByPortfolioId(UUID portfolioId) {

        return repository
                .findByPortfolioIdOrderByCreatedAtDesc(
                        portfolioId.toString()
                )
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<CashTransaction> findByPortfolioIdAndTransactionType(UUID portfolioId, CashTransactionType transactionType) {

        return repository
                .findByPortfolioIdAndTransactionTypeOrderByCreatedAtDesc(
                        portfolioId.toString(),
                        transactionType
                )
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<CashTransaction> findByPortfolioIdAndPeriod(UUID portfolioId, OffsetDateTime start, OffsetDateTime end) {

        return repository
                .findByPortfolioIdAndCreatedAtBetweenOrderByCreatedAtDesc(
                        portfolioId.toString(),
                        start,
                        end
                )
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<CashTransaction> findByReferenceId(UUID referenceId) {

        return repository
                .findByReferenceIdOrderByCreatedAtDesc(
                        referenceId.toString()
                )
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
