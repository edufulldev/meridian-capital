package edu.dev.marketservice.infrastructure.persistence.entity;

import edu.dev.marketservice.domain.enums.AssetType;
import edu.dev.marketservice.domain.enums.Currency;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.type.NumericBooleanConverter;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ASSETS")
public class AssetEntity {

    @Id
    @Column(name = "ID", nullable = false, length = 36)
    private String id;

    @Column(name = "TICKER", nullable = false,
            unique = true, length = 20)
    private String ticker;

    @Column(name = "NAME", nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "ASSET_TYPE", nullable = false, length = 30)
    private AssetType assetType;

    @Column(name = "EXCHANGE", nullable = false, length = 30)
    private String exchange;

    @Enumerated(EnumType.STRING)
    @Column(name = "CURRENCY", nullable = false, length = 3)
    private Currency currency;

    @Convert(converter = NumericBooleanConverter.class)
    @Column(name = "ACTIVE", nullable = false)
    private boolean active;

    @Column(name = "CREATED_AT", nullable = false,
            updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "UPDATED_AT", nullable = false)
    private OffsetDateTime updatedAt;
}
