package edu.fulldev.meridian_capital.infrastructure.persistence.mapper;

import edu.fulldev.meridian_capital.domain.model.Investor;
import edu.fulldev.meridian_capital.infrastructure.persistence.entity.InvestorEntity;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface InvestorPersistenceMapper {

    InvestorEntity toEntity(Investor investor);

    default Investor toDomain(InvestorEntity entity) {

        if(entity == null) {
            return null;
        }

        return Investor.restore(
                UUID.fromString(entity.getId()),
                entity.getFullName(),
                entity.getEmail(),
                entity.getDocument(),
                entity.getBirthDate(),
                entity.getRiskProfile(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
