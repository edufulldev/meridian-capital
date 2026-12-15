package edu.dev.marketservice.infrastructure.persistence.mapper;

import edu.dev.marketservice.domain.model.Quote;
import edu.dev.marketservice.infrastructure.persistence.entity.QuoteEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface QuotePersistenceMapper {

    @Mapping( target = "quotedAt", source = "quotedAt", qualifiedByName = "toUtcLocalDateTime")
    QuoteEntity toEntity(Quote quote);

    default Quote toDomain(QuoteEntity entity) {

        if (entity == null) {return null;}

        return Quote.restore(
                UUID.fromString(entity.getId()),
                UUID.fromString(entity.getAssetId()),
                entity.getPrice(),
                entity.getQuotedAt().atOffset(ZoneOffset.UTC),
                entity.getCreatedAt()
        );
    }

    @Named("toUtcLocalDateTime")
    default LocalDateTime toUtcLocalDateTime(OffsetDateTime value) {

        if (value == null) {return null;}

        return value.withOffsetSameInstant(ZoneOffset.UTC)
                .toLocalDateTime()
                .truncatedTo(ChronoUnit.MICROS);
    }
}
