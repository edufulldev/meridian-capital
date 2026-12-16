package edu.dev.portfolioservice.application.dto.response;

import edu.dev.portfolioservice.domain.enums.Currency;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record PortfolioSummaryResponse(

        UUID portfolioId,
        UUID investorId,
        Currency currency,
        BigDecimal availableBalance,
        BigDecimal reservedBalance,
        BigDecimal totalBalance,
        BigDecimal totalInvestedValue,
        BigDecimal totalMarketValue,
        BigDecimal totalProfitLoss,
        BigDecimal totalProfitLossPercentage,
        BigDecimal totalEquity,
        int totalPositions,
        List<PositionValuationResponse> positions,
        OffsetDateTime calculatedAt
) {
}
