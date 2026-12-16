package edu.dev.portfolioservice.infrastructure.persistence.entity;

import edu.dev.portfolioservice.domain.enums.CashTransactionType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Immutable
@Table(name = "CASH_TRANSACTIONS")
public class CashTransactionEntity {

    @Id
    @Column(name = "ID", nullable = false, length = 36)
    private String id;

    @Column(name = "PORTFOLIO_ID", nullable = false, length = 36)
    private String portfolioId;

    @Enumerated(EnumType.STRING)
    @Column(name = "TRANSACTION_TYPE", nullable = false, length = 30)
    private CashTransactionType transactionType;

    @Column(name = "AMOUNT", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "BALANCE_BEFORE", nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceBefore;

    @Column(name = "BALANCE_AFTER", nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceAfter;

    @Column(name = "RESERVED_BEFORE", nullable = false, precision = 19, scale = 2)
    private BigDecimal reservedBefore;

    @Column(name = "RESERVED_AFTER", nullable = false, precision = 19, scale = 2)
    private BigDecimal reservedAfter;

    @Column(name = "REFERENCE_ID", length = 36)
    private String referenceId;

    @Column(name = "DESCRIPTION", length = 255)
    private String description;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private OffsetDateTime createdAt;
}
