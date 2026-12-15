package edu.dev.marketservice.infrastructure.persistence.mapper;

import edu.dev.marketservice.domain.model.Asset;
import edu.dev.marketservice.infrastructure.persistence.entity.AssetEntity;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface AssetPersistenceMapper {

    AssetEntity toEntity(Asset asset);

    default Asset toDomain(AssetEntity entity) {

        if (entity == null) {
            return null;
        }
        return Asset.restore(
                UUID.fromString(entity.getId()),
                entity.getTicker(),
                entity.getName(),
                entity.getAssetType(),
                entity.getExchange(),
                entity.getCurrency(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
