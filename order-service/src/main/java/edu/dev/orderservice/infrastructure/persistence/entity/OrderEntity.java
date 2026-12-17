package edu.dev.orderservice.infrastructure.persistence.entity;

import edu.dev.orderservice.domain.enums.OrderStatus;
import edu.dev.orderservice.domain.enums.OrderType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ORDERS")
public class OrderEntity {

    @Id
    @Column(name = "ID", nullable = false, length = 36)
    private String id;

    @Column(name = "INVESTOR_ID", nullable = false, length = 36)
    private String investorId;

    @Column(name = "PORTFOLIO_ID", nullable = false, length = 36)
    private String portfolioId;

    @Column(name = "ASSET_ID", nullable = false, length = 36)
    private String assetId;

    @Column(name = "TICKER", nullable = false, length = 20)
    private String ticker;

    @Enumerated(EnumType.STRING)
    @Column(name = "ORDER_TYPE", nullable = false, length = 10)
    private OrderType orderType;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 20)
    private OrderStatus status;

    @Column(name = "QUANTITY", nullable = false, precision = 19, scale = 8)
    private BigDecimal quantity;

    @Column(name = "UNIT_PRICE", nullable = false, precision = 19, scale = 8)
    private BigDecimal unitPrice;

    @Column(name = "TOTAL_AMOUNT", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "FAILURE_REASON", length = 500)
    private String failureReason;

    @Version
    @Column(name = "VERSION", nullable = false)
    private Long version;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "UPDATED_AT", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "EXECUTED_AT")
    private OffsetDateTime executedAt;

}
