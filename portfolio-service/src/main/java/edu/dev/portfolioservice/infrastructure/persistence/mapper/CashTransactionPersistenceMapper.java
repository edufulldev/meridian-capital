package edu.dev.portfolioservice.infrastructure.persistence.mapper;

import edu.dev.portfolioservice.domain.model.CashTransaction;
import edu.dev.portfolioservice.infrastructure.persistence.entity.CashTransactionEntity;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface CashTransactionPersistenceMapper {

    CashTransactionEntity toEntity(CashTransaction transaction);

    default CashTransaction toDomain(CashTransactionEntity entity) {

        if (entity == null) {
            return null;
        }

        return CashTransaction.restore(
                UUID.fromString(entity.getId()),
                UUID.fromString(entity.getPortfolioId()),
                entity.getTransactionType(),
                entity.getAmount(),
                entity.getBalanceBefore(),
                entity.getBalanceAfter(),
                entity.getReservedBefore(),
                entity.getReservedAfter(),
                entity.getReferenceId() != null
                        ? UUID.fromString(entity.getReferenceId())
                        : null,
                entity.getDescription(),
                entity.getCreatedAt()
        );
    }
}
