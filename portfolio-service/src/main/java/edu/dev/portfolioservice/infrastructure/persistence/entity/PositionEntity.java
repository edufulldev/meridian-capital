package edu.dev.portfolioservice.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "POSITIONS", uniqueConstraints = {
                @UniqueConstraint(name = "UK_POSITIONS_PORTFOLIO_ASSET",
                        columnNames = {"PORTFOLIO_ID", "ASSET_ID"})
        }
)
public class PositionEntity {

    @Id
    @Column(name = "ID", nullable = false, length = 36)
    private String id;

    @Column(name = "PORTFOLIO_ID", nullable = false, length = 36)
    private String portfolioId;

    @Column(name = "ASSET_ID", nullable = false, length = 36)
    private String assetId;

    @Column(name = "TICKER", nullable = false, length = 20)
    private String ticker;

    @Column(name = "QUANTITY", nullable = false, precision = 19, scale = 8)
    private BigDecimal quantity;

    @Column(name = "AVERAGE_PRICE", nullable = false, precision = 19, scale = 8)
    private BigDecimal averagePrice;

    @Version
    @Column(name = "VERSION", nullable = false)
    private Long version;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "UPDATED_AT", nullable = false)
    private OffsetDateTime updatedAt;

}
