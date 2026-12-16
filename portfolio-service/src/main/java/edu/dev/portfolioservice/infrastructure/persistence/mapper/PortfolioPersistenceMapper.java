package edu.dev.portfolioservice.infrastructure.persistence.mapper;

import edu.dev.portfolioservice.domain.model.Portfolio;
import edu.dev.portfolioservice.infrastructure.persistence.entity.PortfolioEntity;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface PortfolioPersistenceMapper {

    PortfolioEntity toEntity(Portfolio portfolio);

    default Portfolio toDomain(PortfolioEntity entity) {

        if (entity == null) {return null;}

        return Portfolio.restore(
                UUID.fromString(entity.getId()),
                UUID.fromString(entity.getInvestorId()),
                entity.getAvailableBalance(),
                entity.getReservedBalance(),
                entity.getCurrency(),
                entity.getVersion(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
