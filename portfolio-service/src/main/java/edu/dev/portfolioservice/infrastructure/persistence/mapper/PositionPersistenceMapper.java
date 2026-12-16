package edu.dev.portfolioservice.infrastructure.persistence.mapper;

import edu.dev.portfolioservice.domain.model.Position;
import edu.dev.portfolioservice.infrastructure.persistence.entity.PositionEntity;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface PositionPersistenceMapper {

    PositionEntity toEntity(Position position);

    default Position toDomain(PositionEntity entity) {

        if (entity == null) {
            return null;
        }

        return Position.restore(
                UUID.fromString(entity.getId()),
                UUID.fromString(entity.getPortfolioId()),
                UUID.fromString(entity.getAssetId()),
                entity.getTicker(),
                entity.getQuantity(),
                entity.getAveragePrice(),
                entity.getVersion(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
