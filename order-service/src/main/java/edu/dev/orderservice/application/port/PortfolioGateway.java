package edu.dev.orderservice.application.port;

import java.math.BigDecimal;
import java.util.UUID;

public interface PortfolioGateway {

    PortfolioData findByInvestorId(UUID investorId);
    PositionData findPosition(UUID portfolioId, UUID assetId);

    void reserve(UUID portfolioId, CashMovementData request);
    void release(UUID portfolioId, CashMovementData request);
    void settleBuy(UUID portfolioId, SettlementData request);
    void settleSell(UUID portfolioId, SettlementData request);

    record PortfolioData(
            UUID id,
            UUID investorId,
            BigDecimal availableBalance,
            BigDecimal reservedBalance,
            String currency
    ) {

        public boolean hasAvailableBalance(BigDecimal amount) {

            return availableBalance.compareTo(amount) >= 0;
        }
    }

    record PositionData(
            UUID id,
            UUID portfolioId,
            UUID assetId,
            String ticker,
            BigDecimal quantity,
            BigDecimal averagePrice
    ) {

        public boolean hasAvailableQuantity(BigDecimal amount) {

            return quantity.compareTo(amount) >= 0;
        }
    }

    record CashMovementData(
            BigDecimal amount,
            UUID referenceId,
            String description
    ) {
    }

    record SettlementData(
            UUID orderId,
            UUID assetId,
            BigDecimal quantity,
            BigDecimal price
    ) {
    }

}
