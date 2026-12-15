package edu.dev.marketservice.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "QUOTES", uniqueConstraints = {
        @UniqueConstraint(name = "UK_QUOTES_ASSET_DATE", columnNames = {"ASSET_ID", "QUOTED_AT"}            )
})
public class QuoteEntity {

    @Id
    @Column(name = "ID", nullable = false, length = 36)
    private String id;

    @Column(name = "ASSET_ID", nullable = false, length = 36)
    private String assetId;

    @Column(name = "PRICE", nullable = false, precision = 19, scale = 8)
    private BigDecimal price;

    @Column(name = "QUOTED_AT", nullable = false)
    private LocalDateTime quotedAt;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private OffsetDateTime createdAt;
}
