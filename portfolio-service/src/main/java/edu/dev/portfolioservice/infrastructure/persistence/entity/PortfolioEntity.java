package edu.dev.portfolioservice.infrastructure.persistence.entity;

import edu.dev.portfolioservice.domain.enums.Currency;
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
@Table(name = "PORTFOLIOS")
public class PortfolioEntity {

    @Id
    @Column(name = "ID", nullable = false, length = 36)
    private String id;

    @Column(name = "INVESTOR_ID", nullable = false, unique = true, length = 36)
    private String investorId;

    @Column(name = "AVAILABLE_BALANCE", nullable = false, precision = 19, scale = 2)
    private BigDecimal availableBalance;

    @Column(name = "RESERVED_BALANCE", nullable = false, precision = 19, scale = 2)
    private BigDecimal reservedBalance;

    @Enumerated(EnumType.STRING)
    @Column(name = "CURRENCY", nullable = false, length = 3)
    private Currency currency;

    @Version
    @Column(name = "VERSION", nullable = false)
    private Long version;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "UPDATED_AT", nullable = false)
    private OffsetDateTime updatedAt;

}
